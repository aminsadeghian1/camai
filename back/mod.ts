import { lesan, MongoClient } from "lesan";
import {
  achievements,
  aiReviews,
  analyticsEvents,
  auditLogs,
  cameraAccessories,
  cameraCategories,
  cameraControls,
  cameraDocumentation,
  cameraFirmware,
  cameraGuides,
  cameraLensMounts,
  cameraManufacturers,
  cameraMenuItems,
  cameraModels,
  cameraSensorTypes,
  cameraSpecifications,
  cameraVariants,
  courses,
  createIndexes,
  files,
  jobs,
  labAttempts,
  labChallenges,
  labEvents,
  labResults,
  labs,
  labScenes,
  learningPaths,
  lessonProgresses,
  lessons,
  modules,
  notes,
  notifications,
  practiceAssignments,
  practiceSubmissions,
  recommendations,
  reviewAssignments,
  sessions,
  skillProgresses,
  skills,
  userAchievements,
  users,
} from "@model";
import { functionsSetup } from "./src/mod.ts";
import { startJobWorker } from "./jobs/worker.ts";
import { startSchedules } from "./jobs/schedules.ts";
import { startMediaServer } from "./http/mediaServer.ts";
import {
  appEnv,
  corsOrigins as readCorsOrigins,
  integerEnv,
  validateEnvironment,
} from "./utils/env.ts";

validateEnvironment();

const MONGO_URI = Deno.env.get("MONGO_URI") || "mongodb://127.0.0.1:27017/";
const MONGO_DB = Deno.env.get("MONGO_DB") || "camai";
const APP_PORT = integerEnv("APP_PORT", 1405, { min: 1, max: 65535 });
const HEALTH_PORT = integerEnv("HEALTH_PORT", 1407, { min: 1, max: 65535 });
const ENV = appEnv();

export const coreApp = lesan();
const client = await new MongoClient(MONGO_URI).connect();
export const db = client.db(MONGO_DB);
coreApp.odm.setDb(db);

export const user = users();
export const file = files();
export const session = sessions();
export const skill = skills();
export const achievement = achievements();
export const learningPath = learningPaths();
export const course = courses();
export const module = modules();
export const lesson = lessons();
export const labScene = labScenes();
export const lab = labs();
export const labChallenge = labChallenges();
export const lessonProgress = lessonProgresses();
export const labAttempt = labAttempts();
export const labEvent = labEvents();
export const labResult = labResults();
export const practiceAssignment = practiceAssignments();
export const practiceSubmission = practiceSubmissions();
export const reviewAssignment = reviewAssignments();
export const note = notes();
export const aiReview = aiReviews();
export const job = jobs();
export const skillProgress = skillProgresses();
export const recommendation = recommendations();
export const userAchievement = userAchievements();
export const analyticsEvent = analyticsEvents();
export const auditLog = auditLogs();
export const notification = notifications();
export const cameraManufacturer = cameraManufacturers();
export const cameraCategory = cameraCategories();
export const cameraSensorType = cameraSensorTypes();
export const cameraLensMount = cameraLensMounts();
export const cameraModel = cameraModels();
export const cameraVariant = cameraVariants();
export const cameraSpecification = cameraSpecifications();
export const cameraControl = cameraControls();
export const cameraMenuItem = cameraMenuItems();
export const cameraGuide = cameraGuides();
export const cameraAccessory = cameraAccessories();
export const cameraFirmwareModel = cameraFirmware();
export const cameraDocumentationModel = cameraDocumentation();

export const { setAct, setService, getAtcsWithServices } = coreApp.acts;

export const { selectStruct, getSchemas } = coreApp.schemas;

functionsSetup();

await createIndexes();

if (Deno.args.includes("--seed")) {
  const { seedCurriculum } = await import("./scripts/seedCurriculum.ts");
  const models = {
    skill,
    achievement,
    learningPath,
    course,
    module,
    lesson,
    labScene,
    lab,
    labChallenge,
  } as unknown as Parameters<typeof seedCurriculum>[0];
  const summary = await seedCurriculum(models);
  console.log(
    `[seed] curriculum ready: created=${summary.created} skipped=${summary.skipped}`,
  );
  const { seedCameraKnowledge } = await import(
    "./scripts/seedCameraKnowledge.ts"
  );
  const cameraSummary = await seedCameraKnowledge(
    {
      cameraManufacturer,
      cameraCategory,
      cameraSensorType,
      cameraLensMount,
      cameraModel,
      cameraVariant,
      cameraSpecification,
      cameraControl,
      cameraMenuItem,
      cameraGuide,
      cameraAccessory,
      cameraFirmware: cameraFirmwareModel,
      cameraDocumentation: cameraDocumentationModel,
    } as unknown as Parameters<typeof seedCameraKnowledge>[0],
  );
  console.log(
    `[seed] camera knowledge ready: created=${cameraSummary.created} skipped=${cameraSummary.skipped}`,
  );
  await client.close();
  Deno.exit(0);
}

startJobWorker();
startSchedules();

if ((Deno.env.get("STORAGE_DRIVER") || "local").toLowerCase() === "local") {
  startMediaServer();
}

const startedAt = Date.now();
const readiness = async (): Promise<boolean> => {
  const timeout = new Promise<boolean>((resolve) =>
    setTimeout(() => resolve(false), 2000)
  );
  const ping = db.command({ ping: 1 }).then(() => true).catch(() => false);
  return await Promise.race([ping, timeout]);
};

const healthServer = Deno.serve(
  {
    port: HEALTH_PORT,
    hostname: Deno.env.get("HEALTH_HOST") || "0.0.0.0",
    onListen: () =>
      console.log(
        `❤️ Health server listening on http://localhost:${HEALTH_PORT}`,
      ),
  },
  async (request) => {
    const url = new URL(request.url);

    if (request.method !== "GET") {
      return new Response("Method Not Allowed", { status: 405 });
    }

    if (url.pathname === "/healthz") {
      return Response.json({
        status: "ok",
        uptimeSeconds: Math.round((Date.now() - startedAt) / 1000),
        env: ENV,
      });
    }

    if (url.pathname === "/readyz") {
      const ready = await readiness();
      return Response.json(
        { status: ready ? "ready" : "unavailable" },
        { status: ready ? 200 : 503 },
      );
    }

    return new Response("Not Found", { status: 404 });
  },
);

let shuttingDown = false;
const shutdown = (signal: string) => {
  if (shuttingDown) return;
  shuttingDown = true;
  console.log(`[shutdown] received ${signal}; closing servers.`);
  void healthServer.shutdown().catch(() => undefined);
  void client.close().catch(() => undefined);
  setTimeout(() => Deno.exit(0), 2500);
};

for (const signal of ["SIGINT", "SIGTERM"] as const) {
  try {
    Deno.addSignalListener(signal, () => shutdown(signal));
  } catch {
    // Signal listeners are unavailable on some platforms.
  }
}

const corsOrigins = readCorsOrigins();

await coreApp.runServer({
  port: APP_PORT,
  typeGeneration: true,
  playground: ENV === "development",
  cors: corsOrigins,
});
