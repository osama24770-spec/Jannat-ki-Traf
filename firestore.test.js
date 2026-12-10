const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_123";
const BOB_UID = "bob_456";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validProfilePayload(uid, createdAt, updatedAt) {
  return {
    userId: uid,
    name: "Osama",
    email: "osama@example.com",
    dateOfBirth: "1997-07-17",
    birthYear: 1997,
    expectedLife: 65,
    religion: "Islam",
    challengeStart: "2026-12-07",
    relapseCount: 0,
    bestStreakDays: 5,
    attemptCount: 1,
    streakStartMillis: 1733500000000,
    sleepTime: "22:30",
    remindersEnabled: true,
    setupComplete: true,
    hasSeenTour: false,
    language: "roman",
    themeMode: "dark",
    selectedQari: "ar.alafasy",
    azkar: ["Astagfirullah", "SubhanAllah"],
    motivations: ["Allah ki raza"],
    customTriggers: ["Tanhai"],
    createdAt,
    updatedAt,
  };
}

function validEntryPayload(uid, dateStr, createdAt, updatedAt) {
  return {
    userId: uid,
    date: dateStr,
    challengeDay: 1,
    goodDeed: "Tahajjud aur Dua",
    jannatWish: 90,
    avoidDozakh: 95,
    dozakh: "Definitely No",
    satisfied: "Alhamdulillah",
    rememberedAllah: "I remembered & made Dua to Him",
    rememberAllahOption: "remembered_dua",
    trigger: "Social media",
    motivation: "Allah ki raza",
    selectedZikr: "Astagfirullah",
    tasbihTarget: 100,
    completedAzkar: ["Astagfirullah"],
    tasbihCount: 100,
    astagfirullahCount: 33,
    checkInSlots: ["morning", "midday"],
    challengeCompleted: false,
    listeningSeconds: 120,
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

test("Unauthenticated users are denied across all collections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const ts = new Date(Date.now() - 1000);

  await assertFails(unauthDb.collection(`users/${ALICE_UID}/profile`).get());
  await assertFails(
    unauthDb.collection(`users/${ALICE_UID}/profile`).doc("main").set(validProfilePayload(ALICE_UID, ts, ts))
  );
  await assertFails(unauthDb.collection(`users/${ALICE_UID}/entries`).get());
  await assertFails(unauthDb.collection(`users/${ALICE_UID}/saved_verses`).get());
  await assertFails(unauthDb.collection(`users/${ALICE_UID}/explored_situations`).get());
});

test("Owner can create, update, list, and read their own profile and daily entries", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);
  const updated = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection(`users/${ALICE_UID}/profile`).doc("main").set(validProfilePayload(ALICE_UID, created, created))
  );
  await assertSucceeds(
    aliceDb.collection(`users/${ALICE_UID}/profile`).doc("main").update({
      name: "Muhammad Osama",
      language: "ar",
      hasSeenTour: true,
      updatedAt: updated,
    })
  );
  await assertSucceeds(aliceDb.collection(`users/${ALICE_UID}/profile`).get());

  await assertSucceeds(
    aliceDb.collection(`users/${ALICE_UID}/entries`).doc("2026-12-07").set(validEntryPayload(ALICE_UID, "2026-12-07", created, created))
  );
  await assertSucceeds(
    aliceDb.collection(`users/${ALICE_UID}/entries`).doc("2026-12-07").update({
      nightDone: "yes",
      challengeCompleted: true,
      updatedAt: updated,
    })
  );
  await assertSucceeds(aliceDb.collection(`users/${ALICE_UID}/entries`).get());
});

test("Owner can create and update saved_verses and explored_situations", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const ts = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection(`users/${ALICE_UID}/saved_verses`).doc("39_53").set({
      userId: ALICE_UID,
      ayahRef: "39:53",
      reference: "Surah Az-Zumar 39:53",
      arabic: "قُلْ يَا عِبَادِيَ",
      translation: "Do not despair of Allah's mercy.",
      situationId: "guilt_after_sin",
      bookmarked: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    aliceDb.collection(`users/${ALICE_UID}/saved_verses`).doc("39_53").update({
      bookmarked: false,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertSucceeds(
    aliceDb.collection(`users/${ALICE_UID}/explored_situations`).doc("waswasa").set({
      userId: ALICE_UID,
      situationKey: "waswasa",
      categoryGroup: "spiritual",
      exploreCount: 1,
      emergencyUsed: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    aliceDb.collection(`users/${ALICE_UID}/explored_situations`).doc("waswasa").update({
      exploreCount: 2,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Cross-user isolation, ghost fields, immutable mutation, future timestamp, and bad IDs are rejected", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection(`users/${ALICE_UID}/profile`).doc("main").set(validProfilePayload(ALICE_UID, ts, ts))
  );

  // Cross-user read & write fail
  await assertFails(bobDb.collection(`users/${ALICE_UID}/profile`).doc("main").get());
  await assertFails(bobDb.collection(`users/${ALICE_UID}/profile`).get());
  await assertFails(bobDb.collection(`users/${ALICE_UID}/profile`).doc("main").update({ name: "Hacker", updatedAt: ts }));

  // Ghost field & DocumentId `id` field fail
  await assertFails(
    aliceDb.collection(`users/${ALICE_UID}/profile`).doc("main2").set({
      ...validProfilePayload(ALICE_UID, ts, ts),
      isAdmin: true,
    })
  );
  await assertFails(
    aliceDb.collection(`users/${ALICE_UID}/saved_verses`).doc("93_3").set({
      id: "93_3",
      userId: ALICE_UID,
      ayahRef: "93:3",
      reference: "Ad-Duha 93:3",
      arabic: "مَا وَدَّعَكَ رَبُّكَ",
      translation: "Your Lord has not abandoned you.",
      bookmarked: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Immutable createdAt mutation fails
  await assertFails(
    aliceDb.collection(`users/${ALICE_UID}/profile`).doc("main").update({
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Future timestamp tampering fails
  await assertFails(
    aliceDb.collection(`users/${ALICE_UID}/entries`).doc("2026-12-08").set(
      validEntryPayload(ALICE_UID, "2026-12-08", new Date(Date.now() + 60000), ts)
    )
  );

  // Invalid language enum fails
  await assertFails(
    aliceDb.collection(`users/${ALICE_UID}/profile`).doc("main").update({
      language: "klingon",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});
