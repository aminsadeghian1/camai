import { ObjectId } from "lesan";
import { createHash } from "node:crypto";
import type { CameraSeedDocument } from "../models/camera/seedValidation.ts";
import { validateCameraSeedDocuments } from "../models/camera/seedValidation.ts";

type AnyModel = {
  findOne: (args: Record<string, unknown>) => Promise<unknown>;
  insertOne: (args: Record<string, unknown>) => Promise<unknown>;
};

type Models = Record<string, AnyModel>;

export type CameraSeedSummary = { created: number; skipped: number };

const stableId = (name: string): ObjectId => {
  const digest = createHash("sha256").update(`camai-camera:${name}`).digest(
    "hex",
  );
  return new ObjectId(digest.slice(0, 24));
};

const ensure = async (
  models: Models,
  schema: string,
  name: string,
  doc: Record<string, unknown>,
  relations?: Record<string, unknown>,
): Promise<boolean> => {
  const model = models[schema];
  const _id = stableId(`${schema}:${name}`);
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

const verifiedAt = "2026-12-08";
const content = { version: 1, status: "Published", publishedAt: new Date() };

const provenance = (
  sourceUrl: string,
  sourceType = "officialManufacturer",
  sourceTitle?: string,
) => ({
  sourceUrl,
  sourceType,
  sourceTitle,
  verificationStatus: "verified",
  lastVerifiedAt: verifiedAt,
});

const manufacturers = [
  {
    key: "canon",
    nameEn: "Canon",
    nameFa: "کانن",
    country: "Japan",
    website: "https://www.canon.com/",
    sourceUrl: "https://www.canon.com/",
  },
  {
    key: "sony",
    nameEn: "Sony",
    nameFa: "سونی",
    country: "Japan",
    website: "https://www.sony.com/",
    sourceUrl: "https://www.sony.com/",
  },
  {
    key: "nikon",
    nameEn: "Nikon",
    nameFa: "نیکون",
    country: "Japan",
    website: "https://www.nikon.com/",
    sourceUrl: "https://www.nikon.com/",
  },
  {
    key: "fujifilm",
    nameEn: "Fujifilm",
    nameFa: "فوجی‌فیلم",
    country: "Japan",
    website: "https://www.fujifilm.com/",
    sourceUrl: "https://www.fujifilm.com/",
  },
];

const categories = [
  {
    key: "mirrorless",
    nameEn: "Mirrorless",
    nameFa: "بدون آینه",
    sourceUrl: "https://www.canon.com/",
  },
  {
    key: "dslr",
    nameEn: "DSLR",
    nameFa: "دوربین تک‌لنزی بازتابی",
    sourceUrl: "https://www.canon.com/",
  },
  {
    key: "compact",
    nameEn: "Compact",
    nameFa: "کامپکت",
    sourceUrl: "https://www.sony.com/",
  },
];

const sensorTypes = [
  {
    key: "full-frame",
    nameEn: "Full frame",
    nameFa: "فول‌فریم",
    sensorWidthMm: 36,
    sensorHeightMm: 24,
    cropFactor: 1,
    sourceUrl: "https://www.sony.com/",
  },
  {
    key: "aps-c",
    nameEn: "APS-C",
    nameFa: "ای‌پی‌اس-سی",
    sensorWidthMm: 23.5,
    sensorHeightMm: 15.6,
    cropFactor: 1.5,
    sourceUrl: "https://www.fujifilm.com/",
  },
];

const lensMounts = [
  {
    key: "canon-rf",
    nameEn: "Canon RF",
    nameFa: "کنون RF",
    flangeDistanceMm: 20,
    sourceUrl: "https://www.canon.com/",
  },
  {
    key: "sony-e",
    nameEn: "Sony E",
    nameFa: "سونی E",
    flangeDistanceMm: 18,
    sourceUrl: "https://www.sony.com/",
  },
  {
    key: "nikon-z",
    nameEn: "Nikon Z",
    nameFa: "نیکون Z",
    flangeDistanceMm: 16,
    sourceUrl: "https://www.nikon.com/",
  },
  {
    key: "fujifilm-x",
    nameEn: "Fujifilm X",
    nameFa: "فوجی‌فیلم X",
    flangeDistanceMm: 17.7,
    sourceUrl: "https://www.fujifilm.com/",
  },
];

type SpecSeed = {
  key: string;
  specType: string;
  labelEn: string;
  labelFa?: string;
  valueText: string;
  valueNumber?: number;
  unit?: string;
};

type ModelSeed = {
  key: string;
  nameEn: string;
  nameFa: string;
  manufacturer: string;
  category: string;
  sensorType: string;
  lensMount: string;
  modelCode?: string;
  releaseYear: number;
  sourceUrl: string;
  sourceTitle: string;
  descriptionEn: string;
  descriptionFa?: string;
  specs: SpecSeed[];
  controls?: Array<{
    key: string;
    labelEn: string;
    labelFa?: string;
    controlType: string;
    locationEn: string;
    functionEn: string;
    customizable?: boolean;
  }>;
  menuItems?: Array<{
    key: string;
    path: string[];
    labelEn: string;
    settingType: string;
    options?: string[];
    defaultValue?: string;
  }>;
  guides?: Array<{
    key: string;
    kind: string;
    titleEn: string;
    bodyEn: string;
    steps?: string[];
  }>;
  documentation?: Array<{
    key: string;
    titleEn: string;
    documentType: string;
    language: string;
    url: string;
  }>;
  accessories?: Array<{
    key: string;
    accessoryType: string;
    nameEn: string;
    nameFa?: string;
    focalLengthMin?: number;
    focalLengthMax?: number;
    apertureMin?: number;
    apertureMax?: number;
  }>;
};

const cameraModels: ModelSeed[] = [
  {
    key: "canon-eos-r5",
    nameEn: "Canon EOS R5",
    nameFa: "کنون EOS R5",
    manufacturer: "canon",
    category: "mirrorless",
    sensorType: "full-frame",
    lensMount: "canon-rf",
    modelCode: "EOS R5",
    releaseYear: 2020,
    sourceUrl: "https://www.usa.canon.com/shop/p/eos-r5",
    sourceTitle: "Canon EOS R5 product specifications",
    descriptionEn:
      "Full-frame mirrorless camera with 45 megapixels, in-body stabilization and 8K video.",
    descriptionFa:
      "دوربین بدون آینه فول‌فریم با ۴۵ مگاپیکسل، لرزش‌گیر داخلی و ویدیوی ۸K.",
    specs: [
      {
        key: "sensor-resolution",
        specType: "resolution",
        labelEn: "Effective sensor resolution",
        labelFa: "رزولوشن مؤثر سنسور",
        valueText: "45 MP",
        valueNumber: 45,
        unit: "MP",
      },
      {
        key: "iso-range",
        specType: "iso",
        labelEn: "Native ISO range",
        labelFa: "محدوده ISO بومی",
        valueText: "100-51200",
      },
      {
        key: "video-max",
        specType: "video",
        labelEn: "Maximum video resolution",
        labelFa: "حداکثر رزولوشن ویدیو",
        valueText: "8K 30p",
      },
      {
        key: "continuous-drive",
        specType: "shutter",
        labelEn: "Maximum continuous shooting",
        labelFa: "حداکثر عکاسی پیوسته",
        valueText: "20 fps (electronic), 12 fps (mechanical)",
      },
      {
        key: "stabilization",
        specType: "sensor",
        labelEn: "In-body image stabilization",
        labelFa: "لرزش‌گیر تصویر داخلی",
        valueText: "Yes, up to 8 stops",
      },
      {
        key: "mount",
        specType: "lensMount",
        labelEn: "Lens mount",
        labelFa: "اتصال لنز",
        valueText: "Canon RF",
      },
    ],
    controls: [
      {
        key: "shutter-button",
        labelEn: "Shutter button",
        labelFa: "دکمه شاتر",
        controlType: "button",
        locationEn: "Top right grip",
        functionEn: "Half-press focuses; full-press releases the shutter.",
      },
      {
        key: "main-dial",
        labelEn: "Main dial",
        controlType: "dial",
        locationEn: "Top right",
        functionEn:
          "Changes shutter speed, aperture or menu values depending on mode.",
      },
      {
        key: "af-on",
        labelEn: "AF-ON button",
        labelFa: "دکمه AF-ON",
        controlType: "button",
        locationEn: "Rear right",
        functionEn: "Starts autofocus independently of the shutter button.",
        customizable: true,
      },
    ],
    menuItems: [
      {
        key: "af-operation",
        path: ["AF", "AF operation"],
        labelEn: "AF operation",
        settingType: "select",
        options: ["One Shot", "Servo AF"],
        defaultValue: "One Shot",
      },
      {
        key: "drive-mode",
        path: ["Shooting", "Drive mode"],
        labelEn: "Drive mode",
        settingType: "select",
        options: ["Single", "High speed continuous", "Low speed continuous"],
      },
    ],
    guides: [
      {
        key: "back-button-focus",
        kind: "tutorial",
        titleEn: "Set up back-button focus",
        bodyEn:
          "Move autofocus off the shutter button so focus stays locked while you recompose.",
        steps: [
          "Open the Custom Functions menu.",
          "Disable AF start on the shutter button.",
          "Assign AF start to the AF-ON button.",
          "Choose Servo AF for moving subjects.",
        ],
      },
    ],
    documentation: [
      {
        key: "advanced-user-guide",
        titleEn: "EOS R5 Advanced User Guide",
        documentType: "userManual",
        language: "en",
        url: "https://cam.start.canon/en/C003/",
      },
    ],
    accessories: [
      {
        key: "rf-24-105-f4",
        accessoryType: "lens",
        nameEn: "Canon RF 24-105mm F4 L IS USM",
        nameFa: "لنز کنون RF 24-105mm F4 L IS USM",
        focalLengthMin: 24,
        focalLengthMax: 105,
        apertureMin: 4,
        apertureMax: 22,
      },
    ],
  },
  {
    key: "sony-a7-iv",
    nameEn: "Sony Alpha 7 IV",
    nameFa: "سونی آلفا ۷ IV",
    manufacturer: "sony",
    category: "mirrorless",
    sensorType: "full-frame",
    lensMount: "sony-e",
    modelCode: "ILCE-7M4",
    releaseYear: 2021,
    sourceUrl:
      "https://electronics.sony.com/imaging/interchangeable-lens-cameras/full-frame/p/ilce7m4-b",
    sourceTitle: "Sony Alpha 7 IV specifications",
    descriptionEn:
      "Full-frame hybrid mirrorless camera with a 33 megapixel sensor and 4K 60p video.",
    descriptionFa:
      "دوربین بدون آینه هیبریدی فول‌فریم با سنسور ۳۳ مگاپیکسلی و ویدیوی 4K 60p.",
    specs: [
      {
        key: "sensor-resolution",
        specType: "resolution",
        labelEn: "Effective sensor resolution",
        labelFa: "رزولوشن مؤثر سنسور",
        valueText: "33 MP",
        valueNumber: 33,
        unit: "MP",
      },
      {
        key: "iso-range",
        specType: "iso",
        labelEn: "Native ISO range",
        labelFa: "محدوده ISO بومی",
        valueText: "100-51200",
      },
      {
        key: "video-max",
        specType: "video",
        labelEn: "Maximum video resolution",
        labelFa: "حداکثر رزولوشن ویدیو",
        valueText: "4K 60p",
      },
      {
        key: "continuous-drive",
        specType: "shutter",
        labelEn: "Maximum continuous shooting",
        labelFa: "حداکثر عکاسی پیوسته",
        valueText: "10 fps",
      },
      {
        key: "stabilization",
        specType: "sensor",
        labelEn: "In-body image stabilization",
        labelFa: "لرزش‌گیر تصویر داخلی",
        valueText: "Yes, up to 5.5 stops",
      },
      {
        key: "mount",
        specType: "lensMount",
        labelEn: "Lens mount",
        labelFa: "اتصال لنز",
        valueText: "Sony E",
      },
    ],
    controls: [
      {
        key: "mode-dial",
        labelEn: "Mode dial",
        controlType: "dial",
        locationEn: "Top right",
        functionEn: "Selects the exposure mode.",
      },
      {
        key: "rear-dial",
        labelEn: "Rear dial",
        controlType: "dial",
        locationEn: "Rear right",
        functionEn: "Adjusts exposure parameters in the selected mode.",
      },
    ],
    documentation: [
      {
        key: "help-guide",
        titleEn: "Alpha 7 IV Help Guide",
        documentType: "userManual",
        language: "en",
        url: "https://helpguide.sony.net/ilc/2110/v1/en/index.html",
      },
    ],
    accessories: [
      {
        key: "fe-24-70-f28",
        accessoryType: "lens",
        nameEn: "Sony FE 24-70mm F2.8 GM II",
        nameFa: "لنز سونی FE 24-70mm F2.8 GM II",
        focalLengthMin: 24,
        focalLengthMax: 70,
        apertureMin: 2.8,
        apertureMax: 22,
      },
    ],
  },
  {
    key: "nikon-z6-ii",
    nameEn: "Nikon Z 6II",
    nameFa: "نیکون Z 6II",
    manufacturer: "nikon",
    category: "mirrorless",
    sensorType: "full-frame",
    lensMount: "nikon-z",
    modelCode: "Z 6II",
    releaseYear: 2020,
    sourceUrl: "https://www.nikonusa.com/p/z-6ii/1659",
    sourceTitle: "Nikon Z 6II specifications",
    descriptionEn:
      "Full-frame mirrorless camera with a 24.5 megapixel sensor and dual card slots.",
    descriptionFa:
      "دوربین بدون آینه فول‌فریم با سنسور ۲۴.۵ مگاپیکسلی و دو اسلات کارت.",
    specs: [
      {
        key: "sensor-resolution",
        specType: "resolution",
        labelEn: "Effective sensor resolution",
        labelFa: "رزولوشن مؤثر سنسور",
        valueText: "24.5 MP",
        valueNumber: 24.5,
        unit: "MP",
      },
      {
        key: "iso-range",
        specType: "iso",
        labelEn: "Native ISO range",
        labelFa: "محدوده ISO بومی",
        valueText: "100-51200",
      },
      {
        key: "video-max",
        specType: "video",
        labelEn: "Maximum video resolution",
        labelFa: "حداکثر رزولوشن ویدیو",
        valueText: "4K 60p",
      },
      {
        key: "continuous-drive",
        specType: "shutter",
        labelEn: "Maximum continuous shooting",
        labelFa: "حداکثر عکاسی پیوسته",
        valueText: "14 fps",
      },
      {
        key: "stabilization",
        specType: "sensor",
        labelEn: "In-body image stabilization",
        labelFa: "لرزش‌گیر تصویر داخلی",
        valueText: "Yes",
      },
      {
        key: "mount",
        specType: "lensMount",
        labelEn: "Lens mount",
        labelFa: "اتصال لنز",
        valueText: "Nikon Z",
      },
    ],
    documentation: [
      {
        key: "reference-manual",
        titleEn: "Nikon Z 6II Reference Manual",
        documentType: "userManual",
        language: "en",
        url:
          "https://downloadcenter.nikonimglib.com/en/products/543/Z_6II.html",
      },
    ],
  },
  {
    key: "fujifilm-x-t5",
    nameEn: "Fujifilm X-T5",
    nameFa: "فوجی‌فیلم X-T5",
    manufacturer: "fujifilm",
    category: "mirrorless",
    sensorType: "aps-c",
    lensMount: "fujifilm-x",
    modelCode: "X-T5",
    releaseYear: 2022,
    sourceUrl: "https://www.fujifilm-x.com/en-us/products/cameras/x-t5/",
    sourceTitle: "Fujifilm X-T5 specifications",
    descriptionEn:
      "APS-C mirrorless camera with a 40 megapixel sensor, dial-based controls and 6.2K video.",
    descriptionFa:
      "دوربین بدون آینه APS-C با سنسور ۴۰ مگاپیکسلی، کنترل‌های دیالی و ویدیوی 6.2K.",
    specs: [
      {
        key: "sensor-resolution",
        specType: "resolution",
        labelEn: "Effective sensor resolution",
        labelFa: "رزولوشن مؤثر سنسور",
        valueText: "40.2 MP",
        valueNumber: 40.2,
        unit: "MP",
      },
      {
        key: "iso-range",
        specType: "iso",
        labelEn: "Native ISO range",
        labelFa: "محدوده ISO بومی",
        valueText: "125-12800",
      },
      {
        key: "video-max",
        specType: "video",
        labelEn: "Maximum video resolution",
        labelFa: "حداکثر رزولوشن ویدیو",
        valueText: "6.2K 30p",
      },
      {
        key: "continuous-drive",
        specType: "shutter",
        labelEn: "Maximum continuous shooting",
        labelFa: "حداکثر عکاسی پیوسته",
        valueText: "15 fps (mechanical)",
      },
      {
        key: "stabilization",
        specType: "sensor",
        labelEn: "In-body image stabilization",
        labelFa: "لرزش‌گیر تصویر داخلی",
        valueText: "Yes, up to 7 stops",
      },
      {
        key: "mount",
        specType: "lensMount",
        labelEn: "Lens mount",
        labelFa: "اتصال لنز",
        valueText: "Fujifilm X",
      },
    ],
    controls: [
      {
        key: "iso-dial",
        labelEn: "ISO dial",
        labelFa: "دایل ISO",
        controlType: "dial",
        locationEn: "Top left",
        functionEn: "Sets the ISO value directly.",
      },
      {
        key: "shutter-speed-dial",
        labelEn: "Shutter speed dial",
        labelFa: "دایل سرعت شاتر",
        controlType: "dial",
        locationEn: "Top right",
        functionEn: "Sets the shutter speed directly.",
      },
    ],
    documentation: [
      {
        key: "owner-manual",
        titleEn: "Fujifilm X-T5 Owner's Manual",
        documentType: "userManual",
        language: "en",
        url: "https://fujifilm-dsc.com/en/manual/x-t5/",
      },
    ],
  },
];

export const buildCameraSeedDocs = (): CameraSeedDocument[] => {
  const documents: CameraSeedDocument[] = [];
  const push = (
    schema: string,
    name: string,
    doc: Record<string, unknown>,
    relations?: Record<string, unknown>,
  ) => {
    documents.push({ schema, name, doc, relations });
  };

  for (const row of manufacturers) {
    push("cameraManufacturer", row.key, {
      key: row.key,
      nameEn: row.nameEn,
      nameFa: row.nameFa,
      country: row.country,
      website: row.website,
      ...provenance(row.sourceUrl),
      ...content,
    });
  }
  for (const row of categories) {
    push("cameraCategory", row.key, {
      key: row.key,
      nameEn: row.nameEn,
      nameFa: row.nameFa,
      ...provenance(row.sourceUrl),
      ...content,
    });
  }
  for (const row of sensorTypes) {
    push("cameraSensorType", row.key, {
      key: row.key,
      nameEn: row.nameEn,
      nameFa: row.nameFa,
      sensorWidthMm: row.sensorWidthMm,
      sensorHeightMm: row.sensorHeightMm,
      cropFactor: row.cropFactor,
      ...provenance(row.sourceUrl),
      ...content,
    });
  }
  for (const row of lensMounts) {
    push("cameraLensMount", row.key, {
      key: row.key,
      nameEn: row.nameEn,
      nameFa: row.nameFa,
      flangeDistanceMm: row.flangeDistanceMm,
      ...provenance(row.sourceUrl),
      ...content,
    });
  }

  for (const camera of cameraModels) {
    push(
      "cameraModel",
      camera.key,
      {
        key: camera.key,
        nameEn: camera.nameEn,
        nameFa: camera.nameFa,
        modelCode: camera.modelCode,
        releaseYear: camera.releaseYear,
        descriptionEn: camera.descriptionEn,
        descriptionFa: camera.descriptionFa,
        ...provenance(
          camera.sourceUrl,
          "officialManufacturer",
          camera.sourceTitle,
        ),
        ...content,
      },
      {
        manufacturer: {
          _ids: stableId(`cameraManufacturer:${camera.manufacturer}`),
        },
        category: {
          _ids: stableId(`cameraCategory:${camera.category}`),
        },
        sensorType: {
          _ids: stableId(`cameraSensorType:${camera.sensorType}`),
        },
        lensMount: {
          _ids: stableId(`cameraLensMount:${camera.lensMount}`),
        },
      },
    );

    const modelId = stableId(`cameraModel:${camera.key}`);
    const modelRelation = { model: { _ids: modelId } };

    for (const spec of camera.specs) {
      push(
        "cameraSpecification",
        camera.key + ":" + spec.key,
        {
          key: spec.key,
          specType: spec.specType,
          labelEn: spec.labelEn,
          labelFa: spec.labelFa,
          valueType: spec.valueNumber === undefined ? "text" : "number",
          valueText: spec.valueText,
          valueNumber: spec.valueNumber,
          unit: spec.unit,
          ...provenance(
            camera.sourceUrl,
            "officialManufacturer",
            camera.sourceTitle,
          ),
          ...content,
        },
        modelRelation,
      );
    }
    for (const control of camera.controls ?? []) {
      push(
        "cameraControl",
        camera.key + ":" + control.key,
        {
          ...control,
          ...provenance(camera.sourceUrl, "officialManual"),
          ...content,
        },
        modelRelation,
      );
    }
    for (const item of camera.menuItems ?? []) {
      push(
        "cameraMenuItem",
        camera.key + ":" + item.key,
        {
          ...item,
          ...provenance(camera.sourceUrl, "officialManual"),
          ...content,
        },
        modelRelation,
      );
    }
    for (const guide of camera.guides ?? []) {
      push(
        "cameraGuide",
        camera.key + ":" + guide.key,
        {
          ...guide,
          ...provenance(camera.sourceUrl, "officialManual"),
          ...content,
        },
        modelRelation,
      );
    }
    for (const doc of camera.documentation ?? []) {
      push(
        "cameraDocumentation",
        camera.key + ":" + doc.key,
        {
          ...doc,
          ...provenance(doc.url, "officialManual", doc.titleEn),
          ...content,
        },
        modelRelation,
      );
    }
    for (const accessory of camera.accessories ?? []) {
      push(
        "cameraAccessory",
        camera.key + ":" + accessory.key,
        {
          ...accessory,
          ...provenance(
            camera.sourceUrl,
            "officialManufacturer",
            camera.sourceTitle,
          ),
          ...content,
        },
        {
          mount: {
            _ids: stableId(`cameraLensMount:${camera.lensMount}`),
          },
          compatibleModels: { _ids: [modelId] },
        },
      );
    }
  }

  return documents;
};

export const seedCameraKnowledge = async (
  models: Models,
): Promise<CameraSeedSummary> => {
  const documents = buildCameraSeedDocs();
  const errors = validateCameraSeedDocuments(documents);
  if (errors.length) {
    throw new Error(
      `Camera knowledge seed validation failed:\n${errors.join("\n")}`,
    );
  }

  let created = 0;
  let skipped = 0;
  for (const item of documents) {
    if (await ensure(models, item.schema, item.name, item.doc, item.relations)) {
      created++;
    } else {
      skipped++;
    }
  }

  return { created, skipped };
};
