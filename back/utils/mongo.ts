export const isDuplicateKeyError = (error: unknown): boolean => {
  if (!error || typeof error !== "object") return false;
  const candidate = error as { code?: number; message?: string };
  return candidate.code === 11000 ||
    /E11000 duplicate key/i.test(candidate.message ?? "");
};
