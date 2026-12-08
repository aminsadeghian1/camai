import type { RelationDataType } from "lesan";
import { coreApp } from "../../mod.ts";
import { cameraControl_pure } from "./pure.ts";

export { cameraControl_pure };

export const cameraControl_relations = {
  model: {
    schemaName: "cameraModel",
    type: "single" as RelationDataType,
    optional: false,
    relatedRelations: {
      controls: {
        type: "multiple" as RelationDataType,
        optional: true,
      },
    },
  },
  variant: {
    schemaName: "cameraVariant",
    type: "single" as RelationDataType,
    optional: true,
    relatedRelations: {
      controls: {
        type: "multiple" as RelationDataType,
        optional: true,
      },
    },
  },
};

export const cameraControls = () =>
  coreApp.odm.newModel(
    "cameraControl",
    cameraControl_pure,
    cameraControl_relations,
  );
