import { coreApp } from "../../../mod.ts";
import { verifyEmailFn } from "./verifyEmail.fn.ts";
import { verifyEmailValidator } from "./verifyEmail.val.ts";
import { setRequestId } from "@lib";

export const verifyEmailSetup = () =>
  coreApp.acts.setAct({
    schema: "user",
    actName: "verifyEmail",
    preAct: [setRequestId],
    validator: verifyEmailValidator(),
    fn: verifyEmailFn,
  });
