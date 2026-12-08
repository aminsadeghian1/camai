import type { RelationDataType } from "lesan";
import { coreApp } from "../../mod.ts";
import { cameraMenuItem_pure } from "./pure.ts";

export { cameraMenuItem_pure };

export const cameraMenuItem_relations = {
  model: {
    schemaName: "cameraModel",
    type: "single" as RelationDataType,
    optional: false,
    relatedRelations: {
      menuItems: {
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
      menuItems: {
        type: "multiple" as RelationDataType,
        optional: true,
      },
    },
  },
};

export const cameraMenuItems = () =>
  coreApp.odm.newModel(
    "cameraMenuItem",
    cameraMenuItem_pure,
    cameraMenuItem_relations,
  );
