import { isDevelopment, optionalEnv } from "./env.ts";

export type EmailTemplate =
  | "passwordReset"
  | "emailVerification"
  | "accountExists";

export interface EmailMessage {
  to: string;
  template: EmailTemplate;
  data: Record<string, string>;
}

export interface EmailDelivery {
  delivered: boolean;
  reason?: string;
}

const webhookUrl = () => optionalEnv("EMAIL_WEBHOOK_URL");

const redactedData = (data: Record<string, string>) => {
  const safe: Record<string, string> = {};
  for (const [key, value] of Object.entries(data)) {
    safe[key] = /token|secret|code/i.test(key) ? "[redacted]" : value;
  }
  return safe;
};

export const sendEmail = async (
  message: EmailMessage,
): Promise<EmailDelivery> => {
  const url = webhookUrl();

  if (!url) {
    if (isDevelopment()) {
      console.log(
        `[email:dev] ${message.template} -> ${message.to} ${
          JSON.stringify(redactedData(message.data))
        }`,
      );
      return { delivered: false, reason: "email_not_configured" };
    }
    console.error(
      `[email] EMAIL_WEBHOOK_URL is not configured; ${message.template} was not delivered.`,
    );
    return { delivered: false, reason: "email_not_configured" };
  }

  const controller = new AbortController();
  const timeout = setTimeout(() => controller.abort(), 10_000);

  try {
    const response = await fetch(url, {
      method: "POST",
      headers: {
        "content-type": "application/json",
        ...(optionalEnv("EMAIL_WEBHOOK_TOKEN")
          ? {
            authorization: `Bearer ${optionalEnv("EMAIL_WEBHOOK_TOKEN")}`,
          }
          : {}),
      },
      body: JSON.stringify(message),
      signal: controller.signal,
    });

    if (!response.ok) {
      console.error(
        `[email] delivery failed with HTTP ${response.status} for ${message.template}.`,
      );
      return { delivered: false, reason: `http_${response.status}` };
    }

    return { delivered: true };
  } catch (error) {
    console.error(
      `[email] delivery failed for ${message.template}: ${
        error instanceof Error ? error.message : "unknown_error"
      }`,
    );
    return { delivered: false, reason: "delivery_error" };
  } finally {
    clearTimeout(timeout);
  }
};
