import { assertEquals, assertFalse } from "@std/assert";
import { evaluateWindow, windowStartFor } from "./rateLimitCore.ts";

Deno.test("rate limit allows requests up to the limit", () => {
  const now = 1_700_000_000_000;
  const resetAt = now + 60_000;

  assertEquals(evaluateWindow(1, 3, resetAt, now).allowed, true);
  assertEquals(evaluateWindow(3, 3, resetAt, now).allowed, true);
  assertEquals(evaluateWindow(3, 3, resetAt, now).remaining, 0);
});

Deno.test("rate limit rejects requests beyond the limit", () => {
  const now = 1_700_000_000_000;
  const decision = evaluateWindow(4, 3, now + 60_000, now);

  assertFalse(decision.allowed);
  assertEquals(decision.remaining, 0);
  assertEquals(decision.retryAfterSeconds, 60);
});

Deno.test("window start is deterministic and never in the future", () => {
  const windowMs = 15 * 60 * 1000;
  const now = 1_700_000_123_456;
  const start = windowStartFor(now, windowMs);

  assertEquals(start % windowMs, 0);
  assertEquals(start <= now, true);
  assertEquals(now - start < windowMs, true);
});
