import { coreApp } from "../../../mod.ts";
import { resendVerificationFn } from "./resendVerification.fn.ts";
import { resendVerificationValidator } from "./resendVerification.val.ts";
import { setRequestId } from "@lib";

export const resendVerificationSetup = () =>
  coreApp.acts.setAct({
    schema: "user",
    actName: "resendVerification",
    preAct: [setRequestId],
    validator: resendVerificationValidator(),
    fn: resendVerificationFn,
  });
