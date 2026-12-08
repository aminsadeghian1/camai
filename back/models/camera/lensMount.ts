import type { RelationDataType } from "lesan";
import { coreApp } from "../../mod.ts";
import { cameraLensMount_pure } from "./pure.ts";

export { cameraLensMount_pure };

export const cameraLensMount_relations = {
  manufacturer: {
    schemaName: "cameraManufacturer",
    type: "single" as RelationDataType,
    optional: true,
    relatedRelations: {
      lensMounts: {
        type: "multiple" as RelationDataType,
        optional: true,
      },
    },
  },
};

export const cameraLensMounts = () =>
  coreApp.odm.newModel(
    "cameraLensMount",
    cameraLensMount_pure,
    cameraLensMount_relations,
  );
