import type { ActFn } from "lesan";
import { hash } from "@da/bcrypt";
import { coreApp, user } from "../../../mod.ts";
import {
  clientIp,
  createEmailVerificationToken,
  EMAIL_VERIFICATION_TTL_MS,
  emailVerificationTokenExposed,
  enforceRateLimit,
  hashRefreshSecret,
  isDuplicateKeyError,
  type MyContext,
  normalizeEmail,
  parseUserScopedToken,
  sanitizeUserProjection,
  sanitizeUserResponse,
  sendEmail,
  subjectHash,
  throwError,
} from "@lib";
import { checkPasswordPolicy } from "../../../utils/password.ts";

const GENERIC_DUPLICATE = (displayName: string, email: string) => ({
  _id: "",
  displayName,
  email,
  roles: [],
  is_verified: false,
  verificationRequired: true,
});

export const registerFn: ActFn = async (body) => {
  const {
    set: { displayName, email, password, mobile },
    get,
  } = body.details;

  const ctx = coreApp.contextFns.getContextModel() as MyContext;

  await enforceRateLimit({
    action: "auth.register.ip",
    subject: await subjectHash(clientIp(ctx)),
    limit: 20,
    windowMs: 60 * 60 * 1000,
  });

  const normalizedEmail = normalizeEmail(email);
  await enforceRateLimit({
    action: "auth.register.email",
    subject: await subjectHash(normalizedEmail),
    limit: 5,
    windowMs: 60 * 60 * 1000,
  });

  const policy = checkPasswordPolicy(password, normalizedEmail);
  if (!policy.ok) {
    return throwError(`VALIDATION_FAILED: ${policy.reason}`);
  }

  const foundedUserWithEmail = await user.findOne({
    filters: { email: normalizedEmail },
    projection: { _id: 1 },
  });

  if (foundedUserWithEmail) {
    await hash(password);
    void sendEmail({
      to: normalizedEmail,
      template: "accountExists",
      data: { displayName: String(displayName).trim() },
    });
    return GENERIC_DUPLICATE(String(displayName).trim(), normalizedEmail);
  }

  const verificationToken = createEmailVerificationToken(
    crypto.randomUUID(),
  );
  const { secret } = parseUserScopedToken(verificationToken);
  const passwordHash = await hash(password);

  let registeredUser;

  try {
    registeredUser = await user.insertOne({
      doc: {
        displayName: String(displayName).trim(),
        email: normalizedEmail,
        mobile,
        password: passwordHash,
        is_verified: false,
        status: "active",
        roles: [{ roleId: crypto.randomUUID(), name: "Learner" as const }],
        settings: {
          language: "en",
          notifications: { push: true, email: true },
          privacy: { aiProcessingConsent: false, analyticsConsent: true },
        },
        ...(secret
          ? {
            emailVerificationTokenHash: await hashRefreshSecret(secret),
            emailVerificationExpiresAt: new Date(
              Date.now() + EMAIL_VERIFICATION_TTL_MS,
            ),
          }
          : {}),
        createdAt: new Date(),
        updatedAt: new Date(),
      },
      projection: { ...sanitizeUserProjection(get), _id: 1 },
    });
  } catch (error) {
    if (isDuplicateKeyError(error)) {
      void sendEmail({
        to: normalizedEmail,
        template: "accountExists",
        data: { displayName: String(displayName).trim() },
      });
      return GENERIC_DUPLICATE(String(displayName).trim(), normalizedEmail);
    }
    throw error;
  }

  if (!registeredUser) {
    return throwError("VALIDATION_FAILED: User could not be created");
  }

  const userId = String(registeredUser._id ?? "");
  const userScopedVerificationToken = userId
    ? `${userId}.${secret}`
    : verificationToken;

  void sendEmail({
    to: normalizedEmail,
    template: "emailVerification",
    data: {
      displayName: String(displayName).trim(),
      token: userScopedVerificationToken,
    },
  });

  return sanitizeUserResponse({
    ...registeredUser,
    ...(emailVerificationTokenExposed() && secret
      ? { emailVerificationToken: userScopedVerificationToken }
      : {}),
  });
};
