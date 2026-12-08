import type { ActFn } from "lesan";
import { ObjectId } from "lesan";
import { coreApp, user } from "../../../mod.ts";
import {
  clientIp,
  enforceRateLimit,
  type MyContext,
  parseUserScopedToken,
  subjectHash,
  throwError,
  verifyRefreshSecret,
  writeAudit,
} from "@lib";

export const verifyEmailFn: ActFn = async (body) => {
  const {
    set: { token },
  } = body.details;

  const ctx = coreApp.contextFns.getContextModel() as MyContext;

  await enforceRateLimit({
    action: "auth.verifyEmail.ip",
    subject: await subjectHash(clientIp(ctx)),
    limit: 20,
    windowMs: 60 * 60 * 1000,
  });

  await enforceRateLimit({
    action: "auth.verifyEmail.token",
    subject: await subjectHash(String(token)),
    limit: 10,
    windowMs: 60 * 60 * 1000,
  });

  const { userId, secret } = parseUserScopedToken(token);

  if (!ObjectId.isValid(userId) || !secret) {
    return throwError("UNAUTHORIZED: Invalid or expired verification token");
  }

  const foundedUser = await user.findOne({
    filters: { _id: new ObjectId(userId) },
    projection: {
      _id: 1,
      status: 1,
      is_verified: 1,
      emailVerificationTokenHash: 1,
      emailVerificationExpiresAt: 1,
    },
  });

  if (!foundedUser?.emailVerificationTokenHash) {
    return throwError("UNAUTHORIZED: Invalid or expired verification token");
  }

  const expiresAt = foundedUser.emailVerificationExpiresAt instanceof Date
    ? foundedUser.emailVerificationExpiresAt
    : new Date(String(foundedUser.emailVerificationExpiresAt));

  if (
    !Number.isFinite(expiresAt.getTime()) || expiresAt.getTime() <= Date.now()
  ) {
    return throwError("UNAUTHORIZED: Invalid or expired verification token");
  }

  const valid = await verifyRefreshSecret(
    secret,
    String(foundedUser.emailVerificationTokenHash),
  );

  if (!valid) {
    return throwError("UNAUTHORIZED: Invalid or expired verification token");
  }

  if (foundedUser.status !== "active") {
    return throwError("FORBIDDEN: Account is not active");
  }

  const now = new Date();
  const verified = await coreApp.odm.getCollection("user").updateOne(
    {
      _id: foundedUser._id,
      emailVerificationTokenHash: foundedUser.emailVerificationTokenHash,
      emailVerificationExpiresAt: { $gt: now },
    },
    {
      $set: { is_verified: true, updatedAt: now },
      $unset: {
        emailVerificationTokenHash: "",
        emailVerificationExpiresAt: "",
      },
    },
  );

  if (verified.matchedCount !== 1) {
    return throwError("UNAUTHORIZED: Invalid or expired verification token");
  }

  await writeAudit({
    action: "auth.emailVerified",
    targetType: "user",
    targetId: String(foundedUser._id),
    metadata: {},
  }).catch((error) => {
    console.error(
      `[audit] email verification audit failed: ${
        error instanceof Error ? error.message : "unknown_error"
      }`,
    );
  });

  return { success: 1, emailVerified: 1 };
};
