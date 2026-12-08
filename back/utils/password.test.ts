import { assertEquals } from "@std/assert";
import {
  checkPasswordPolicy,
  normalizeEmail,
  PASSWORD_MAX_BYTES,
} from "./password.ts";

Deno.test("password policy rejects short passwords", () => {
  const result = checkPasswordPolicy("short");
  assertEquals(result.ok, false);
});

Deno.test("password policy rejects common passwords", () => {
  const result = checkPasswordPolicy("password123");
  assertEquals(result.ok, false);
});

Deno.test("password policy rejects passwords containing the email local part", () => {
  const result = checkPasswordPolicy("alice-secret-1", "alice@example.com");
  assertEquals(result.ok, false);
});

Deno.test("password policy accepts a long passphrase", () => {
  const result = checkPasswordPolicy("correct horse battery staple");
  assertEquals(result.ok, true);
});

Deno.test("password policy rejects values bcrypt would truncate", () => {
  const result = checkPasswordPolicy("a".repeat(PASSWORD_MAX_BYTES + 1));
  assertEquals(result.ok, false);
});

Deno.test("email normalization is case insensitive and trims whitespace", () => {
  assertEquals(normalizeEmail("  Learner@Example.COM "), "learner@example.com");
});
