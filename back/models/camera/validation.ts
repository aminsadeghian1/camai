import {
  camera_document_language_array,
  camera_document_type_array,
  camera_source_type_array,
  camera_verification_status_array,
} from "./common.ts";

export const OFFICIAL_SOURCE_TYPES = new Set([
  "officialManufacturer",
  "officialManual",
  "authorizedDistributor",
]);

export const NON_PUBLISHABLE_VERIFICATION = new Set([
  "disputed",
  "deprecated",
]);

export type CameraProvenanceFields = {
  sourceUrl?: unknown;
  sourceType?: unknown;
  verificationStatus?: unknown;
  lastVerifiedAt?: unknown;
  uncertaintyNotes?: unknown;
  regionalVariations?: unknown;
};

export type CameraDocumentationFields = {
  documentType?: unknown;
  language?: unknown;
  url?: unknown;
};

export type CameraValidationResult = {
  valid: boolean;
  errors: string[];
};

const isHttpUrl = (value: unknown): boolean => {
  if (typeof value !== "string") return false;
  try {
    const url = new URL(value);
    return url.protocol === "http:" || url.protocol === "https:";
  } catch {
    return false;
  }
};

const isDateValue = (value: unknown): boolean => {
  if (value instanceof Date) return !Number.isNaN(value.getTime());
  if (typeof value === "string") {
    return !Number.isNaN(new Date(value).getTime());
  }
  return false;
};

export const validateCameraProvenance = (
  doc: CameraProvenanceFields,
): CameraValidationResult => {
  const errors: string[] = [];

  if (!isHttpUrl(doc.sourceUrl)) {
    errors.push("sourceUrl must be an absolute http(s) URL");
  }

  if (
    typeof doc.sourceType !== "string" ||
    !camera_source_type_array.includes(doc.sourceType as never)
  ) {
    errors.push(
      `sourceType must be one of: ${camera_source_type_array.join(", ")}`,
    );
  }

  if (
    typeof doc.verificationStatus !== "string" ||
    !camera_verification_status_array.includes(
      doc.verificationStatus as never,
    )
  ) {
    errors.push(
      `verificationStatus must be one of: ${
        camera_verification_status_array.join(", ")
      }`,
    );
  }

  if (!isDateValue(doc.lastVerifiedAt)) {
    errors.push("lastVerifiedAt must be a valid date");
  }

  if (
    doc.verificationStatus === "verified" &&
    !OFFICIAL_SOURCE_TYPES.has(String(doc.sourceType))
  ) {
    errors.push(
      "verified specifications require an official manufacturer source",
    );
  }

  return { valid: errors.length === 0, errors };
};

export const validateCameraDocumentation = (
  doc: CameraDocumentationFields,
): CameraValidationResult => {
  const errors: string[] = [];

  if (
    typeof doc.documentType !== "string" ||
    !camera_document_type_array.includes(doc.documentType as never)
  ) {
    errors.push(
      `documentType must be one of: ${camera_document_type_array.join(", ")}`,
    );
  }

  if (
    typeof doc.language !== "string" ||
    !camera_document_language_array.includes(doc.language as never)
  ) {
    errors.push(
      `language must be one of: ${camera_document_language_array.join(", ")}`,
    );
  }

  if (!isHttpUrl(doc.url)) {
    errors.push("url must be an absolute http(s) URL");
  }

  return { valid: errors.length === 0, errors };
};
