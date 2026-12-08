import { assert, assertEquals } from "@std/assert";
import { buildCameraSeedDocs } from "../scripts/seedCameraKnowledge.ts";
import { validateCameraSeedDocuments } from "../models/camera/seedValidation.ts";

Deno.test("camera seed dataset satisfies camera knowledge schemas", () => {
  const documents = buildCameraSeedDocs();
  const errors = validateCameraSeedDocuments(documents);

  assertEquals(
    errors,
    [],
    `Camera seed dataset must satisfy the camera schemas:\n${errors.join("\n")}`,
  );

  const schemas = documents.map((item) => item.schema);
  const modelDocs = documents.filter((item) => item.schema === "cameraModel");
  const documentation = documents.filter(
    (item) => item.schema === "cameraDocumentation",
  );

  assert(modelDocs.length >= 4, "expected the seeded camera models");
  assert(documentation.length >= 4, "expected the seeded documentation rows");
  assert(
    schemas.includes("cameraSpecification"),
    "expected seeded specifications",
  );
});
