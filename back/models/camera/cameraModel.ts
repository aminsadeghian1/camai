import type { RelationDataType, RelationSortOrderType } from "lesan";
import { coreApp } from "../../mod.ts";
import { cameraModel_pure } from "./pure.ts";

export { cameraModel_pure };

export const cameraModel_relations = {
  manufacturer: {
    schemaName: "cameraManufacturer",
    type: "single" as RelationDataType,
    optional: false,
    relatedRelations: {
      models: {
        type: "multiple" as RelationDataType,
        optional: true,
        sort: { field: "nameEn", order: "asc" as RelationSortOrderType },
      },
    },
  },
  category: {
    schemaName: "cameraCategory",
    type: "single" as RelationDataType,
    optional: true,
    relatedRelations: {
      models: {
        type: "multiple" as RelationDataType,
        optional: true,
      },
    },
  },
  sensorType: {
    schemaName: "cameraSensorType",
    type: "single" as RelationDataType,
    optional: true,
    relatedRelations: {
      models: {
        type: "multiple" as RelationDataType,
        optional: true,
      },
    },
  },
  lensMount: {
    schemaName: "cameraLensMount",
    type: "single" as RelationDataType,
    optional: true,
    relatedRelations: {
      models: {
        type: "multiple" as RelationDataType,
        optional: true,
      },
    },
  },
};

export const cameraModels = () =>
  coreApp.odm.newModel(
    "cameraModel",
    cameraModel_pure,
    cameraModel_relations,
  );
