import { type ActFn, object, objectIdValidation, optional } from "lesan";
import {
  cameraAccessory,
  cameraCategory,
  cameraControl,
  cameraDocumentationModel,
  cameraFirmwareModel,
  cameraGuide,
  cameraLensMount,
  cameraManufacturer,
  cameraMenuItem,
  cameraModel,
  cameraSensorType,
  cameraSpecification,
  cameraVariant,
  coreApp,
  selectStruct,
} from "../../mod.ts";
import {
  camera_accessory_type_enums,
  camera_document_language_enums,
  camera_document_type_enums,
  camera_guide_kind_enums,
  camera_spec_type_enums,
  cameraAccessory_pure,
  cameraCategory_pure,
  cameraControl_pure,
  cameraDocumentation_pure,
  cameraFirmware_pure,
  cameraGuide_pure,
  cameraLensMount_pure,
  cameraManufacturer_pure,
  cameraMenuItem_pure,
  cameraModel_pure,
  cameraSensorType_pure,
  cameraSpecification_pure,
  cameraVariant_pure,
} from "@model";
import {
  activeRoleMixin,
  ALL_ROLES,
  assertCameraPublishable,
  type CrudConfig,
  currentContentAccess,
  grantAccess,
  loadCameraModelKnowledge,
  registerCrud,
  setTokens,
  setUser,
} from "@lib";

const staffRoles = ["Manager", "Admin", "ContentEditor"] as const;

const lifecycle = {
  readRoles: ALL_ROLES,
  writeRoles: [...staffRoles],
  removeRoles: ["Manager", "Admin"] as CrudConfig["removeRoles"],
  publishRoles: [...staffRoles],
  publishedOnlyForLearners: true,
  immutableWhenPublished: true,
  publishable: true,
  auditWrites: true,
};

const provenancePublish = async (doc: Record<string, unknown>) =>
  await assertCameraPublishable(doc);

export const cameraManufacturerSetup = () =>
  registerCrud({
    schema: "cameraManufacturer",
    model: cameraManufacturer as unknown as CrudConfig["model"],
    pure: cameraManufacturer_pure,
    relations: [],
    ...lifecycle,
    searchFields: ["key", "nameEn", "nameFa"],
    sortFields: ["_id", "key", "nameEn", "createdAt", "updatedAt"],
  });

export const cameraCategorySetup = () =>
  registerCrud({
    schema: "cameraCategory",
    model: cameraCategory as unknown as CrudConfig["model"],
    pure: cameraCategory_pure,
    relations: [],
    ...lifecycle,
    searchFields: ["key", "nameEn", "nameFa"],
    sortFields: ["_id", "key", "nameEn", "createdAt", "updatedAt"],
  });

export const cameraSensorTypeSetup = () =>
  registerCrud({
    schema: "cameraSensorType",
    model: cameraSensorType as unknown as CrudConfig["model"],
    pure: cameraSensorType_pure,
    relations: [],
    ...lifecycle,
    searchFields: ["key", "nameEn", "nameFa", "descriptionEn"],
    sortFields: ["_id", "key", "nameEn", "createdAt", "updatedAt"],
    validatePublish: provenancePublish,
  });

export const cameraLensMountSetup = () =>
  registerCrud({
    schema: "cameraLensMount",
    model: cameraLensMount as unknown as CrudConfig["model"],
    pure: cameraLensMount_pure,
    relations: [
      { field: "manufacturer", name: "manufacturer", optional: true },
    ],
    ...lifecycle,
    searchFields: ["key", "nameEn", "nameFa", "descriptionEn"],
    sortFields: ["_id", "key", "nameEn", "createdAt", "updatedAt"],
    validatePublish: provenancePublish,
  });

export const cameraModelSetup = () =>
  registerCrud({
    schema: "cameraModel",
    model: cameraModel as unknown as CrudConfig["model"],
    pure: cameraModel_pure,
    relations: [
      { field: "manufacturer", name: "manufacturer", optional: false },
      { field: "category", name: "category", optional: true },
      { field: "sensorType", name: "sensorType", optional: true },
      { field: "lensMount", name: "lensMount", optional: true },
    ],
    ...lifecycle,
    searchFields: [
      "key",
      "nameEn",
      "nameFa",
      "modelCode",
      "descriptionEn",
      "descriptionFa",
    ],
    sortFields: ["_id", "key", "nameEn", "releaseYear", "createdAt"],
    validatePublish: provenancePublish,
  });

export const cameraVariantSetup = () =>
  registerCrud({
    schema: "cameraVariant",
    model: cameraVariant as unknown as CrudConfig["model"],
    pure: cameraVariant_pure,
    relations: [{ field: "model", name: "model", optional: false }],
    ...lifecycle,
    searchFields: [
      "key",
      "nameEn",
      "nameFa",
      "modelCode",
      "region",
      "differencesEn",
    ],
    sortFields: ["_id", "key", "nameEn", "region", "createdAt"],
    validatePublish: provenancePublish,
  });

export const cameraSpecificationSetup = () =>
  registerCrud({
    schema: "cameraSpecification",
    model: cameraSpecification as unknown as CrudConfig["model"],
    pure: cameraSpecification_pure,
    relations: [
      { field: "model", name: "model", optional: false },
      { field: "variant", name: "variant", optional: true },
    ],
    ...lifecycle,
    filterFields: {
      specType: optional(camera_spec_type_enums),
    },
    searchFields: [
      "key",
      "labelEn",
      "labelFa",
      "valueText",
      "notesEn",
      "notesFa",
    ],
    sortFields: ["_id", "specType", "key", "createdAt", "updatedAt"],
    validatePublish: provenancePublish,
  });

export const cameraControlSetup = () =>
  registerCrud({
    schema: "cameraControl",
    model: cameraControl as unknown as CrudConfig["model"],
    pure: cameraControl_pure,
    relations: [
      { field: "model", name: "model", optional: false },
      { field: "variant", name: "variant", optional: true },
    ],
    ...lifecycle,
    searchFields: [
      "key",
      "labelEn",
      "labelFa",
      "functionEn",
      "functionFa",
    ],
    sortFields: ["_id", "key", "createdAt", "updatedAt"],
    validatePublish: provenancePublish,
  });

export const cameraMenuItemSetup = () =>
  registerCrud({
    schema: "cameraMenuItem",
    model: cameraMenuItem as unknown as CrudConfig["model"],
    pure: cameraMenuItem_pure,
    relations: [
      { field: "model", name: "model", optional: false },
      { field: "variant", name: "variant", optional: true },
    ],
    ...lifecycle,
    searchFields: [
      "key",
      "labelEn",
      "labelFa",
      "descriptionEn",
      "descriptionFa",
    ],
    sortFields: ["_id", "key", "createdAt", "updatedAt"],
    validatePublish: provenancePublish,
  });

export const cameraGuideSetup = () =>
  registerCrud({
    schema: "cameraGuide",
    model: cameraGuide as unknown as CrudConfig["model"],
    pure: cameraGuide_pure,
    relations: [{ field: "model", name: "model", optional: true }],
    ...lifecycle,
    filterFields: {
      kind: optional(camera_guide_kind_enums),
    },
    searchFields: [
      "key",
      "titleEn",
      "titleFa",
      "bodyEn",
      "bodyFa",
      "problemEn",
      "problemFa",
    ],
    sortFields: ["_id", "kind", "titleEn", "createdAt", "updatedAt"],
    validatePublish: provenancePublish,
  });

export const cameraAccessorySetup = () =>
  registerCrud({
    schema: "cameraAccessory",
    model: cameraAccessory as unknown as CrudConfig["model"],
    pure: cameraAccessory_pure,
    relations: [
      { field: "mount", name: "mount", optional: true },
      {
        field: "compatibleModels",
        name: "compatibleModels",
        optional: true,
        multiple: true,
      },
    ],
    ...lifecycle,
    filterFields: {
      accessoryType: optional(camera_accessory_type_enums),
    },
    searchFields: [
      "key",
      "nameEn",
      "nameFa",
      "partNumber",
      "descriptionEn",
      "descriptionFa",
    ],
    sortFields: ["_id", "nameEn", "accessoryType", "createdAt"],
    validatePublish: provenancePublish,
  });

export const cameraFirmwareSetup = () =>
  registerCrud({
    schema: "cameraFirmware",
    model: cameraFirmwareModel as unknown as CrudConfig["model"],
    pure: cameraFirmware_pure,
    relations: [{ field: "model", name: "model", optional: false }],
    ...lifecycle,
    searchFields: ["key", "firmwareVersion", "notesEn", "notesFa"],
    sortFields: ["_id", "firmwareVersion", "releaseDate", "createdAt"],
    validatePublish: provenancePublish,
  });

export const cameraDocumentationSetup = () =>
  registerCrud({
    schema: "cameraDocumentation",
    model: cameraDocumentationModel as unknown as CrudConfig["model"],
    pure: cameraDocumentation_pure,
    relations: [{ field: "model", name: "model", optional: true }],
    ...lifecycle,
    filterFields: {
      documentType: optional(camera_document_type_enums),
      language: optional(camera_document_language_enums),
    },
    searchFields: ["key", "titleEn", "titleFa", "url"],
    sortFields: ["_id", "documentType", "key", "createdAt"],
    validatePublish: provenancePublish,
  });

export const cameraModelKnowledgeSetup = () => {
  coreApp.acts.setAct({
    schema: "cameraModel",
    actName: "getKnowledge",
    fn: (async (body) => {
      const { set } = body.details;
      const { staff } = await currentContentAccess();
      return await loadCameraModelKnowledge(String(set._id), {
        includeDrafts: staff,
      });
    }) as ActFn,
    preAct: [
      setTokens,
      setUser,
      grantAccess([{ roles: ALL_ROLES }]),
    ],
    validator: object({
      set: object({
        ...activeRoleMixin,
        _id: objectIdValidation,
      }),
      get: optional(selectStruct("cameraModel", 2)),
    }),
  });
};

export const cameraSetup = () => {
  cameraManufacturerSetup();
  cameraCategorySetup();
  cameraSensorTypeSetup();
  cameraLensMountSetup();
  cameraModelSetup();
  cameraVariantSetup();
  cameraSpecificationSetup();
  cameraControlSetup();
  cameraMenuItemSetup();
  cameraGuideSetup();
  cameraAccessorySetup();
  cameraFirmwareSetup();
  cameraDocumentationSetup();
  cameraModelKnowledgeSetup();
};
