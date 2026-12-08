import { assert, assertEquals } from "@std/assert";
import { MongoClient } from "lesan";
import { cameraKnowledgeCollections } from "../../models/camera/collections.ts";

const BACK_DIR = new URL("../../", import.meta.url).pathname;
const MONGO_URI = Deno.env.get("TEST_MONGO_URI") ??
  Deno.env.get("MONGO_URI") ??
  "mongodb://127.0.0.1:27017/";

type Json = Record<string, unknown>;

const randomPort = () => 20000 + Math.floor(Math.random() * 20000);

const base64ToBytes = (value: string) => {
  const binary = atob(value);
  const bytes = new Uint8Array(binary.length);
  for (let index = 0; index < binary.length; index += 1) {
    bytes[index] = binary.charCodeAt(index);
  }
  return bytes;
};

const PNG_1X1 = base64ToBytes(
  "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mP8/x8AAwMCAO+/p9sAAAAASUVORK5CYII=",
);

const unique = () => crypto.randomUUID().slice(0, 8);

const waitFor = async (
  check: () => Promise<boolean>,
  timeoutMs = 30000,
) => {
  const started = Date.now();
  while (Date.now() - started < timeoutMs) {
    try {
      if (await check()) return;
    } catch {
      // Keep polling while the child server boots.
    }
    await new Promise((resolve) => setTimeout(resolve, 250));
  }
  throw new Error("Timed out waiting for the integration server");
};

const at = <T>(value: unknown, path: string): T => {
  let current: unknown = value;
  for (const part of path.split(".")) {
    current = (current as Json | undefined)?.[part];
  }
  return current as T;
};

Deno.test({
  name:
    "CAMAI backend integration: security, lifecycle, media, camera knowledge",
  sanitizeOps: false,
  sanitizeResources: false,
  async fn(t) {
    let mongo: MongoClient | undefined;
    try {
      mongo = await new MongoClient(MONGO_URI, {
        serverSelectionTimeoutMS: 2500,
      } as never).connect();
    } catch {
      console.warn(
        `[integration] MongoDB unavailable at ${MONGO_URI}; skipping.`,
      );
      return;
    }

    const dbName = `camai_it_${Date.now()}_${unique()}`;
    const appPort = randomPort();
    const healthPort = randomPort();
    const mediaPort = randomPort();
    const uploadDir = `/tmp/camai_it_${unique()}`;
    const suffix = unique();
    const base = `http://127.0.0.1:${appPort}`;
    const password = "StrongPass123!";

    const child = new Deno.Command(Deno.execPath(), {
      args: [
        "run",
        "--allow-net",
        "--allow-read",
        "--allow-env",
        "--allow-sys",
        "--allow-write=./uploads,./declarations,/tmp",
        "mod.ts",
      ],
      cwd: BACK_DIR,
      env: {
        ...Deno.env.toObject(),
        ENV: "development",
        MONGO_URI,
        MONGO_DB: dbName,
        APP_PORT: String(appPort),
        HEALTH_PORT: String(healthPort),
        MEDIA_PORT: String(mediaPort),
        MEDIA_PUBLIC_URL: `http://127.0.0.1:${mediaPort}`,
        STORAGE_DRIVER: "local",
        UPLOAD_DIR: uploadDir,
        TOKEN_KEY: "a".repeat(64),
        MEDIA_SECRET: "b".repeat(64),
        REQUIRE_EMAIL_VERIFICATION: "false",
        PASSWORD_RESET_EXPOSE_TOKEN: "true",
        EMAIL_VERIFICATION_EXPOSE_TOKEN: "true",
        CORS_ORIGINS: "http://localhost:3000",
      },
      stdout: "piped",
      stderr: "piped",
    }).spawn();

    let logs = "";
    const collect = async (stream: ReadableStream<Uint8Array>) => {
      for await (const chunk of stream) {
        logs += new TextDecoder().decode(chunk);
        if (logs.length > 40000) logs = logs.slice(-40000);
      }
    };
    void collect(child.stdout);
    void collect(child.stderr);

    const callRaw = async (
      model: string,
      act: string,
      set: Json,
      get: Json,
      token?: string,
    ) => {
      const response = await fetch(`${base}/lesan`, {
        method: "POST",
        headers: {
          "content-type": "application/json",
          ...(token ? { token } : {}),
        },
        body: JSON.stringify({
          service: "main",
          model,
          act,
          details: { set, get },
        }),
      });
      return await response.json() as {
        success?: boolean;
        body?: Json & { message?: string };
      };
    };

    const call = async (
      model: string,
      act: string,
      set: Json,
      get: Json,
      token?: string,
    ) => {
      const payload = await callRaw(model, act, set, get, token);
      if (payload.success !== true) {
        throw new Error(
          `[${model}.${act}] ${payload.body?.message ?? "request failed"}`,
        );
      }
      return payload.body as Json;
    };

    const expectFailure = async (
      fn: () => Promise<unknown>,
      fragment: string,
    ) => {
      try {
        await fn();
      } catch (error) {
        const message = error instanceof Error ? error.message : String(error);
        assert(
          message.includes(fragment),
          `Expected failure containing "${fragment}", got "${message}"`,
        );
        return;
      }
      throw new Error(`Expected failure containing "${fragment}"`);
    };

    const db = mongo.db(dbName);
    const roleId = crypto.randomUUID();

    const register = async (displayName: string, email: string) =>
      await call("user", "register", {
        displayName,
        email,
        password,
      }, { _id: 1, email: 1 });

    const promoteRole = async (
      email: string,
      roleIdValue: string,
      name: string,
    ) => {
      const result = await db.collection("user").updateOne(
        { email },
        {
          $set: {
            is_verified: true,
            roles: [{ roleId: roleIdValue, name }],
          },
        },
      );
      assertEquals(result.matchedCount, 1);
    };

    const promoteManager = async (email: string) =>
      await promoteRole(email, roleId, "Manager");

    const login = async (email: string) =>
      await call("user", "login", { email, password }, {
        token: 1,
        refreshToken: 1,
        user: { _id: 1, roles: 1 },
      });

    const managerEmail = `manager.${suffix}@example.com`;
    const learnerEmail = `learner.${suffix}@example.com`;

    try {
      await waitFor(async () => {
        const health = await fetch(`http://127.0.0.1:${healthPort}/healthz`);
        if (health.status !== 200) return false;
        const ready = await fetch(`http://127.0.0.1:${healthPort}/readyz`);
        if (ready.status !== 200) return false;
        const lesan = await fetch(`${base}/playground`);
        return lesan.ok;
      });

      await register("Integration Manager", managerEmail);
      await promoteManager(managerEmail);
      const managerLogin = await login(managerEmail);
      const managerToken = String(managerLogin.token);
      const managerRoleId = String(
        at<Array<{ roleId?: string }>>(managerLogin.user, "roles")[0]?.roleId,
      );
      assertEquals(managerRoleId, roleId);
      const asManager = (set: Json) => ({
        ...set,
        activeRoleId: managerRoleId,
      });

      await register("Integration Learner", learnerEmail);
      const learnerLogin = await login(learnerEmail);
      const learnerToken = String(learnerLogin.token);
      const learnerRoleId = String(
        at<Array<{ roleId?: string }>>(learnerLogin.user, "roles")[0]?.roleId,
      );
      const asLearner = (set: Json) => ({
        ...set,
        activeRoleId: learnerRoleId,
      });

      await t.step("authentication", async () => {
        const me = await call("user", "getMe", asLearner({}), {
          _id: 1,
          email: 1,
          displayName: 1,
        }, learnerToken);
        assertEquals(me.email, learnerEmail);
        await expectFailure(
          () => call("user", "getMe", asLearner({}), { _id: 1 }, "bad.token"),
          "UNAUTHORIZED",
        );
        await expectFailure(
          () => call("user", "getMe", asLearner({}), { _id: 1 }),
          "UNAUTHORIZED",
        );
      });

      await t.step("content creation lifecycle hardening", async () => {
        const editorEmail = `editor.${suffix}@example.com`;
        const editorRoleId = crypto.randomUUID();
        await register("Integration Editor", editorEmail);
        await promoteRole(editorEmail, editorRoleId, "ContentEditor");
        const editorLogin = await login(editorEmail);
        const editorToken = String(editorLogin.token);
        const asEditor = (set: Json) => ({
          ...set,
          activeRoleId: editorRoleId,
        });

        await expectFailure(
          () =>
            call("learningPath", "add", asEditor({
              key: `editor-published-${suffix}`,
              title: "Bypass attempt",
              status: "Published",
            }), { _id: 1, status: 1 }, editorToken),
          "status",
        );
        assertEquals(
          await db.collection("learningPath").countDocuments({
            key: `editor-published-${suffix}`,
          }),
          0,
        );

        const draft = await call("learningPath", "add", asEditor({
          key: `editor-draft-${suffix}`,
          title: "Editor draft path",
        }), { _id: 1, status: 1 }, editorToken);
        assertEquals(draft.status, "Draft");
        await expectFailure(
          () =>
            call("learningPath", "update", asEditor({
              _id: draft._id,
              status: "Published",
            }), { _id: 1 }, editorToken),
          "status",
        );
        await expectFailure(
          () =>
            call("learningPath", "update", asEditor({
              _id: draft._id,
              publishedAt: "2020-01-01T00:00:00.000Z",
            }), { _id: 1 }, editorToken),
          "publishedAt",
        );
        await expectFailure(
          () =>
            call("learningPath", "update", asEditor({
              _id: draft._id,
              version: 7,
            }), { _id: 1 }, editorToken),
          "version",
        );
        const published = await call("learningPath", "publish", asEditor({
          _id: draft._id,
        }), { _id: 1, status: 1 }, editorToken);
        assertEquals(published.status, "Published");
        await expectFailure(
          () =>
            call("learningPath", "update", asEditor({
              _id: draft._id,
              title: "Edited after publish",
            }), { _id: 1 }, editorToken),
          "PUBLISHED_IMMUTABLE",
        );

        const adminEmail = `admin.${suffix}@example.com`;
        const adminRoleId = crypto.randomUUID();
        await register("Integration Admin", adminEmail);
        await promoteRole(adminEmail, adminRoleId, "Admin");
        const adminLogin = await login(adminEmail);
        const adminToken = String(adminLogin.token);
        const asAdmin = (set: Json) => ({
          ...set,
          activeRoleId: adminRoleId,
        });
        await expectFailure(
          () =>
            call("learningPath", "add", asAdmin({
              key: `admin-published-${suffix}`,
              title: "Admin bypass",
              status: "Published",
            }), { _id: 1, status: 1 }, adminToken),
          "status",
        );
        await expectFailure(
          () =>
            call("learningPath", "add", asAdmin({
              key: `admin-published-at-${suffix}`,
              title: "Admin timestamp",
              publishedAt: "2020-01-01T00:00:00.000Z",
            }), { _id: 1 }, adminToken),
          "publishedAt",
        );
        await expectFailure(
          () =>
            call("learningPath", "add", asAdmin({
              key: `admin-version-${suffix}`,
              title: "Admin version",
              version: 99,
            }), { _id: 1 }, adminToken),
          "version",
        );

        await expectFailure(
          () =>
            call("cameraSensorType", "add", asManager({
              key: `sensor-published-${suffix}`,
              nameEn: "Bypass sensor",
              sourceUrl: "https://example.com/bypass",
              sourceType: "community",
              lastVerifiedAt: "2026-12-08",
              verificationStatus: "verified",
              status: "Published",
            }), { _id: 1, status: 1 }, managerToken),
          "status",
        );
        const sensorDraft = await call("cameraSensorType", "add", asManager({
          key: `sensor-draft-${suffix}`,
          nameEn: "Community sensor",
          sourceUrl: "https://example.com/community",
          sourceType: "community",
          lastVerifiedAt: "2026-12-08",
          verificationStatus: "verified",
        }), { _id: 1, status: 1 }, managerToken);
        assertEquals(sensorDraft.status, "Draft");
        await expectFailure(
          () =>
            call("cameraSensorType", "publish", asManager({
              _id: sensorDraft._id,
            }), { _id: 1 }, managerToken),
          "official manufacturer source",
        );
      });

      await t.step("refresh rotation", async () => {
        const email = `refresh.${suffix}@example.com`;
        await register("Refresh QA", email);
        const first = await login(email);
        const firstRefresh = String(first.refreshToken);
        const rotated = await call(
          "session",
          "refresh",
          {
            refreshToken: firstRefresh,
          },
          { token: 1, refreshToken: 1, user: { _id: 1 } },
          undefined,
        );
        assert(rotated.refreshToken, "expected a rotated refresh token");
        await expectFailure(
          () =>
            call("session", "refresh", {
              refreshToken: firstRefresh,
            }, { token: 1, refreshToken: 1, user: { _id: 1 } }),
          "UNAUTHORIZED",
        );
        await expectFailure(
          () =>
            call("session", "refresh", {
              refreshToken: String(rotated.refreshToken),
            }, { token: 1, refreshToken: 1, user: { _id: 1 } }),
          "UNAUTHORIZED",
        );
      });

      await t.step("password reset", async () => {
        const email = `reset.${suffix}@example.com`;
        await register("Reset QA", email);
        const forgot = await call("user", "forgotPassword", {
          email,
        }, { success: 1, resetToken: 1 });
        const resetToken = String(forgot.resetToken);
        assert(resetToken, "expected an exposed reset token");
        const newPassword = "NewStrongPass456!";
        await call("user", "resetPassword", {
          token: resetToken,
          password: newPassword,
        }, { success: 1 });
        await expectFailure(
          () =>
            call("user", "login", { email, password }, {
              token: 1,
              user: { _id: 1 },
            }),
          "UNAUTHORIZED",
        );
        const relogin = await call("user", "login", {
          email,
          password: newPassword,
        }, { token: 1, user: { _id: 1 } });
        assert(relogin.token, "expected a new access token");
      });

      await t.step("rate limiting", async () => {
        const email = `ratelimit.${suffix}@example.com`;
        for (let attempt = 0; attempt < 3; attempt += 1) {
          await call("user", "forgotPassword", { email }, { success: 1 });
        }
        await expectFailure(
          () => call("user", "forgotPassword", { email }, { success: 1 }),
          "RATE_LIMITED",
        );
      });

      await t.step("content publication and module lifecycle", async () => {
        const path = await call(
          "learningPath",
          "add",
          asManager({
            key: `path-${suffix}`,
            title: "Integration Path",
          }),
          { _id: 1, status: 1 },
          managerToken,
        );
        await call(
          "learningPath",
          "publish",
          asManager({
            _id: path._id,
          }),
          { _id: 1, status: 1 },
          managerToken,
        );

        const course = await call(
          "course",
          "add",
          asManager({
            title: "Integration Course",
            path: path._id,
          }),
          { _id: 1, status: 1 },
          managerToken,
        );
        await call(
          "course",
          "publish",
          asManager({
            _id: course._id,
          }),
          { _id: 1, status: 1 },
          managerToken,
        );

        const module = await call(
          "module",
          "add",
          asManager({
            title: "Integration Module",
            course: course._id,
            order: 1,
          }),
          { _id: 1, status: 1 },
          managerToken,
        );

        const published = await call(
          "module",
          "publish",
          asManager({
            _id: module._id,
          }),
          { _id: 1, status: 1 },
          managerToken,
        );
        assertEquals(published.status, "Published");

        await expectFailure(
          () =>
            call(
              "module",
              "update",
              asManager({
                _id: module._id,
                title: "Changed while published",
              }),
              { _id: 1 },
              managerToken,
            ),
          "PUBLISHED_IMMUTABLE",
        );

        const archived = await call(
          "module",
          "archive",
          asManager({
            _id: module._id,
          }),
          { _id: 1, status: 1 },
          managerToken,
        );
        assertEquals(archived.status, "Archived");

        await expectFailure(
          () =>
            call(
              "module",
              "publish",
              asManager({
                _id: module._id,
              }),
              { _id: 1 },
              managerToken,
            ),
          "Restore archived content",
        );

        const restored = await call(
          "module",
          "restore",
          asManager({
            _id: module._id,
          }),
          { _id: 1, status: 1 },
          managerToken,
        );
        assertEquals(restored.status, "Draft");

        await call(
          "module",
          "update",
          asManager({
            _id: module._id,
            title: "Edited Draft Module",
          }),
          { _id: 1 },
          managerToken,
        );

        const republished = await call(
          "module",
          "publish",
          asManager({
            _id: module._id,
          }),
          { _id: 1, status: 1 },
          managerToken,
        );
        assertEquals(republished.status, "Published");

        const learnerRead = await call(
          "module",
          "get",
          asLearner({ _id: module._id }),
          { _id: 1, title: 1, status: 1 },
          learnerToken,
        );
        assertEquals(learnerRead.status, "Published");
      });

      await t.step("media upload", async () => {
        const requested = await call(
          "file",
          "requestUpload",
          asLearner({
            name: "pixel.png",
            mimeType: "image/png",
            size: PNG_1X1.length,
          }),
          {
            file: { _id: 1, status: 1 },
            upload: {
              uploadUrl: 1,
              method: 1,
              headers: 1,
              expiresIn: 1,
            },
          },
          learnerToken,
        );
        const fileId = String(at<Json>(requested, "file._id"));
        const uploadUrl = String(at<Json>(requested, "upload.uploadUrl"));
        const uploadHeaders = at<Record<string, string>>(
          requested,
          "upload.headers",
        );

        const uploaded = await fetch(uploadUrl, {
          method: String(at<Json>(requested, "upload.method")),
          headers: { ...uploadHeaders, "content-type": "image/png" },
          body: PNG_1X1,
        });
        assertEquals(uploaded.status, 204);

        const completed = await call(
          "file",
          "completeUpload",
          asLearner({
            _id: fileId,
          }),
          { _id: 1, status: 1, mimeType: 1 },
          learnerToken,
        );
        assertEquals(completed.status, "uploaded");

        const signed = await call(
          "file",
          "getSignedUrl",
          asLearner({
            _id: fileId,
          }),
          { url: 1, expiresIn: 1 },
          learnerToken,
        );
        const downloadUrl = String(signed.url);
        assert(downloadUrl.startsWith("http"), "expected a signed URL");
        const downloaded = await fetch(downloadUrl);
        assertEquals(downloaded.status, 200);
        const bytes = new Uint8Array(await downloaded.arrayBuffer());
        assertEquals(bytes.length, PNG_1X1.length);
        assertEquals(bytes[0], 0x89);
      });

      await t.step("duplicate concurrent operations", async () => {
        const operationId = `note-${suffix}`;
        const payload = asLearner({
          targetType: "general",
          body: "Concurrent note",
          operationId,
        });
        const [first, second] = await Promise.all([
          call("note", "add", payload, {
            _id: 1,
            body: 1,
            operationId: 1,
          }, learnerToken),
          call("note", "add", payload, {
            _id: 1,
            body: 1,
            operationId: 1,
          }, learnerToken),
        ]);
        assertEquals(first._id, second._id);
        assertEquals(first.operationId, operationId);
      });

      await t.step("camera knowledge database", async () => {
        const provenance = {
          sourceUrl: "https://example.com/camera/spec",
          sourceType: "officialManufacturer",
          verificationStatus: "verified",
          lastVerifiedAt: "2026-01-15T00:00:00.000Z",
        };
        const manufacturer = await call(
          "cameraManufacturer",
          "add",
          asManager({
            key: `mfr-${suffix}`,
            nameEn: "Integration Manufacturer",
            nameFa: "سازنده یکپارچه",
          }),
          { _id: 1, status: 1 },
          managerToken,
        );
        await call(
          "cameraManufacturer",
          "publish",
          asManager({
            _id: manufacturer._id,
          }),
          { _id: 1 },
          managerToken,
        );

        const category = await call(
          "cameraCategory",
          "add",
          asManager({ key: `cat-${suffix}`, nameEn: "Mirrorless" }),
          { _id: 1 },
          managerToken,
        );
        await call(
          "cameraCategory",
          "publish",
          asManager({
            _id: category._id,
          }),
          { _id: 1 },
          managerToken,
        );

        const sensor = await call(
          "cameraSensorType",
          "add",
          asManager({
            key: `sensor-${suffix}`,
            nameEn: "Full Frame",
            sensorWidthMm: 36,
            sensorHeightMm: 24,
            cropFactor: 1,
            ...provenance,
          }),
          { _id: 1 },
          managerToken,
        );
        await call(
          "cameraSensorType",
          "publish",
          asManager({
            _id: sensor._id,
          }),
          { _id: 1 },
          managerToken,
        );

        const model = await call(
          "cameraModel",
          "add",
          asManager({
            key: `model-${suffix}`,
            nameEn: "Integration Camera",
            nameFa: "دوربین یکپارچه",
            manufacturer: manufacturer._id,
            category: category._id,
            sensorType: sensor._id,
            ...provenance,
          }),
          { _id: 1, status: 1 },
          managerToken,
        );

        const specification = await call(
          "cameraSpecification",
          "add",
          asManager({
            key: "iso-range",
            specType: "iso",
            labelEn: "ISO range",
            labelFa: "محدوده ISO",
            valueType: "range",
            valueText: "100-51200",
            valueMin: 100,
            valueMax: 51200,
            model: model._id,
            ...provenance,
          }),
          { _id: 1 },
          managerToken,
        );
        await call(
          "cameraSpecification",
          "publish",
          asManager({
            _id: specification._id,
          }),
          { _id: 1 },
          managerToken,
        );

        const control = await call(
          "cameraControl",
          "add",
          asManager({
            key: "shutter-button",
            labelEn: "Shutter button",
            labelFa: "دکمه شاتر",
            functionEn: "Releases the shutter",
            model: model._id,
            ...provenance,
          }),
          { _id: 1 },
          managerToken,
        );
        await call(
          "cameraControl",
          "publish",
          asManager({
            _id: control._id,
          }),
          { _id: 1 },
          managerToken,
        );

        const menuItem = await call(
          "cameraMenuItem",
          "add",
          asManager({
            key: "iso-auto",
            path: ["Shooting", "ISO", "Auto"],
            labelEn: "Auto ISO",
            labelFa: "ISO خودکار",
            model: model._id,
            ...provenance,
          }),
          { _id: 1 },
          managerToken,
        );
        await call(
          "cameraMenuItem",
          "publish",
          asManager({
            _id: menuItem._id,
          }),
          { _id: 1 },
          managerToken,
        );

        const guide = await call(
          "cameraGuide",
          "add",
          asManager({
            key: "iso-tutorial",
            kind: "tutorial",
            titleEn: "Understanding ISO",
            titleFa: "درک ISO",
            bodyEn: "ISO controls sensitivity.",
            bodyFa: "ISO حساسیت را کنترل می‌کند.",
            model: model._id,
            ...provenance,
          }),
          { _id: 1 },
          managerToken,
        );
        await call(
          "cameraGuide",
          "publish",
          asManager({
            _id: guide._id,
          }),
          { _id: 1 },
          managerToken,
        );

        const accessory = await call(
          "cameraAccessory",
          "add",
          asManager({
            key: `lens-${suffix}`,
            accessoryType: "lens",
            nameEn: "Integration 50mm",
            compatibleModels: [model._id],
            ...provenance,
          }),
          { _id: 1 },
          managerToken,
        );
        await call(
          "cameraAccessory",
          "publish",
          asManager({
            _id: accessory._id,
          }),
          { _id: 1 },
          managerToken,
        );

        const firmware = await call(
          "cameraFirmware",
          "add",
          asManager({
            key: `firmware-${suffix}`,
            firmwareVersion: "1.0.0",
            releaseDate: "2026-01-01",
            model: model._id,
            ...provenance,
          }),
          { _id: 1 },
          managerToken,
        );
        await call(
          "cameraFirmware",
          "publish",
          asManager({
            _id: firmware._id,
          }),
          { _id: 1 },
          managerToken,
        );

        const documentation = await call(
          "cameraDocumentation",
          "add",
          asManager({
            key: `manual-${suffix}`,
            titleEn: "Integration Camera Manual",
            documentType: "userManual",
            language: "en",
            url: "https://example.com/camera/manual",
            model: model._id,
            ...provenance,
          }),
          { _id: 1 },
          managerToken,
        );
        await call(
          "cameraDocumentation",
          "publish",
          asManager({
            _id: documentation._id,
          }),
          { _id: 1 },
          managerToken,
        );

        await call(
          "cameraModel",
          "publish",
          asManager({
            _id: model._id,
          }),
          { _id: 1 },
          managerToken,
        );

        const knowledge = await call(
          "cameraModel",
          "getKnowledge",
          asLearner({ _id: model._id }),
          { _id: 1 },
          learnerToken,
        );
        assertEquals(at<string>(knowledge, "model.nameFa"), "دوربین یکپارچه");
        assertEquals(
          (knowledge.specifications as unknown[]).length,
          1,
        );
        assertEquals((knowledge.controls as unknown[]).length, 1);
        assertEquals((knowledge.menuItems as unknown[]).length, 1);
        assertEquals((knowledge.guides as unknown[]).length, 1);
        assertEquals((knowledge.accessories as unknown[]).length, 1);
        assertEquals((knowledge.firmware as unknown[]).length, 1);
        assertEquals((knowledge.documentation as unknown[]).length, 1);

        const unpublishable = await call(
          "cameraSpecification",
          "add",
          asManager({
            key: "false-verified",
            specType: "iso",
            labelEn: "False verified ISO",
            valueText: "100-25600",
            model: model._id,
            sourceUrl: "https://example.com/community/iso",
            sourceType: "community",
            verificationStatus: "verified",
            lastVerifiedAt: "2026-01-15",
          }),
          { _id: 1 },
          managerToken,
        );
        await expectFailure(
          () =>
            call(
              "cameraSpecification",
              "publish",
              asManager({
                _id: unpublishable._id,
              }),
              { _id: 1 },
              managerToken,
            ),
          "official manufacturer source",
        );

        const unverified = await call(
          "cameraSpecification",
          "add",
          asManager({
            key: "community-iso",
            specType: "iso",
            labelEn: "Community ISO note",
            valueText: "100-25600",
            model: model._id,
            sourceUrl: "https://example.com/community/iso",
            sourceType: "community",
            verificationStatus: "unverified",
            lastVerifiedAt: "2026-01-15",
          }),
          { _id: 1 },
          managerToken,
        );
        await call(
          "cameraSpecification",
          "publish",
          asManager({
            _id: unverified._id,
          }),
          { _id: 1 },
          managerToken,
        );
        const replayed = await call(
          "cameraSpecification",
          "get",
          asLearner({ _id: unverified._id }),
          { _id: 1, status: 1, verificationStatus: 1 },
          learnerToken,
        );
        assertEquals(replayed.status, "Published");
        assertEquals(replayed.verificationStatus, "unverified");

        await expectFailure(
          () =>
            call(
              "cameraSpecification",
              "add",
              asManager({
                key: "missing-source",
                specType: "iso",
                labelEn: "Missing source",
                valueText: "100",
                model: model._id,
                sourceType: "community",
                verificationStatus: "unverified",
                lastVerifiedAt: "2026-01-15",
              }),
              { _id: 1 },
              managerToken,
            ),
          "sourceUrl",
        );

        assert(
          !(cameraKnowledgeCollections as readonly string[]).includes(
            "labScene",
          ),
          "camera knowledge must remain separate from labScene",
        );
      });
    } finally {
      try {
        child.kill("SIGTERM");
        await Promise.race([
          child.status,
          new Promise((resolve) => setTimeout(resolve, 3000)),
        ]);
        child.kill("SIGKILL");
      } catch {
        // The child may already have exited.
      }
      try {
        await db.dropDatabase();
      } catch {
        // Best-effort cleanup of the isolated database.
      }
      await mongo.close();
      try {
        await Deno.remove(uploadDir, { recursive: true });
      } catch {
        // The upload directory may not have been created.
      }
      if (logs.includes("error:")) {
        console.error(logs.slice(-4000));
      }
    }
  },
});
