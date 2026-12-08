import type { ActFn } from "lesan";
import { compare } from "@da/bcrypt";
import { coreApp, user } from "../../../mod.ts";
import {
  clientIp,
  emailVerificationRequired,
  enforceRateLimit,
  type MyContext,
  normalizeEmail,
  subjectHash,
  throwError,
  writeAudit,
} from "@lib";
import { issueSession } from "../../session/shared.ts";

const DUMMY_BCRYPT_HASH =
  "$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy";

export const loginFn: ActFn = async (body) => {
  const {
    set: { email, password, device },
  } = body.details;

  const ctx = coreApp.contextFns.getContextModel() as MyContext;
  const normalizedEmail = normalizeEmail(email);

  await enforceRateLimit({
    action: "auth.login.ip",
    subject: await subjectHash(clientIp(ctx)),
    limit: 20,
    windowMs: 15 * 60 * 1000,
  });

  await enforceRateLimit({
    action: "auth.login.email",
    subject: await subjectHash(normalizedEmail),
    limit: 8,
    windowMs: 15 * 60 * 1000,
  });

  const foundedUser = await user.findOne({
    filters: { email: normalizedEmail },
    projection: {
      _id: 1,
      displayName: 1,
      email: 1,
      mobile: 1,
      password: 1,
      is_verified: 1,
      status: 1,
      roles: 1,
      settings: 1,
      avatar: { _id: 1, name: 1, mimeType: 1, type: 1 },
      lastLoginAt: 1,
      createdAt: 1,
      updatedAt: 1,
    },
  });

  if (!foundedUser) {
    await compare(password, DUMMY_BCRYPT_HASH);
    return throwError("UNAUTHORIZED: Invalid email or password");
  }

  const passwordIsCorrect = await compare(
    password,
    String(foundedUser.password),
  );

  if (!passwordIsCorrect) {
    return throwError("UNAUTHORIZED: Invalid email or password");
  }

  if (foundedUser.status !== "active") {
    return throwError("FORBIDDEN: Account is not active");
  }

  if (emailVerificationRequired() && foundedUser.is_verified !== true) {
    return throwError(
      "EMAIL_NOT_VERIFIED: Verify your email before signing in",
    );
  }

  const now = new Date();
  await user.findOneAndUpdate({
    filter: { _id: foundedUser._id },
    update: { $set: { lastLoginAt: now, updatedAt: now } },
    projection: { _id: 1 },
  });

  const lastLoginAt = foundedUser.lastLoginAt;
  delete foundedUser.password;
  foundedUser.lastLoginAt = now;

  await writeAudit({
    action: "auth.login",
    targetType: "user",
    targetId: String(foundedUser._id),
    metadata: { method: "password", previousLoginAt: lastLoginAt ?? null },
  }).catch((error) => {
    console.error(
      `[audit] login audit failed: ${
        error instanceof Error ? error.message : "unknown_error"
      }`,
    );
  });

  return {
    ...await issueSession(foundedUser, device),
    user: foundedUser,
  };
};
