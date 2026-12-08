import type { RelationDataType } from "lesan";
import { coreApp } from "../../mod.ts";
import { cameraDocumentation_pure } from "./pure.ts";

export { cameraDocumentation_pure };

export const cameraDocumentation_relations = {
  model: {
    schemaName: "cameraModel",
    type: "single" as RelationDataType,
    optional: true,
    relatedRelations: {
      documentation: {
        type: "multiple" as RelationDataType,
        optional: true,
      },
    },
  },
};

export const cameraDocumentation = () =>
  coreApp.odm.newModel(
    "cameraDocumentation",
    cameraDocumentation_pure,
    cameraDocumentation_relations,
  );
