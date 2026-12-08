import type { ActFn } from "lesan";
import { coreApp, user } from "../../../mod.ts";
import {
  clientIp,
  createPasswordResetToken,
  enforceRateLimit,
  hashRefreshSecret,
  type MyContext,
  normalizeEmail,
  parseUserScopedToken,
  PASSWORD_RESET_TTL_MS,
  passwordResetTokenExposed,
  sendEmail,
  subjectHash,
  throwError,
} from "@lib";

export const forgotPasswordFn: ActFn = async (body) => {
  const {
    set: { email },
  } = body.details;

  const ctx = coreApp.contextFns.getContextModel() as MyContext;
  const normalizedEmail = normalizeEmail(email);

  await enforceRateLimit({
    action: "auth.forgot.ip",
    subject: await subjectHash(clientIp(ctx)),
    limit: 10,
    windowMs: 60 * 60 * 1000,
  });

  await enforceRateLimit({
    action: "auth.forgot.email",
    subject: await subjectHash(normalizedEmail),
    limit: 3,
    windowMs: 60 * 60 * 1000,
  });

  const foundedUser = await user.findOne({
    filters: { email: normalizedEmail },
    projection: { _id: 1, displayName: 1, status: 1 },
  });

  if (!foundedUser || foundedUser.status !== "active") {
    return { success: 1 };
  }

  const resetToken = createPasswordResetToken(foundedUser._id);
  const { secret } = parseUserScopedToken(resetToken);

  if (!secret) {
    return throwError("INTERNAL: Could not create reset token");
  }

  await user.findOneAndUpdate({
    filter: { _id: foundedUser._id },
    update: {
      $set: {
        passwordResetTokenHash: await hashRefreshSecret(secret),
        passwordResetExpiresAt: new Date(
          Date.now() + PASSWORD_RESET_TTL_MS,
        ),
        updatedAt: new Date(),
      },
    },
    projection: { _id: 1 },
  });

  void sendEmail({
    to: normalizedEmail,
    template: "passwordReset",
    data: {
      displayName: String(foundedUser.displayName ?? ""),
      token: resetToken,
    },
  });

  return {
    success: 1,
    ...(passwordResetTokenExposed() ? { resetToken } : {}),
  };
};
