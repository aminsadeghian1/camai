import type { RelationDataType, RelationSortOrderType } from "lesan";
import { coreApp } from "../../mod.ts";
import { cameraAccessory_pure } from "./pure.ts";

export { cameraAccessory_pure };

export const cameraAccessory_relations = {
  mount: {
    schemaName: "cameraLensMount",
    type: "single" as RelationDataType,
    optional: true,
    relatedRelations: {
      lenses: {
        type: "multiple" as RelationDataType,
        optional: true,
        sort: { field: "nameEn", order: "asc" as RelationSortOrderType },
      },
    },
  },
  compatibleModels: {
    schemaName: "cameraModel",
    type: "multiple" as RelationDataType,
    optional: true,
    relatedRelations: {
      accessories: {
        type: "multiple" as RelationDataType,
        optional: true,
        sort: { field: "nameEn", order: "asc" as RelationSortOrderType },
      },
    },
  },
};

export const cameraAccessories = () =>
  coreApp.odm.newModel(
    "cameraAccessory",
    cameraAccessory_pure,
    cameraAccessory_relations,
  );
