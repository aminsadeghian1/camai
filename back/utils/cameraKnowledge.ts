import { ObjectId } from "lesan";
import { coreApp } from "../mod.ts";
import { throwError } from "./throwError.ts";
import { cameraKnowledgeCollections } from "../models/camera/collections.ts";
import {
  type CameraProvenanceFields,
  type CameraValidationResult,
  NON_PUBLISHABLE_VERIFICATION,
  validateCameraDocumentation,
  validateCameraProvenance,
} from "../models/camera/validation.ts";
export { cameraKnowledgeCollections };
export {
  type CameraProvenanceFields,
  type CameraValidationResult,
  validateCameraDocumentation,
  validateCameraProvenance,
};

export const assertCameraPublishable = (doc: Record<string, unknown>) => {
  if (doc.status === "Published") return;

  const verificationStatus = String(doc.verificationStatus ?? "");
  if (NON_PUBLISHABLE_VERIFICATION.has(verificationStatus)) {
    return throwError(
      `VALIDATION_FAILED: ${verificationStatus} camera knowledge cannot be published until re-verified`,
    );
  }

  const provenance = validateCameraProvenance(doc);
  if (!provenance.valid) {
    return throwError(
      `VALIDATION_FAILED: ${provenance.errors.join("; ")}`,
    );
  }

  if (typeof doc.valueText === "string" && !doc.valueText.trim()) {
    return throwError("VALIDATION_FAILED: valueText cannot be empty");
  }
};

const cameraCollection = (name: string) => coreApp.odm.getCollection(name);

const listForModel = async (
  collectionName: string,
  modelId: ObjectId,
  includeDrafts: boolean,
  filter: Record<string, unknown> = {},
  sort: Record<string, 1 | -1> = { _id: 1 },
) => {
  const queued = cameraCollection(collectionName).find({
    "model._id": modelId,
    ...(includeDrafts ? {} : { status: "Published" }),
    ...filter,
  });
  const sorted = Object.keys(sort).length ? queued.sort(sort) : queued;
  return await sorted.toArray();
};

export const loadCameraModelKnowledge = async (
  modelId: string,
  options: { includeDrafts?: boolean } = {},
) => {
  if (!ObjectId.isValid(modelId)) {
    return throwError("VALIDATION_FAILED: Invalid camera model id");
  }

  const includeDrafts = options.includeDrafts === true;
  const _id = new ObjectId(modelId);
  const model = await cameraCollection("cameraModel").findOne({
    _id,
    ...(includeDrafts ? {} : { status: "Published" }),
  });

  if (!model) return throwError("NOT_FOUND: Published camera model not found");

  const [
    variants,
    specifications,
    controls,
    menuItems,
    guides,
    firmware,
    documentation,
    accessories,
  ] = await Promise.all([
    listForModel("cameraVariant", _id, includeDrafts),
    listForModel("cameraSpecification", _id, includeDrafts, {}, {
      specType: 1,
      key: 1,
    }),
    listForModel("cameraControl", _id, includeDrafts, {}, { key: 1 }),
    listForModel("cameraMenuItem", _id, includeDrafts, {}, {
      path: 1,
      key: 1,
    }),
    listForModel("cameraGuide", _id, includeDrafts, {}, {
      kind: 1,
      key: 1,
    }),
    listForModel("cameraFirmware", _id, includeDrafts, {}, {
      releaseDate: -1,
      firmwareVersion: -1,
    }),
    listForModel("cameraDocumentation", _id, includeDrafts, {}, {
      documentType: 1,
      key: 1,
    }),
    cameraCollection("cameraAccessory").find({
      "compatibleModels._id": _id,
      ...(includeDrafts ? {} : { status: "Published" }),
    }).sort({ accessoryType: 1, nameEn: 1 }).toArray(),
  ]);

  return {
    model,
    variants,
    specifications,
    controls,
    menuItems,
    guides,
    firmware,
    documentation,
    accessories,
  };
};
