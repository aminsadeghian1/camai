import { assert, object } from "lesan";
import {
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
} from "./pure.ts";
import {
  validateCameraDocumentation,
  validateCameraProvenance,
} from "./validation.ts";

export type CameraSeedDocument = {
  schema: string;
  name: string;
  doc: Record<string, unknown>;
  relations?: Record<string, unknown>;
};

const PURE: Record<string, Record<string, unknown>> = {
  cameraManufacturer: cameraManufacturer_pure,
  cameraCategory: cameraCategory_pure,
  cameraSensorType: cameraSensorType_pure,
  cameraLensMount: cameraLensMount_pure,
  cameraModel: cameraModel_pure,
  cameraVariant: cameraVariant_pure,
  cameraSpecification: cameraSpecification_pure,
  cameraControl: cameraControl_pure,
  cameraMenuItem: cameraMenuItem_pure,
  cameraGuide: cameraGuide_pure,
  cameraDocumentation: cameraDocumentation_pure,
  cameraFirmware: cameraFirmware_pure,
  cameraAccessory: cameraAccessory_pure,
};

const pickPureFields = (
  pure: Record<string, unknown>,
  doc: Record<string, unknown>,
) =>
  Object.fromEntries(
    Object.keys(pure)
      .filter((key) => doc[key] !== undefined)
      .map((key) => [key, doc[key]]),
  );

export const validateCameraSeedDocuments = (
  documents: CameraSeedDocument[],
): string[] => {
  const errors: string[] = [];

  for (const item of documents) {
    const pure = PURE[item.schema];
    if (!pure) {
      errors.push(`${item.schema}/${item.name}: unknown camera schema`);
      continue;
    }

    try {
      assert(
        pickPureFields(pure, item.doc),
        object(pure as Parameters<typeof object>[0]),
      );
    } catch (error) {
      const message = error instanceof Error ? error.message : String(error);
      errors.push(`${item.schema}/${item.name}: ${message}`);
      continue;
    }

    if ("sourceUrl" in pure) {
      const provenance = validateCameraProvenance(item.doc);
      if (!provenance.valid) {
        errors.push(
          `${item.schema}/${item.name}: ${provenance.errors.join("; ")}`,
        );
      }
    }

    if (item.schema === "cameraDocumentation") {
      const documentation = validateCameraDocumentation(item.doc);
      if (!documentation.valid) {
        errors.push(
          `${item.schema}/${item.name}: ${documentation.errors.join("; ")}`,
        );
      }
    }
  }

  return errors;
};
