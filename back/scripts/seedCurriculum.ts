import { ObjectId } from "lesan";
import { createHash } from "node:crypto";

type AnyModel = {
  findOne: (args: Record<string, unknown>) => Promise<unknown>;
  insertOne: (args: Record<string, unknown>) => Promise<unknown>;
};

type Models = Record<string, AnyModel>;

const stableId = (name: string): ObjectId => {
  const digest = createHash("sha256").update(`camai-seed:${name}`).digest(
    "hex",
  );
  return new ObjectId(digest.slice(0, 24));
};

const ensure = async (
  model: AnyModel,
  name: string,
  doc: Record<string, unknown>,
  relations?: Record<string, unknown>,
): Promise<boolean> => {
  const _id = stableId(name);
  const existing = await model.findOne({
    filters: { _id },
    projection: { _id: 1 },
  });
  if (existing) return false;
  const now = new Date();
  await model.insertOne({
    doc: { _id, ...doc, createdAt: now, updatedAt: now },
    ...(relations ? { relations } : {}),
  });
  return true;
};

export type SeedSummary = {
  created: number;
  skipped: number;
};

const skills = [
  ["shutter-control", "Shutter Control"],
  ["aperture-control", "Aperture Control"],
  ["iso-control", "ISO Control"],
  ["depth-of-field", "Depth of Field"],
  ["focal-length", "Focal Length"],
  ["camera-distance", "Camera Distance"],
  ["exposure", "Exposure"],
  ["composition", "Composition"],
  ["lighting", "Lighting"],
  ["focus", "Focus"],
  ["creative-control", "Creative Control"],
] as const;

type LessonSeed = {
  key: string;
  title: string;
  objective: string;
  skill: string;
  lab?: string;
};

type ModuleSeed = { title: string; lessons: LessonSeed[] };

type CourseSeed = { title: string; modules: ModuleSeed[] };

const curriculum: CourseSeed[] = [
  {
    title: "Camera Fundamentals",
    modules: [
      {
        title: "How Cameras Work",
        lessons: [
          {
            key: "camera-anatomy",
            title: "Camera Anatomy",
            objective:
              "Identify the body, lens, sensor, shutter and viewfinder.",
            skill: "creative-control",
            lab: "freeExperiment",
          },
          {
            key: "focus",
            title: "Focus",
            objective:
              "Understand manual and autofocus and when each is reliable.",
            skill: "focus",
          },
        ],
      },
    ],
  },
  {
    title: "Exposure",
    modules: [
      {
        title: "Exposure Basics",
        lessons: [
          {
            key: "exposure",
            title: "What Exposure Means",
            objective:
              "Read a scene and decide whether it is bright, dark or balanced.",
            skill: "exposure",
          },
        ],
      },
      {
        title: "Shutter Speed",
        lessons: [
          {
            key: "shutter-speed",
            title: "Shutter Speed",
            objective:
              "Choose a shutter speed for sharpness or intentional motion.",
            skill: "shutter-control",
            lab: "shutter",
          },
        ],
      },
      {
        title: "Motion",
        lessons: [
          {
            key: "motion",
            title: "Motion",
            objective:
              "Predict how subject speed and shutter timing change an image.",
            skill: "shutter-control",
          },
        ],
      },
      {
        title: "Aperture",
        lessons: [
          {
            key: "aperture",
            title: "Aperture",
            objective: "Relate f-numbers to light and depth of field.",
            skill: "aperture-control",
            lab: "aperture",
          },
        ],
      },
      {
        title: "ISO",
        lessons: [
          {
            key: "iso",
            title: "ISO",
            objective: "Balance sensitivity and image noise in low light.",
            skill: "iso-control",
            lab: "iso",
          },
        ],
      },
      {
        title: "Exposure Triangle",
        lessons: [
          {
            key: "exposure-triangle",
            title: "The Exposure Triangle",
            objective:
              "Trade shutter, aperture and ISO against each other deliberately.",
            skill: "exposure",
            lab: "exposureTriangle",
          },
        ],
      },
    ],
  },
  {
    title: "Optics and Depth",
    modules: [
      {
        title: "Focal Length",
        lessons: [
          {
            key: "focal-length",
            title: "Focal Length",
            objective: "Predict field of view and framing from focal length.",
            skill: "focal-length",
            lab: "focalLength",
          },
        ],
      },
      {
        title: "Depth of Field",
        lessons: [
          {
            key: "depth-of-field",
            title: "Depth of Field",
            objective:
              "Control what is sharp using aperture, focal length and distance.",
            skill: "depth-of-field",
            lab: "depthOfField",
          },
        ],
      },
      {
        title: "Camera Distance",
        lessons: [
          {
            key: "camera-distance",
            title: "Camera Distance",
            objective: "Separate perspective change from zoom change.",
            skill: "camera-distance",
            lab: "cameraDistance",
          },
        ],
      },
    ],
  },
  {
    title: "Composition and Light",
    modules: [
      {
        title: "Composition",
        lessons: [
          {
            key: "composition",
            title: "Composition",
            objective: "Build a frame with a clear subject and visual balance.",
            skill: "composition",
          },
        ],
      },
      {
        title: "Light",
        lessons: [
          {
            key: "light",
            title: "Light",
            objective: "Read direction, quality and contrast before shooting.",
            skill: "lighting",
          },
        ],
      },
      {
        title: "Color",
        lessons: [
          {
            key: "color",
            title: "Color",
            objective: "Use color relationships to strengthen a photograph.",
            skill: "composition",
          },
        ],
      },
    ],
  },
  {
    title: "Genres and Practice",
    modules: [
      {
        title: "Portrait",
        lessons: [
          {
            key: "portrait",
            title: "Portrait",
            objective: "Choose lens, distance and light for a portrait.",
            skill: "lighting",
          },
        ],
      },
      {
        title: "Product",
        lessons: [
          {
            key: "product",
            title: "Product",
            objective: "Control shape, texture and background for a product.",
            skill: "lighting",
          },
        ],
      },
      {
        title: "Street",
        lessons: [
          {
            key: "street",
            title: "Street",
            objective:
              "Anticipate moments and expose quickly in changing light.",
            skill: "composition",
          },
        ],
      },
      {
        title: "Landscape",
        lessons: [
          {
            key: "landscape",
            title: "Landscape",
            objective: "Maximize sharpness and depth across a wide scene.",
            skill: "depth-of-field",
          },
        ],
      },
      {
        title: "Low Light",
        lessons: [
          {
            key: "low-light",
            title: "Low Light",
            objective: "Balance noise, motion and focus when light is scarce.",
            skill: "iso-control",
          },
        ],
      },
      {
        title: "Creative Control",
        lessons: [
          {
            key: "creative-control",
            title: "Creative Control",
            objective:
              "Break the rules intentionally with a clear visual reason.",
            skill: "creative-control",
          },
        ],
      },
    ],
  },
];

type LabSeed = {
  type: string;
  title: string;
  instructions: string;
  target: Record<string, number>;
  passScore: number;
};

const labs: LabSeed[] = [
  {
    type: "shutter",
    title: "Shutter Speed Lab",
    instructions: "Freeze a moving subject without losing exposure.",
    target: { shutterSeconds: 1 / 250 },
    passScore: 85,
  },
  {
    type: "aperture",
    title: "Aperture Lab",
    instructions: "Deepen depth of field without blowing the exposure.",
    target: { aperture: 8 },
    passScore: 85,
  },
  {
    type: "iso",
    title: "ISO Lab",
    instructions: "Recover a low-light frame with the lowest acceptable noise.",
    target: { iso: 800 },
    passScore: 85,
  },
  {
    type: "depthOfField",
    title: "Depth of Field Lab",
    instructions: "Keep the subject sharp while softening the background.",
    target: {
      aperture: 4,
      focalLength: 85,
      focusDistance: 2,
      cameraDistance: 2,
    },
    passScore: 75,
  },
  {
    type: "focalLength",
    title: "Focal Length Lab",
    instructions: "Tighten the frame without moving the camera.",
    target: { focalLength: 85 },
    passScore: 85,
  },
  {
    type: "cameraDistance",
    title: "Camera Distance Lab",
    instructions:
      "Fill the frame by moving closer and observe perspective change.",
    target: { cameraDistance: 1.5 },
    passScore: 85,
  },
  {
    type: "exposureTriangle",
    title: "Exposure Triangle Lab",
    instructions: "Match the target exposure using all three controls.",
    target: { aperture: 5.6, shutterSeconds: 1 / 125, iso: 400 },
    passScore: 75,
  },
  {
    type: "freeExperiment",
    title: "Free Experiment Lab",
    instructions: "Explore every control and observe how the image responds.",
    target: { aperture: 4 },
    passScore: 70,
  },
];

const cameraModel = {
  sensorWidth: 36,
  sensorHeight: 24,
  cropFactor: 1,
  focalLengthMin: 14,
  focalLengthMax: 200,
  apertureMin: 1.4,
  apertureMax: 22,
  isoMin: 100,
  isoMax: 25600,
  shutterMin: 1 / 8000,
  shutterMax: 30,
};

const rangesFor = (type: string): Record<string, unknown> => {
  if (type === "shutter") return { shutterSeconds: { min: 1 / 4000, max: 30 } };
  if (type === "aperture") return { aperture: { min: 1.4, max: 22 } };
  if (type === "iso") return { iso: { min: 100, max: 25600 } };
  if (type === "focalLength") return { focalLength: { min: 14, max: 200 } };
  if (type === "cameraDistance") {
    return { cameraDistance: { min: 0.5, max: 10 } };
  }
  if (type === "depthOfField") {
    return {
      aperture: { min: 1.4, max: 22 },
      focalLength: { min: 14, max: 200 },
      focusDistance: { min: 0.5, max: 10 },
      cameraDistance: { min: 0.5, max: 10 },
    };
  }
  return {
    aperture: { min: 1.4, max: 22 },
    shutterSeconds: { min: 1 / 4000, max: 30 },
    iso: { min: 100, max: 25600 },
  };
};

const lessonBlocks = (lesson: LessonSeed) => [
  {
    id: "explanation",
    type: "explanation",
    title: lesson.title,
    body:
      `${lesson.objective} Work through the example, then try the lab where one is attached.`,
  },
  {
    id: "example",
    type: "example",
    title: "Field example",
    body:
      `A practical scene that demonstrates ${lesson.title.toLowerCase()} in everyday photography.`,
  },
  {
    id: "prediction",
    type: "prediction",
    title: "Predict",
    data: {
      prompt: `What changes when you adjust ${lesson.title.toLowerCase()}?`,
    },
  },
  { id: "reflection", type: "reflection", title: "Reflect" },
];

export const seedCurriculum = async (
  models: Models,
): Promise<SeedSummary> => {
  let created = 0;
  let skipped = 0;
  const track = (result: boolean) => {
    if (result) created++;
    else skipped++;
  };

  for (const [key, title] of skills) {
    track(
      await ensure(models.skill, `skill:${key}`, {
        key,
        title,
        version: 1,
      }),
    );
  }

  const achievements = [
    [
      "first-lesson",
      "First Lesson",
      "Complete your first lesson.",
      "lessonCount",
      1,
    ],
    ["ten-labs", "Ten Labs", "Complete ten Photo Labs.", "labCount", 10],
    [
      "first-challenge",
      "First Challenge",
      "Complete a lab challenge.",
      "challengeCount",
      1,
    ],
    [
      "five-practices",
      "Five Practices",
      "Submit five practice assignments.",
      "practiceCount",
      5,
    ],
    [
      "three-skills-mastered",
      "Three Skills Mastered",
      "Master three skills.",
      "skillMastered",
      3,
    ],
  ] as const;

  for (const [key, title, description, type, threshold] of achievements) {
    track(
      await ensure(models.achievement, `achievement:${key}`, {
        key,
        title,
        description,
        definition: { type, threshold },
      }),
    );
  }

  const publishedAt = new Date();
  const contentMeta = { version: 1, status: "Published", publishedAt };

  const pathKey = "photography-foundations";
  track(
    await ensure(models.learningPath, `path:${pathKey}`, {
      key: pathKey,
      title: "Photography Foundations",
      description: "From camera basics to confident creative control.",
      ...contentMeta,
    }),
  );
  const pathId = stableId(`path:${pathKey}`);

  let courseOrder = 0;
  for (const course of curriculum) {
    const courseName = `${pathKey}/${course.title}`;
    courseOrder++;
    track(
      await ensure(
        models.course,
        `course:${courseName}`,
        { title: course.title, order: courseOrder, ...contentMeta },
        { path: { _ids: pathId } },
      ),
    );
    const courseId = stableId(`course:${courseName}`);

    let moduleOrder = 0;
    for (const module of course.modules) {
      const moduleName = `${courseName}/${module.title}`;
      moduleOrder++;
      track(
        await ensure(
          models.module,
          `module:${moduleName}`,
          { title: module.title, order: moduleOrder, ...contentMeta },
          { course: { _ids: courseId } },
        ),
      );
      const moduleId = stableId(`module:${moduleName}`);

      let lessonOrder = 0;
      for (const lesson of module.lessons) {
        const lessonName = `${moduleName}/${lesson.key}`;
        lessonOrder++;
        const skillId = stableId(`skill:${lesson.skill}`);
        track(
          await ensure(
            models.lesson,
            `lesson:${lessonName}`,
            {
              key: lesson.key,
              title: lesson.title,
              objective: lesson.objective,
              order: lessonOrder,
              estimatedMinutes: 12,
              blocks: lessonBlocks(lesson),
              ...contentMeta,
            },
            {
              module: { _ids: moduleId },
              prerequisiteSkills: { _ids: [skillId] },
            },
          ),
        );
        const lessonId = stableId(`lesson:${lessonName}`);

        if (!lesson.lab) continue;
        const labSeed = labs.find((item) => item.type === lesson.lab);
        if (!labSeed) continue;

        const sceneName = `labScene:${labSeed.type}`;
        track(
          await ensure(models.labScene, sceneName, {
            title: `${labSeed.title} Scene`,
            description: "Canonical full-frame studio scene.",
            cameraModel,
            ...contentMeta,
          }),
        );
        const sceneId = stableId(sceneName);

        const labName = `lab:${labSeed.type}`;
        track(
          await ensure(
            models.lab,
            labName,
            {
              labType: labSeed.type,
              title: labSeed.title,
              instructions: labSeed.instructions,
              configuration: {
                canonicalControls: labs.find((item) =>
                  item.type === labSeed.type
                )
                  ?.target,
                ranges: rangesFor(labSeed.type),
                target: labSeed.target,
              },
              ...contentMeta,
            },
            {
              lesson: { _ids: lessonId },
              scene: { _ids: sceneId },
            },
          ),
        );
        const labId = stableId(labName);

        const challengeName = `labChallenge:${labSeed.type}`;
        track(
          await ensure(
            models.labChallenge,
            challengeName,
            {
              title: `${labSeed.title} Challenge`,
              description: labSeed.instructions,
              rules: {
                prompt: labSeed.instructions,
                target: labSeed.target,
                tolerance: 0.15,
                passScore: labSeed.passScore,
              },
              ...contentMeta,
            },
            { lab: { _ids: labId } },
          ),
        );
      }
    }
  }

  return { created, skipped };
};
