import { db } from "../mod.ts";
import { throwError } from "./throwError.ts";
import { evaluateWindow, windowStartFor } from "./rateLimitCore.ts";
import type { RateLimitDecision } from "./rateLimitCore.ts";
import { booleanEnv } from "./env.ts";
import type { MyContext } from "./context.ts";

export interface RateLimitOptions {
  action: string;
  subject: string;
  limit: number;
  windowMs: number;
}

const collection = () =>
  db.collection<{ _id: string; count: number }>("rateLimit");

export const subjectHash = async (value: string): Promise<string> => {
  const digest = await crypto.subtle.digest(
    "SHA-256",
    new TextEncoder().encode(value.trim().toLowerCase()),
  );
  return Array.from(new Uint8Array(digest))
    .map((byte) => byte.toString(16).padStart(2, "0"))
    .join("");
};

export const consumeRateLimit = async (
  options: RateLimitOptions,
  now = Date.now(),
): Promise<RateLimitDecision> => {
  const windowStart = windowStartFor(now, options.windowMs);
  const resetAt = windowStart + options.windowMs;
  const id = `${options.action}:${options.subject}:${windowStart}`;

  const result = await collection().findOneAndUpdate(
    { _id: id },
    {
      $inc: { count: 1 },
      $setOnInsert: { expiresAt: new Date(resetAt) },
    },
    { upsert: true, returnDocument: "after" },
  );

  const document = (result as { value?: { count?: number } } | null)?.value ??
    (result as { count?: number } | null);
  const count = document?.count ?? 1;

  return evaluateWindow(count, options.limit, resetAt, now);
};

export const enforceRateLimit = async (
  options: RateLimitOptions,
): Promise<RateLimitDecision> => {
  const decision = await consumeRateLimit(options);
  if (!decision.allowed) {
    throwError(
      `RATE_LIMITED: Too many requests. Retry after ${decision.retryAfterSeconds} seconds.`,
    );
  }
  return decision;
};

export const clientIp = (ctx?: MyContext): string => {
  const headers = ctx?.Headers;
  if (!headers) return "unknown";
  const trustProxy = booleanEnv("TRUST_PROXY", false);
  if (trustProxy) {
    const forwarded = headers.get("x-forwarded-for");
    const first = forwarded?.split(",")[0]?.trim();
    if (first) return first;
  }
  return headers.get("x-real-ip")?.trim() ||
    headers.get("cf-connecting-ip")?.trim() ||
    "unknown";
};
