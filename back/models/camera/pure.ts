import {
  array,
  boolean,
  defaulted,
  enums,
  number,
  optional,
  string,
} from "lesan";
import { contentCommon } from "../content.ts";
import {
  camera_accessory_type_enums,
  camera_date_pattern,
  camera_document_language_enums,
  camera_document_type_enums,
  camera_guide_kind_enums,
  camera_spec_type_enums,
  camera_url_pattern,
  camera_value_type_enums,
  cameraDescription,
  cameraIdentity,
  cameraProvenance,
  cameraTags,
} from "./common.ts";

export const cameraManufacturer_pure = {
  ...cameraIdentity,
  country: optional(string()),
  website: optional(camera_url_pattern),
  ...cameraDescription,
  ...contentCommon,
};

export const cameraCategory_pure = {
  ...cameraIdentity,
  ...cameraDescription,
  ...contentCommon,
};

export const cameraSensorType_pure = {
  ...cameraIdentity,
  sensorWidthMm: optional(number()),
  sensorHeightMm: optional(number()),
  cropFactor: optional(number()),
  stabilization: optional(string()),
  ...cameraDescription,
  ...cameraProvenance,
  ...contentCommon,
};

export const cameraLensMount_pure = {
  ...cameraIdentity,
  flangeDistanceMm: optional(number()),
  ...cameraDescription,
  ...cameraProvenance,
  ...contentCommon,
};

export const cameraModel_pure = {
  ...cameraIdentity,
  modelCode: optional(string()),
  releaseYear: optional(number()),
  ...cameraDescription,
  ...cameraTags,
  ...cameraProvenance,
  ...contentCommon,
};

export const cameraVariant_pure = {
  ...cameraIdentity,
  modelCode: optional(string()),
  region: optional(string()),
  differencesEn: optional(string()),
  differencesFa: optional(string()),
  ...cameraDescription,
  ...cameraProvenance,
  ...contentCommon,
};

export const cameraSpecification_pure = {
  key: string(),
  specType: camera_spec_type_enums,
  labelEn: string(),
  labelFa: optional(string()),
  valueType: defaulted(camera_value_type_enums, "text"),
  valueText: string(),
  valueNumber: optional(number()),
  valueMin: optional(number()),
  valueMax: optional(number()),
  valueList: optional(array(string())),
  unit: optional(string()),
  notesEn: optional(string()),
  notesFa: optional(string()),
  ...cameraTags,
  ...cameraProvenance,
  ...contentCommon,
};

export const cameraControl_pure = {
  key: string(),
  labelEn: string(),
  labelFa: optional(string()),
  controlType: optional(string()),
  locationEn: optional(string()),
  locationFa: optional(string()),
  functionEn: string(),
  functionFa: optional(string()),
  customizable: optional(boolean()),
  ...cameraTags,
  ...cameraProvenance,
  ...contentCommon,
};

export const cameraMenuItem_pure = {
  key: string(),
  path: array(string()),
  labelEn: string(),
  labelFa: optional(string()),
  settingType: optional(string()),
  options: optional(array(string())),
  defaultValue: optional(string()),
  descriptionEn: optional(string()),
  descriptionFa: optional(string()),
  ...cameraTags,
  ...cameraProvenance,
  ...contentCommon,
};

export const cameraGuide_pure = {
  key: string(),
  kind: camera_guide_kind_enums,
  titleEn: string(),
  titleFa: optional(string()),
  bodyEn: string(),
  bodyFa: optional(string()),
  difficulty: optional(enums(["beginner", "intermediate", "advanced"])),
  problemEn: optional(string()),
  problemFa: optional(string()),
  causes: optional(array(string())),
  steps: optional(array(string())),
  ...cameraTags,
  ...cameraProvenance,
  ...contentCommon,
};

export const cameraDocumentation_pure = {
  key: string(),
  titleEn: string(),
  titleFa: optional(string()),
  documentType: camera_document_type_enums,
  language: camera_document_language_enums,
  url: camera_url_pattern,
  documentVersion: optional(string()),
  ...cameraTags,
  ...cameraProvenance,
  ...contentCommon,
};

export const cameraFirmware_pure = {
  key: string(),
  firmwareVersion: string(),
  releaseDate: optional(camera_date_pattern),
  downloadUrl: optional(string()),
  checksum: optional(string()),
  notesEn: optional(string()),
  notesFa: optional(string()),
  ...cameraTags,
  ...cameraProvenance,
  ...contentCommon,
};

export const cameraAccessory_pure = {
  key: string(),
  accessoryType: camera_accessory_type_enums,
  nameEn: string(),
  nameFa: optional(string()),
  partNumber: optional(string()),
  focalLengthMin: optional(number()),
  focalLengthMax: optional(number()),
  apertureMin: optional(number()),
  apertureMax: optional(number()),
  descriptionEn: optional(string()),
  descriptionFa: optional(string()),
  ...cameraTags,
  ...cameraProvenance,
  ...contentCommon,
};
