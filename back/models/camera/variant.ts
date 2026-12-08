import type { RelationDataType } from "lesan";
import { coreApp } from "../../mod.ts";
import { cameraVariant_pure } from "./pure.ts";

export { cameraVariant_pure };

export const cameraVariant_relations = {
  model: {
    schemaName: "cameraModel",
    type: "single" as RelationDataType,
    optional: false,
    relatedRelations: {
      variants: {
        type: "multiple" as RelationDataType,
        optional: true,
      },
    },
  },
};

export const cameraVariants = () =>
  coreApp.odm.newModel(
    "cameraVariant",
    cameraVariant_pure,
    cameraVariant_relations,
  );
