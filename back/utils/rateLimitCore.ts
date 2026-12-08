export interface RateLimitDecision {
  allowed: boolean;
  limit: number;
  remaining: number;
  resetAt: number;
  retryAfterSeconds: number;
}

export const evaluateWindow = (
  count: number,
  limit: number,
  resetAt: number,
  now: number,
): RateLimitDecision => {
  const remaining = Math.max(0, limit - Math.max(0, count));
  return {
    allowed: count <= limit,
    limit,
    remaining,
    resetAt,
    retryAfterSeconds: Math.max(0, Math.ceil((resetAt - now) / 1000)),
  };
};

export const windowStartFor = (now: number, windowMs: number): number =>
  Math.floor(now / windowMs) * windowMs;
