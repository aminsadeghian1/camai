import { enums, object, optional } from "lesan";
import { emailPattern } from "@model";

export const resendVerificationValidator = () =>
  object({
    set: object({
      email: emailPattern,
    }),
    get: optional(
      object({
        success: optional(enums([0, 1])),
        verificationToken: optional(enums([0, 1])),
      }),
    ),
  });
