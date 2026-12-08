const encoder = new TextEncoder();

export const PASSWORD_MIN_LENGTH = 10;
export const PASSWORD_MAX_BYTES = 72;

const COMMON_PASSWORDS = new Set([
  "1234567890",
  "12345678901",
  "123456789012",
  "password",
  "password1",
  "password123",
  "password1234",
  "qwertyuiop",
  "qwerty1234",
  "letmein123",
  "iloveyou123",
  "admin12345",
  "welcome123",
  "abc1234567",
  "changeme123",
  "trustno1",
  "sunshine1",
  "princess1",
  "football1",
  "baseball1",
  "monkey1234",
  "dragon1234",
  "master1234",
  "superman1",
  "batman1234",
]);

const COMMON_FRAGMENTS = [
  "password",
  "qwerty",
  "123456",
  "letmein",
  "welcome",
  "admin",
  "iloveyou",
];

export type PasswordPolicyResult =
  | { ok: true }
  | { ok: false; reason: string };

export const checkPasswordPolicy = (
  password: string,
  email?: string,
): PasswordPolicyResult => {
  if (typeof password !== "string" || password.length === 0) {
    return { ok: false, reason: "Password is required." };
  }

  const bytes = encoder.encode(password).length;
  if (bytes > PASSWORD_MAX_BYTES) {
    return {
      ok: false,
      reason: `Password must be at most ${PASSWORD_MAX_BYTES} bytes.`,
    };
  }
  if (password.length < PASSWORD_MIN_LENGTH) {
    return {
      ok: false,
      reason: `Password must be at least ${PASSWORD_MIN_LENGTH} characters.`,
    };
  }
  if (password.includes("\u0000")) {
    return { ok: false, reason: "Password contains an invalid character." };
  }

  const normalized = password.toLowerCase();
  if (COMMON_PASSWORDS.has(normalized)) {
    return {
      ok: false,
      reason: "Password is too common. Choose a less predictable password.",
    };
  }
  if (COMMON_FRAGMENTS.some((fragment) => normalized.includes(fragment))) {
    return {
      ok: false,
      reason: "Password contains a common word. Choose a stronger password.",
    };
  }

  if (email) {
    const localPart = email.split("@")[0]?.trim().toLowerCase();
    if (localPart && localPart.length >= 4 && normalized.includes(localPart)) {
      return {
        ok: false,
        reason: "Password must not contain your email address.",
      };
    }
  }

  return { ok: true };
};

export const normalizeEmail = (email: string): string =>
  email.trim().toLowerCase();
