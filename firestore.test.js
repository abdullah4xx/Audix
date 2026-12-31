const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_uid_123";
const BOB_UID = "bob_uid_456";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validSettingsPayload(uid, createdAt, updatedAt) {
  return {
    userId: uid,
    schemaVersion: 1,
    themeMode: "DARK",
    visualStyle: "MATERIAL3",
    m3AccentKey: "dynamic",
    appLanguage: "ARABIC",
    roundCovers: false,
    reduceMotion: false,
    hideCollaborators: false,
    intelligentSorting: true,
    excludeNonMusic: true,
    hideCallRecordings: true,
    minTrackDurationSec: 15,
    excludedFolderPaths: ["/storage/emulated/0/Recordings"],
    visibleTabs: ["songs", "albums", "artists", "genres", "folders", "playlists"],
    keepShuffle: true,
    rememberPause: false,
    rewindBeforePrev: true,
    repeatPause: false,
    volumeBoostEnabled: true,
    preAmpDb: 0.0,
    eqEnabled: false,
    eqPreset: "flat",
    eqBandLevelsMb: [0, 0, 0, 0, 0],
    replayGainEnabled: false,
    lyricsFontScale: 1.0,
    autoResumeLongTracks: true,
    sepComma: true,
    sepSlash: true,
    sepAnd: false,
    sepPlus: false,
    crossfadeSec: 0,
    customWallpaperDim: 0.25,
    customWallpaperEnabled: true,
    customWallpaperAllThemes: true,
    createdAt,
    updatedAt,
  };
}

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

test("Unauthenticated user cannot read or write any backup", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const ts = new Date(Date.now() - 1000);
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("backups").doc("settings").get()
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("backups").get()
  );
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("backups")
      .doc("settings")
      .set(validSettingsPayload(ALICE_UID, ts, ts))
  );
});

test("Authenticated user can create, partial-update, read, list, and delete their own settings backup", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);
  const docRef = aliceDb.collection("users").doc(ALICE_UID).collection("backups").doc("settings");

  await assertSucceeds(docRef.set(validSettingsPayload(ALICE_UID, created, created)));
  await assertSucceeds(docRef.get());
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("backups").get());

  await assertSucceeds(
    docRef.update({
      themeMode: "LIGHT",
      visualStyle: "INKLET",
      roundCovers: true,
      crossfadeSec: 4,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertSucceeds(docRef.delete());
});

test("Cross-user isolation blocks Alice from reading or writing Bob's backup", async () => {
  const created = new Date(Date.now() - 10000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx
      .firestore()
      .collection("users")
      .doc(BOB_UID)
      .collection("backups")
      .doc("settings")
      .set(validSettingsPayload(BOB_UID, created, created));
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDocRef = aliceDb.collection("users").doc(BOB_UID).collection("backups").doc("settings");

  await assertFails(bobDocRef.get());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("backups").get());
  await assertFails(bobDocRef.update({ themeMode: "LIGHT", updatedAt: new Date(Date.now() - 1000) }));
  await assertFails(bobDocRef.set(validSettingsPayload(ALICE_UID, created, created)));
  await assertFails(bobDocRef.delete());
});

test("Rejects arbitrary doc IDs, shadow fields, future timestamps, out-of-bounds values, and immutable createdAt changes", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  // Wrong document ID (only 'settings' allowed)
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("backups")
      .doc("other_doc")
      .set(validSettingsPayload(ALICE_UID, created, created))
  );

  // Shadow extra field rejected
  const withShadow = { ...validSettingsPayload(ALICE_UID, created, created), id: "settings", admin: true };
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("backups").doc("settings").set(withShadow)
  );

  // Future timestamp rejected
  const future = new Date(Date.now() + 120000);
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("backups")
      .doc("settings")
      .set(validSettingsPayload(ALICE_UID, future, created))
  );

  // Out-of-bounds duration rejected
  const badDur = { ...validSettingsPayload(ALICE_UID, created, created), minTrackDurationSec: 9999 };
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("backups").doc("settings").set(badDur)
  );

  // Create valid doc, then verify createdAt and userId immutability on update
  const docRef = aliceDb.collection("users").doc(ALICE_UID).collection("backups").doc("settings");
  await assertSucceeds(docRef.set(validSettingsPayload(ALICE_UID, created, created)));
  await assertFails(
    docRef.update({
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    docRef.update({
      userId: BOB_UID,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});
