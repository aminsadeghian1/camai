const encoder = new TextEncoder();

export const APP_ENVS = [
  "development",
  "test",
  "staging",
  "production",
] as const;

export type AppEnv = (typeof APP_ENVS)[number];

const read = (name: string): string | undefined => {
  const value = Deno.env.get(name);
  if (value === undefined) return undefined;
  const trimmed = value.trim();
  return trimmed.length ? trimmed : undefined;
};

export const appEnv = (): AppEnv => {
  const value = (read("ENV") ?? "development").toLowerCase();
  if (!(APP_ENVS as readonly string[]).includes(value)) {
    throw new Error(
      `ENV must be one of ${APP_ENVS.join(", ")}; received "${value}".`,
    );
  }
  return value as AppEnv;
};

export const isProduction = (): boolean => appEnv() === "production";

export const isDevelopment = (): boolean => appEnv() === "development";

export const requiredSecret = (name: string, minBytes = 32): string => {
  const value = Deno.env.get(name);
  if (!value || encoder.encode(value).length < minBytes) {
    throw new Error(
      `${name} must be set and contain at least ${minBytes} bytes.`,
    );
  }
  return value;
};

export const optionalEnv = (name: string): string | undefined => read(name);

export const integerEnv = (
  name: string,
  fallback: number,
  bounds: { min?: number; max?: number } = {},
): number => {
  const raw = read(name);
  const value = raw === undefined ? fallback : Number(raw);

  if (!Number.isFinite(value) || !Number.isInteger(value)) {
    throw new Error(`${name} must be an integer.`);
  }
  if (bounds.min !== undefined && value < bounds.min) {
    throw new Error(`${name} must be at least ${bounds.min}.`);
  }
  if (bounds.max !== undefined && value > bounds.max) {
    throw new Error(`${name} must be at most ${bounds.max}.`);
  }
  return value;
};

export const booleanEnv = (name: string, fallback: boolean): boolean => {
  const raw = read(name)?.toLowerCase();
  if (raw === undefined) return fallback;
  if (["1", "true", "yes", "on"].includes(raw)) return true;
  if (["0", "false", "no", "off"].includes(raw)) return false;
  throw new Error(`${name} must be a boolean (true/false).`);
};

export const emailVerificationRequired = (): boolean =>
  booleanEnv("REQUIRE_EMAIL_VERIFICATION", isProduction());

export const passwordResetTokenExposed = (): boolean =>
  isDevelopment() &&
  booleanEnv("PASSWORD_RESET_EXPOSE_TOKEN", true);

export const emailVerificationTokenExposed = (): boolean =>
  isDevelopment() &&
  booleanEnv("EMAIL_VERIFICATION_EXPOSE_TOKEN", true);

export const corsOrigins = (): string[] =>
  (read("CORS_ORIGINS") ?? "http://localhost:3000")
    .split(",")
    .map((origin) => origin.trim())
    .filter(Boolean);

export const validateEnvironment = (): void => {
  const env = appEnv();
  const production = env === "production";

  requiredSecret("TOKEN_KEY");
  requiredSecret("MEDIA_SECRET");

  if (Deno.env.get("TOKEN_KEY") === Deno.env.get("MEDIA_SECRET")) {
    throw new Error("TOKEN_KEY and MEDIA_SECRET must be different values.");
  }

  const mongoUri = read("MONGO_URI") ?? "mongodb://127.0.0.1:27017/";
  if (!/^mongodb(\+srv)?:\/\//.test(mongoUri)) {
    throw new Error("MONGO_URI must be a mongodb:// or mongodb+srv:// URI.");
  }
  if (production && !mongoUri.startsWith("mongodb+srv://")) {
    const hasTls = /[?&]tls=true/.test(mongoUri);
    if (!hasTls) {
      console.warn(
        "[config] MONGO_URI is not using mongodb+srv or tls=true. " +
          "Production MongoDB traffic must be encrypted in transit.",
      );
    }
  }

  integerEnv("APP_PORT", 1405, { min: 1, max: 65535 });
  integerEnv("MEDIA_PORT", 1406, { min: 1, max: 65535 });
  integerEnv("HEALTH_PORT", 1407, { min: 1, max: 65535 });
  integerEnv("ACCESS_TOKEN_TTL_SECONDS", 900, { min: 60, max: 86_400 });
  integerEnv("REFRESH_TOKEN_TTL_DAYS", 30, { min: 1, max: 365 });

  const storage = (read("STORAGE_DRIVER") ?? "local").toLowerCase();
  if (!["local", "s3"].includes(storage)) {
    throw new Error("STORAGE_DRIVER must be 'local' or 's3'.");
  }
  if (storage === "s3") {
    for (
      const name of [
        "S3_ENDPOINT",
        "S3_BUCKET",
        "S3_ACCESS_KEY_ID",
        "S3_SECRET_ACCESS_KEY",
      ]
    ) {
      if (!read(name)) throw new Error(`${name} is required for S3 storage.`);
    }
  }

  if (production && booleanEnv("PASSWORD_RESET_EXPOSE_TOKEN", false)) {
    throw new Error(
      "PASSWORD_RESET_EXPOSE_TOKEN must be disabled in production.",
    );
  }

  if (production && booleanEnv("EMAIL_VERIFICATION_EXPOSE_TOKEN", false)) {
    throw new Error(
      "EMAIL_VERIFICATION_EXPOSE_TOKEN must be disabled in production.",
    );
  }

  const origins = corsOrigins();
  if (production && origins.includes("*")) {
    throw new Error(
      "CORS_ORIGINS must list explicit origins in production; '*' is not allowed.",
    );
  }

  const aiQuota = integerEnv("AI_DAILY_QUOTA", 20, { min: 0 });
  if (aiQuota === 0) {
    console.warn("[config] AI_DAILY_QUOTA=0 disables AI reviews.");
  }
};
