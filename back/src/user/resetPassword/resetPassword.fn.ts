import type { ActFn } from "lesan";
import { ObjectId } from "lesan";
import { hash } from "@da/bcrypt";
import { coreApp, user } from "../../../mod.ts";
import {
  checkPasswordPolicy,
  clientIp,
  enforceRateLimit,
  type MyContext,
  normalizeEmail,
  parseUserScopedToken,
  subjectHash,
  throwError,
  verifyRefreshSecret,
  writeAudit,
} from "@lib";

export const resetPasswordFn: ActFn = async (body) => {
  const {
    set: { token, password },
  } = body.details;

  const ctx = coreApp.contextFns.getContextModel() as MyContext;

  await enforceRateLimit({
    action: "auth.reset.ip",
    subject: await subjectHash(clientIp(ctx)),
    limit: 20,
    windowMs: 60 * 60 * 1000,
  });

  await enforceRateLimit({
    action: "auth.reset.token",
    subject: await subjectHash(String(token)),
    limit: 10,
    windowMs: 60 * 60 * 1000,
  });

  const { userId, secret } = parseUserScopedToken(token);

  if (!ObjectId.isValid(userId) || !secret) {
    return throwError("UNAUTHORIZED: Invalid or expired reset token");
  }

  const foundedUser = await user.findOne({
    filters: { _id: new ObjectId(userId) },
    projection: {
      _id: 1,
      email: 1,
      status: 1,
      passwordResetTokenHash: 1,
      passwordResetExpiresAt: 1,
    },
  });

  if (!foundedUser?.passwordResetTokenHash) {
    return throwError("UNAUTHORIZED: Invalid or expired reset token");
  }

  const policy = checkPasswordPolicy(
    password,
    foundedUser.email ? normalizeEmail(String(foundedUser.email)) : undefined,
  );
  if (!policy.ok) {
    return throwError(`VALIDATION_FAILED: ${policy.reason}`);
  }

  const expiresAt = foundedUser.passwordResetExpiresAt instanceof Date
    ? foundedUser.passwordResetExpiresAt
    : new Date(String(foundedUser.passwordResetExpiresAt));

  if (
    !Number.isFinite(expiresAt.getTime()) || expiresAt.getTime() <= Date.now()
  ) {
    return throwError("UNAUTHORIZED: Invalid or expired reset token");
  }

  const valid = await verifyRefreshSecret(
    secret,
    String(foundedUser.passwordResetTokenHash),
  );

  if (!valid) {
    return throwError("UNAUTHORIZED: Invalid or expired reset token");
  }

  const passwordHash = await hash(password);
  const now = new Date();

  const consumed = await coreApp.odm.getCollection("user").updateOne(
    {
      _id: foundedUser._id,
      passwordResetTokenHash: foundedUser.passwordResetTokenHash,
      passwordResetExpiresAt: { $gt: now },
    },
    {
      $set: { password: passwordHash, updatedAt: now },
      $unset: {
        passwordResetTokenHash: "",
        passwordResetExpiresAt: "",
      },
    },
  );

  if (consumed.matchedCount !== 1) {
    return throwError("UNAUTHORIZED: Invalid or expired reset token");
  }

  await coreApp.odm.getCollection("session").updateMany(
    { "user._id": foundedUser._id, revokedAt: { $exists: false } },
    { $set: { revokedAt: now, updatedAt: now } },
  );

  await writeAudit({
    action: "auth.passwordReset",
    targetType: "user",
    targetId: String(foundedUser._id),
    metadata: { method: "resetToken" },
  }).catch((error) => {
    console.error(
      `[audit] password reset audit failed: ${
        error instanceof Error ? error.message : "unknown_error"
      }`,
    );
  });

  return { success: 1 };
};
