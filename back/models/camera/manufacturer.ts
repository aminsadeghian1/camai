import { coreApp } from "../../mod.ts";
import { cameraManufacturer_pure } from "./pure.ts";

export { cameraManufacturer_pure };

export const cameraManufacturer_relations = {};

export const cameraManufacturers = () =>
  coreApp.odm.newModel(
    "cameraManufacturer",
    cameraManufacturer_pure,
    cameraManufacturer_relations,
  );
