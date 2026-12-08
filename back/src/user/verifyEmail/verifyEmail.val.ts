import { enums, object, optional, string } from "lesan";

export const verifyEmailValidator = () =>
  object({
    set: object({
      token: string(),
    }),
    get: optional(
      object({
        success: optional(enums([0, 1])),
        emailVerified: optional(enums([0, 1])),
      }),
    ),
  });
