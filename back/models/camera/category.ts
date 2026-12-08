import { coreApp } from "../../mod.ts";
import { cameraCategory_pure } from "./pure.ts";

export { cameraCategory_pure };

export const cameraCategory_relations = {};

export const cameraCategories = () =>
  coreApp.odm.newModel(
    "cameraCategory",
    cameraCategory_pure,
    cameraCategory_relations,
  );
