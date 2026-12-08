import type { RelationDataType } from "lesan";
import { coreApp } from "../../mod.ts";
import { cameraGuide_pure } from "./pure.ts";

export { cameraGuide_pure };

export const cameraGuide_relations = {
  model: {
    schemaName: "cameraModel",
    type: "single" as RelationDataType,
    optional: true,
    relatedRelations: {
      guides: {
        type: "multiple" as RelationDataType,
        optional: true,
      },
    },
  },
};

export const cameraGuides = () =>
  coreApp.odm.newModel("cameraGuide", cameraGuide_pure, cameraGuide_relations);
