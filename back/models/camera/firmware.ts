import type { RelationDataType } from "lesan";
import { coreApp } from "../../mod.ts";
import { cameraFirmware_pure } from "./pure.ts";

export { cameraFirmware_pure };

export const cameraFirmware_relations = {
  model: {
    schemaName: "cameraModel",
    type: "single" as RelationDataType,
    optional: false,
    relatedRelations: {
      firmware: {
        type: "multiple" as RelationDataType,
        optional: true,
      },
    },
  },
};

export const cameraFirmware = () =>
  coreApp.odm.newModel(
    "cameraFirmware",
    cameraFirmware_pure,
    cameraFirmware_relations,
  );
