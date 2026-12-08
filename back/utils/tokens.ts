import * as jwt from "djwt";
import { compare, hash } from "@da/bcrypt";
import type { Document } from "lesan";
import { integerEnv, requiredSecret } from "./env.ts";

const secretKey = requiredSecret("TOKEN_KEY");
const encoder = new TextEncoder();

const keyBuf = encoder.encode(secretKey);

export const jwtTokenKey = await crypto.subtle.importKey(
  "raw",
  keyBuf,
  { name: "HMAC", hash: "SHA-512" },
  true,
  ["sign", "verify"],
);

export const ACCESS_TOKEN_TTL_SECONDS = integerEnv(
  "ACCESS_TOKEN_TTL_SECONDS",
  900,
  { min: 60, max: 86_400 },
);

export const REFRESH_TOKEN_TTL_DAYS = integerEnv(
  "REFRESH_TOKEN_TTL_DAYS",
  30,
  { min: 1, max: 365 },
);

export const PASSWORD_RESET_TTL_MS = integerEnv(
  "PASSWORD_RESET_TTL_MINUTES",
  30,
  { min: 5, max: 1440 },
) * 60 * 1000;

export const EMAIL_VERIFICATION_TTL_MS = integerEnv(
  "EMAIL_VERIFICATION_TTL_HOURS",
  24,
  { min: 1, max: 168 },
) * 60 * 60 * 1000;

export const createAccessToken = (user: Document) =>
  jwt.create(
    { alg: "HS512", typ: "JWT" },
    {
      _id: user._id,
      email: user.email,
      exp: jwt.getNumericDate(ACCESS_TOKEN_TTL_SECONDS),
    },
    jwtTokenKey,
  );

export const createRefreshSecret = () =>
  `${crypto.randomUUID()}${crypto.randomUUID()}`.replace(/-/g, "");

export const createPasswordResetToken = (userId: unknown): string =>
  `${String(userId)}.${createRefreshSecret()}`;

export const createEmailVerificationToken = (userId: unknown): string =>
  `${String(userId)}.${createRefreshSecret()}`;

export const parseUserScopedToken = (
  token: string,
): { userId: string; secret: string } => {
  const separator = token.indexOf(".");
  if (separator <= 0 || separator === token.length - 1) {
    return { userId: "", secret: "" };
  }
  return {
    userId: token.slice(0, separator),
    secret: token.slice(separator + 1),
  };
};

export const parsePasswordResetToken = parseUserScopedToken;

export const hashRefreshSecret = (secret: string) => hash(secret);

export const verifyRefreshSecret = (secret: string, hashed: string) =>
  compare(secret, hashed);

export const refreshExpiryDate = () =>
  new Date(Date.now() + REFRESH_TOKEN_TTL_DAYS * 24 * 60 * 60 * 1000);
