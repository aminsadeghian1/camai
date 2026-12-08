import { coreApp } from "../../mod.ts";
import { cameraSensorType_pure } from "./pure.ts";

export { cameraSensorType_pure };

export const cameraSensorType_relations = {};

export const cameraSensorTypes = () =>
  coreApp.odm.newModel(
    "cameraSensorType",
    cameraSensorType_pure,
    cameraSensorType_relations,
  );
