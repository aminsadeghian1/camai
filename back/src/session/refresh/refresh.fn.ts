import { type ActFn, ObjectId } from "lesan";
import { coreApp, session, user } from "../../../mod.ts";
import {
  clientIp,
  enforceRateLimit,
  type MyContext,
  subjectHash,
  throwError,
  verifyRefreshSecret,
} from "@lib";
import { issueSession, parseRefreshToken } from "../shared.ts";

export const refreshFn: ActFn = async (body) => {
  const {
    set: { refreshToken, device },
  } = body.details;

  const ctx = coreApp.contextFns.getContextModel() as MyContext;
  await enforceRateLimit({
    action: "auth.refresh.ip",
    subject: await subjectHash(clientIp(ctx)),
    limit: 60,
    windowMs: 15 * 60 * 1000,
  });

  const { sessionId, secret } = parseRefreshToken(refreshToken);

  if (!ObjectId.isValid(sessionId)) {
    return throwError("UNAUTHORIZED: Invalid refresh token");
  }

  await enforceRateLimit({
    action: "auth.refresh.session",
    subject: await subjectHash(sessionId),
    limit: 30,
    windowMs: 15 * 60 * 1000,
  });

  const existingSession = await session.findOne({
    filters: { _id: new ObjectId(sessionId) },
    projection: {
      _id: 1,
      refreshTokenHash: 1,
      expiresAt: 1,
      revokedAt: 1,
      user: { _id: 1 },
    },
  });

  if (!existingSession) {
    return throwError("UNAUTHORIZED: Invalid refresh token");
  }

  const revokedOwner = existingSession.user as { _id?: unknown } | undefined;
  const ownerId = revokedOwner?._id
    ? new ObjectId(String(revokedOwner._id))
    : undefined;

  if (existingSession.revokedAt) {
    if (ownerId) {
      await coreApp.odm.getCollection("session").updateMany(
        { "user._id": ownerId, revokedAt: { $exists: false } },
        { $set: { revokedAt: new Date(), updatedAt: new Date() } },
      );
    }

    return throwError(
      "UNAUTHORIZED: Refresh token reuse detected; all sessions revoked",
    );
  }

  const expiresAt = existingSession.expiresAt instanceof Date
    ? existingSession.expiresAt
    : new Date(String(existingSession.expiresAt));

  if (
    !Number.isFinite(expiresAt.getTime()) || expiresAt.getTime() <= Date.now()
  ) {
    return throwError("UNAUTHORIZED: Refresh token has expired");
  }

  const isSecretValid = await verifyRefreshSecret(
    secret,
    String(existingSession.refreshTokenHash),
  );

  if (!isSecretValid) {
    return throwError("UNAUTHORIZED: Invalid refresh token");
  }

  if (!ownerId) {
    return throwError("UNAUTHORIZED: Session owner not found");
  }

  const foundedUser = await user.findOne({
    filters: { _id: ownerId },
    projection: {
      _id: 1,
      displayName: 1,
      email: 1,
      mobile: 1,
      is_verified: 1,
      status: 1,
      roles: 1,
      settings: 1,
      avatar: { _id: 1, name: 1, mimeType: 1, type: 1 },
      createdAt: 1,
      updatedAt: 1,
    },
  });

  if (!foundedUser) {
    return throwError("UNAUTHORIZED: User not found");
  }

  if (foundedUser.status !== "active") {
    return throwError("FORBIDDEN: Account is not active");
  }

  const now = new Date();
  const rotation = await coreApp.odm.getCollection("session").updateOne(
    {
      _id: new ObjectId(sessionId),
      revokedAt: { $exists: false },
      refreshTokenHash: existingSession.refreshTokenHash,
    },
    { $set: { revokedAt: now, updatedAt: now } },
  );

  if (rotation.matchedCount !== 1) {
    return throwError("UNAUTHORIZED: Invalid refresh token");
  }

  return {
    ...await issueSession(foundedUser, device),
    user: foundedUser,
  };
};
