import type { RelationDataType } from "lesan";
import { coreApp } from "../../mod.ts";
import { cameraSpecification_pure } from "./pure.ts";

export { cameraSpecification_pure };

export const cameraSpecification_relations = {
  model: {
    schemaName: "cameraModel",
    type: "single" as RelationDataType,
    optional: false,
    relatedRelations: {
      specifications: {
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
      specifications: {
        type: "multiple" as RelationDataType,
        optional: true,
      },
    },
  },
};

export const cameraSpecifications = () =>
  coreApp.odm.newModel(
    "cameraSpecification",
    cameraSpecification_pure,
    cameraSpecification_relations,
  );
