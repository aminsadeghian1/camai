import type { ActFn } from "lesan";
import { coreApp, user } from "../../../mod.ts";
import {
  clientIp,
  createEmailVerificationToken,
  EMAIL_VERIFICATION_TTL_MS,
  emailVerificationTokenExposed,
  enforceRateLimit,
  hashRefreshSecret,
  type MyContext,
  normalizeEmail,
  parseUserScopedToken,
  sendEmail,
  subjectHash,
  throwError,
} from "@lib";

export const resendVerificationFn: ActFn = async (body) => {
  const {
    set: { email },
  } = body.details;

  const ctx = coreApp.contextFns.getContextModel() as MyContext;
  const normalizedEmail = normalizeEmail(email);

  await enforceRateLimit({
    action: "auth.resendVerification.ip",
    subject: await subjectHash(clientIp(ctx)),
    limit: 10,
    windowMs: 60 * 60 * 1000,
  });

  await enforceRateLimit({
    action: "auth.resendVerification.email",
    subject: await subjectHash(normalizedEmail),
    limit: 3,
    windowMs: 60 * 60 * 1000,
  });

  const foundedUser = await user.findOne({
    filters: { email: normalizedEmail },
    projection: { _id: 1, displayName: 1, status: 1, is_verified: 1 },
  });

  if (
    !foundedUser || foundedUser.status !== "active" ||
    foundedUser.is_verified === true
  ) {
    return { success: 1 };
  }

  const verificationToken = createEmailVerificationToken(foundedUser._id);
  const { secret } = parseUserScopedToken(verificationToken);

  if (!secret) {
    return throwError("INTERNAL: Could not create verification token");
  }

  await user.findOneAndUpdate({
    filter: { _id: foundedUser._id },
    update: {
      $set: {
        emailVerificationTokenHash: await hashRefreshSecret(secret),
        emailVerificationExpiresAt: new Date(
          Date.now() + EMAIL_VERIFICATION_TTL_MS,
        ),
        updatedAt: new Date(),
      },
    },
    projection: { _id: 1 },
  });

  void sendEmail({
    to: normalizedEmail,
    template: "emailVerification",
    data: {
      displayName: String(foundedUser.displayName ?? ""),
      token: verificationToken,
    },
  });

  return {
    success: 1,
    ...(emailVerificationTokenExposed() ? { verificationToken } : {}),
  };
};
