import { array, defaulted, enums, optional, pattern, string } from "lesan";

export const camera_source_type_array = [
  "officialManufacturer",
  "officialManual",
  "authorizedDistributor",
  "trustedReference",
  "community",
  "other",
];

export const camera_source_type_enums = enums(camera_source_type_array);

export const camera_verification_status_array = [
  "unverified",
  "pendingVerification",
  "verified",
  "disputed",
  "deprecated",
];

export const camera_verification_status_enums = enums(
  camera_verification_status_array,
);

export const camera_spec_type_array = [
  "sensor",
  "resolution",
  "imageFormat",
  "iso",
  "shutter",
  "autofocus",
  "metering",
  "exposureMode",
  "whiteBalance",
  "video",
  "lensMount",
  "control",
  "menu",
  "tutorial",
  "troubleshooting",
  "lens",
  "accessory",
  "firmware",
  "reference",
  "other",
];

export const camera_spec_type_enums = enums(camera_spec_type_array);

export const camera_value_type_array = [
  "text",
  "number",
  "range",
  "boolean",
  "list",
];

export const camera_value_type_enums = enums(camera_value_type_array);

export const camera_guide_kind_array = ["tutorial", "troubleshooting"];

export const camera_guide_kind_enums = enums(camera_guide_kind_array);

export const camera_accessory_type_array = ["lens", "accessory"];

export const camera_accessory_type_enums = enums(camera_accessory_type_array);

export const camera_document_type_array = [
  "userManual",
  "specSheet",
  "firmwareReleaseNotes",
  "troubleshooting",
  "pressRelease",
  "other",
];

export const camera_document_type_enums = enums(camera_document_type_array);

export const camera_document_language_array = ["en", "fa", "other"];

export const camera_document_language_enums = enums(
  camera_document_language_array,
);

export const camera_date_pattern = pattern(
  string(),
  /^\d{4}-\d{2}-\d{2}(T\d{2}:\d{2}:\d{2}(\.\d+)?(Z|[+-]\d{2}:\d{2})?)?$/,
);

export const camera_url_pattern = pattern(
  string(),
  /^https?:\/\/[^\s]+$/i,
);

export const cameraProvenance = {
  sourceUrl: camera_url_pattern,
  sourceType: camera_source_type_enums,
  sourceTitle: optional(string()),
  publisher: optional(string()),
  verificationStatus: defaulted(
    camera_verification_status_enums,
    "unverified",
  ),
  lastVerifiedAt: camera_date_pattern,
  uncertaintyNotes: optional(string()),
  regionalVariations: optional(string()),
};

export const cameraIdentity = {
  key: string(),
  nameEn: string(),
  nameFa: optional(string()),
};

export const cameraDescription = {
  descriptionEn: optional(string()),
  descriptionFa: optional(string()),
};

export const cameraTags = {
  tags: optional(array(string())),
};
