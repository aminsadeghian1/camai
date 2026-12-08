export const file_excludes: string[] = [
  "createdAt",
  "updatedAt",
  "size",
  "storageKey",
  "metadata",
];

export const user_excludes: string[] = [
  "createdAt",
  "updatedAt",
  "password",
  "passwordResetTokenHash",
  "passwordResetExpiresAt",
  "emailVerificationTokenHash",
  "emailVerificationExpiresAt",
  "settings",
];

export const session_excludes: string[] = [
  "createdAt",
  "updatedAt",
  "refreshTokenHash",
];
