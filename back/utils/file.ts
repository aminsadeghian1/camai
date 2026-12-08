import { ObjectId } from "lesan";
import { coreApp, file } from "../mod.ts";
import { getStorage } from "./storage/index.ts";
import { getAuth } from "./grantAccess.ts";
import { reviewerCanAccessFile } from "./reviewScope.ts";
import {
  assertAllowedMime,
  detectMedia,
  mediaKindForMime,
  safeMetadata,
  validateMediaSize,
  verifyDeclaredMime,
} from "./media.ts";
import { throwError } from "./throwError.ts";
import { integerEnv } from "./env.ts";

export type FileProjection = Parameters<typeof file.findOne>[0]["projection"];

const DEFAULT_UPLOAD_TTL_SECONDS = 900;
const DAY_MS = 24 * 60 * 60 * 1000;

const fileCollection = () => coreApp.odm.getCollection("file");

const uploadQuotaBytes = () =>
  integerEnv("MAX_DAILY_UPLOAD_BYTES", 500 * 1024 * 1024, { min: 0 });

const pendingUploadLimit = () =>
  integerEnv("MAX_PENDING_UPLOADS", 20, { min: 1 });

const assertUploadQuota = async (
  userId: string,
  additionalBytes: number,
  excludeFileId?: string,
) => {
  const ownerId = new ObjectId(userId);
  const since = new Date(Date.now() - DAY_MS);
  const match = { "owner._id": ownerId, createdAt: { $gte: since } };

  const usage = await fileCollection().aggregate([
    { $match: match },
    { $group: { _id: null, total: { $sum: "$size" } } },
  ]).toArray();

  let total = Number(usage[0]?.total ?? 0);

  if (excludeFileId && ObjectId.isValid(excludeFileId)) {
    const excluded = await fileCollection().findOne({
      _id: new ObjectId(excludeFileId),
    });
    total -= Number(excluded?.size ?? 0);
  }

  if (total + additionalBytes > uploadQuotaBytes()) {
    return throwError(
      "QUOTA_EXCEEDED: Daily upload quota exceeded. Try again tomorrow.",
    );
  }

  const pending = await fileCollection().countDocuments({
    ...match,
    status: "pending",
    ...(excludeFileId && ObjectId.isValid(excludeFileId)
      ? { _id: { $ne: new ObjectId(excludeFileId) } }
      : {}),
  });

  if (pending >= pendingUploadLimit()) {
    return throwError(
      "QUOTA_EXCEEDED: Too many pending uploads. Complete or discard existing uploads first.",
    );
  }
};

export const requestFileUpload = async (
  input: {
    name: string;
    mimeType: string;
    size: number;
  },
  ttlSeconds = DEFAULT_UPLOAD_TTL_SECONDS,
) => {
  const { user } = await getAuth();
  validateMediaSize(input.size);

  if (
    !Number.isInteger(input.size) || input.size <= 0 ||
    input.size > 25 * 1024 * 1024
  ) {
    return throwError("MEDIA_UPLOAD_FAILED: Invalid file size");
  }

  const name = input.name.trim();
  const hasControlCharacter = [...name].some((character) => {
    const code = character.codePointAt(0) ?? 0;
    return code < 0x20 || code === 0x7f;
  });
  if (name.length === 0 || name.length > 255 || hasControlCharacter) {
    return throwError("VALIDATION_FAILED: File name must be 1..255 characters");
  }

  const mimeType = input.mimeType.trim().toLowerCase();
  assertAllowedMime(mimeType);
  await assertUploadQuota(String(user._id), input.size);

  const created = await file.insertOne({
    doc: {
      name,
      mimeType,
      size: input.size,
      type: mediaKindForMime(mimeType),
      status: "pending",
      metadata: {},
      createdAt: new Date(),
      updatedAt: new Date(),
    },
    relations: {
      owner: { _ids: new ObjectId(String(user._id)) },
    },
  });

  if (!created) {
    return throwError("MEDIA_UPLOAD_FAILED: File could not be created");
  }

  const upload = await getStorage().requestUpload(created, ttlSeconds);

  return { file: created, upload };
};

export const completeFileUpload = async (
  fileId: string,
  projection?: FileProjection,
) => {
  const { user } = await getAuth();

  if (!ObjectId.isValid(fileId)) {
    return throwError("NOT_FOUND: File not found");
  }

  const existing = await file.findOne({
    filters: { _id: new ObjectId(fileId) },
    projection: {
      _id: 1,
      name: 1,
      mimeType: 1,
      size: 1,
      type: 1,
      status: 1,
      deletedAt: 1,
      metadata: 1,
      owner: { _id: 1 },
    },
  });

  if (!existing) return throwError("NOT_FOUND: File not found");

  const owner = existing.owner as { _id?: unknown } | undefined;
  if (!owner?._id || String(owner._id) !== String(user._id)) {
    return throwError("FORBIDDEN: You do not own this file");
  }

  if (existing.deletedAt) {
    return throwError("NOT_FOUND: File not found");
  }

  if (existing.status === "uploaded") {
    return await file.findOne({
      filters: { _id: new ObjectId(fileId) },
      projection: projection ?? { _id: 1 },
    });
  }

  if (existing.status !== "pending") {
    if (existing.status === "finalizing") {
      return throwError("MEDIA_UPLOAD_FAILED: File is being finalized");
    }
    return throwError("MEDIA_UPLOAD_FAILED: File is not awaiting upload");
  }

  const now = new Date();
  const claim = await fileCollection().updateOne(
    { _id: new ObjectId(fileId), status: "pending" },
    { $set: { status: "finalizing", updatedAt: now } },
  );

  if (claim.matchedCount !== 1) {
    const current = await file.findOne({
      filters: { _id: new ObjectId(fileId) },
      projection: { _id: 1, status: 1 },
    });

    if (current?.status === "uploaded") {
      return await file.findOne({
        filters: { _id: new ObjectId(fileId) },
        projection: projection ?? { _id: 1 },
      });
    }

    return throwError("MEDIA_UPLOAD_FAILED: File is being finalized");
  }

  const releaseClaim = async () => {
    await fileCollection().updateOne(
      { _id: new ObjectId(fileId), status: "finalizing" },
      { $set: { status: "pending", updatedAt: new Date() } },
    );
  };

  const storage = getStorage();
  let bytes: Uint8Array;

  try {
    bytes = await storage.get(existing);
  } catch {
    await releaseClaim();
    return throwError("MEDIA_UPLOAD_FAILED: Uploaded file was not found");
  }

  try {
    return await verifyAndFinalizeFile(
      existing,
      bytes,
      projection,
      String(user._id),
    );
  } catch (error) {
    await releaseClaim();
    throw error;
  }
};

export const verifyAndFinalizeFile = async (
  existing: Record<string, unknown>,
  bytes: Uint8Array,
  projection?: FileProjection,
  ownerId?: string,
) => {
  validateMediaSize(bytes.length);
  const detected = detectMedia(bytes);
  verifyDeclaredMime(detected, String(existing.mimeType ?? ""));

  if (ownerId) {
    await assertUploadQuota(
      ownerId,
      bytes.length,
      String(existing._id),
    );
  }

  const updated = await file.findOneAndUpdate({
    filter: {
      _id: new ObjectId(String(existing._id)),
      status: "finalizing",
    },
    update: {
      $set: {
        size: bytes.length,
        type: detected.type,
        mimeType: detected.mimeType,
        status: "uploaded",
        metadata: safeMetadata(detected),
        updatedAt: new Date(),
      },
    },
    projection: projection ?? { _id: 1, status: 1 },
  });

  return updated ??
    throwError("MEDIA_UPLOAD_FAILED: File could not be finalized");
};

const findSignableFile = async (fileId: string) => {
  if (!ObjectId.isValid(fileId)) return null;

  const existing = await file.findOne({
    filters: { _id: new ObjectId(fileId) },
    projection: {
      _id: 1,
      name: 1,
      mimeType: 1,
      size: 1,
      type: 1,
      status: 1,
      deletedAt: 1,
      metadata: 1,
      owner: { _id: 1 },
    },
  });

  if (!existing || existing.deletedAt) return null;

  return existing;
};

const requestFileDownload = async (
  existing: NonNullable<Awaited<ReturnType<typeof findSignableFile>>>,
  ttlSeconds: number,
) => {
  if (existing.status !== "uploaded") {
    return throwError("NOT_FOUND: File is not ready");
  }

  const ttl = Math.min(Math.max(Math.trunc(ttlSeconds), 30), 3600);
  const download = await getStorage().requestDownload(existing, ttl);

  return { url: download.url, expiresIn: download.expiresIn };
};

export const signedFileUrl = async (
  fileId: string,
  ttlSeconds = 900,
): Promise<{ url: string; expiresIn: number }> => {
  const { user, activeRole } = await getAuth();
  const existing = await findSignableFile(fileId);

  if (!existing) {
    return throwError("NOT_FOUND: File not found");
  }

  const owner = existing.owner as { _id?: unknown } | undefined;
  const isOwner = Boolean(owner?._id) &&
    String(owner?._id) === String(user._id);
  const isStaff = activeRole.name === "Manager" || activeRole.name === "Admin";

  if (!isOwner && !isStaff) {
    return throwError("FORBIDDEN: You cannot access this file");
  }

  return await requestFileDownload(existing, ttlSeconds);
};

export const signedReviewMediaUrl = async (
  fileId: string,
  ttlSeconds = 900,
): Promise<{ url: string; expiresIn: number }> => {
  const { user, activeRole } = await getAuth();
  const existing = await findSignableFile(fileId);

  if (!existing) {
    return throwError("NOT_FOUND: File not found");
  }

  const owner = existing.owner as { _id?: unknown } | undefined;
  const isOwner = Boolean(owner?._id) &&
    String(owner?._id) === String(user._id);
  const isStaff = activeRole.name === "Manager" || activeRole.name === "Admin";

  if (!isOwner && !isStaff) {
    const isAssigned = activeRole.name === "Reviewer" &&
      await reviewerCanAccessFile(String(user._id), String(existing._id));

    if (!isAssigned) {
      return throwError("FORBIDDEN: You cannot access this file");
    }
  }

  return await requestFileDownload(existing, ttlSeconds);
};
