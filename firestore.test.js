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
const CHARLIE_UID = "charlie_uid_789";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function buildStats(uid, displayName, overrides = {}) {
  return {
    uid,
    displayName,
    salahStreak: 7,
    bestStreak: 12,
    todaySalahCount: 4,
    totalPrayersLogged: 42,
    todayDeedsCount: 3,
    zikrTodayCount: 99,
    gardenPlantCount: 15,
    gardenTierLabel: "Sprout Courtyard",
    syncedEpochDay: 20400,
    updatedAt: new Date(Date.now() - 1000),
    ...overrides,
  };
}

function buildCircle(code, name, circleType, ownerUid, displayName, overrides = {}) {
  const now = new Date(Date.now() - 5000);
  return {
    code,
    name,
    circleType,
    ownerId: ownerUid,
    memberUids: [ownerUid],
    memberStats: {
      [ownerUid]: buildStats(ownerUid, displayName, { updatedAt: now }),
    },
    createdAt: now,
    updatedAt: now,
    ...overrides,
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

test("Unauthenticated user: cannot read, list, create, or update circles", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("circles").get());
  await assertFails(unauthDb.collection("circles").doc("FAM-12345").get());
  await assertFails(
    unauthDb.collection("circles").doc("FAM-12345").set(
      buildCircle("FAM-12345", "Test Family", "FAMILY", ALICE_UID, "Alice")
    )
  );
});

test("Authenticated user: create FAMILY and COMMUNITY circles with Kotlin-mirrored payloads", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();

  await assertSucceeds(
    aliceDb.collection("circles").doc("FAM-7K9M2").set(
      buildCircle("FAM-7K9M2", "Al-Noor Family", "FAMILY", ALICE_UID, "Alice")
    )
  );

  await assertSucceeds(
    aliceDb.collection("circles").doc("COM-4X8P3").set(
      buildCircle("COM-4X8P3", "Masjid Fajr Club", "COMMUNITY", ALICE_UID, "Alice")
    )
  );

  // Reject ghost field / @DocumentId id injection
  await assertFails(
    aliceDb.collection("circles").doc("FAM-GHOST").set({
      ...buildCircle("FAM-GHOST", "Ghost", "FAMILY", ALICE_UID, "Alice"),
      id: "FAM-GHOST",
    })
  );

  // Reject spoofing another ownerId or invalid circleType
  await assertFails(
    aliceDb.collection("circles").doc("FAM-SPOOF").set(
      buildCircle("FAM-SPOOF", "Spoof", "FAMILY", BOB_UID, "Alice")
    )
  );
  await assertFails(
    aliceDb.collection("circles").doc("BAD-11111").set(
      buildCircle("BAD-11111", "Bad Type", "PUBLIC_GLOBAL", ALICE_UID, "Alice")
    )
  );
  // Reject tampered future timestamp
  await assertFails(
    aliceDb.collection("circles").doc("FAM-FUTUR").set(
      buildCircle("FAM-FUTUR", "Future", "FAMILY", ALICE_UID, "Alice", {
        createdAt: new Date(Date.now() + 60000),
      })
    )
  );
});

test("Scoped query alignment: array-contains memberUids succeeds; unfiltered list fails; non-member get fails", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("circles").doc("FAM-7K9M2").set(
      buildCircle("FAM-7K9M2", "Al-Noor Family", "FAMILY", ALICE_UID, "Alice")
    );
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  // Matches Kotlin repository: collection("circles").whereArrayContains("memberUids", uid)
  await assertSucceeds(
    aliceDb.collection("circles").where("memberUids", "array-contains", ALICE_UID).get()
  );
  await assertSucceeds(aliceDb.collection("circles").doc("FAM-7K9M2").get());

  // Unfiltered list query must be rejected
  await assertFails(aliceDb.collection("circles").get());

  // Non-member cannot read Alice's circle directly
  await assertFails(bobDb.collection("circles").doc("FAM-7K9M2").get());
  await assertFails(
    bobDb.collection("circles").where("memberUids", "array-contains", ALICE_UID).get()
  );
});

test("Member join, live stats sync, member isolation, leave, and owner delete", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const charlieDb = testEnv.authenticatedContext(CHARLIE_UID).firestore();

  await assertSucceeds(
    aliceDb.collection("circles").doc("FAM-7K9M2").set(
      buildCircle("FAM-7K9M2", "Al-Noor Family", "FAMILY", ALICE_UID, "Alice")
    )
  );

  // Bob joins with his own UID & stats
  await assertSucceeds(
    bobDb.collection("circles").doc("FAM-7K9M2").update({
      memberUids: [ALICE_UID, BOB_UID],
      "memberStats.bob_uid_456": buildStats(BOB_UID, "Bob"),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Bob can now read the circle and see Alice's stats
  await assertSucceeds(bobDb.collection("circles").doc("FAM-7K9M2").get());
  await assertSucceeds(
    bobDb.collection("circles").where("memberUids", "array-contains", BOB_UID).get()
  );

  // Bob can sync ONLY his own stats
  await assertSucceeds(
    bobDb.collection("circles").doc("FAM-7K9M2").update({
      "memberStats.bob_uid_456": buildStats(BOB_UID, "Bob", {
        salahStreak: 8,
        todaySalahCount: 5,
      }),
      updatedAt: new Date(Date.now() - 200),
    })
  );

  // Bob CANNOT overwrite Alice's stats or rename Alice's circle or delete it
  await assertFails(
    bobDb.collection("circles").doc("FAM-7K9M2").update({
      "memberStats.alice_uid_123": buildStats(ALICE_UID, "Hacked", { salahStreak: 0 }),
      updatedAt: new Date(Date.now() - 100),
    })
  );
  await assertFails(
    bobDb.collection("circles").doc("FAM-7K9M2").update({
      name: "Hijacked Family",
      updatedAt: new Date(Date.now() - 100),
    })
  );
  await assertFails(bobDb.collection("circles").doc("FAM-7K9M2").delete());

  // Charlie cannot sneak in another UID when joining
  await assertFails(
    charlieDb.collection("circles").doc("FAM-7K9M2").update({
      memberUids: [ALICE_UID, BOB_UID, CHARLIE_UID, "extra_uid"],
      "memberStats.charlie_uid_789": buildStats(CHARLIE_UID, "Charlie"),
      updatedAt: new Date(Date.now() - 100),
    })
  );

  // Bob leaves cleanly (removes only himself from memberUids & memberStats)
  const { FieldValue } = require("@firebase/rules-unit-testing");
  // Simulate FieldValue.delete() via plain update omitting bob_uid_456 in full map or deleteField
  const bobSnap = await bobDb.collection("circles").doc("FAM-7K9M2").get();
  const currentStats = { ...bobSnap.data().memberStats };
  delete currentStats[BOB_UID];
  await assertSucceeds(
    bobDb.collection("circles").doc("FAM-7K9M2").update({
      memberUids: [ALICE_UID],
      memberStats: currentStats,
      updatedAt: new Date(Date.now() - 100),
    })
  );

  // Owner Alice can rename and delete
  await assertSucceeds(
    aliceDb.collection("circles").doc("FAM-7K9M2").update({
      name: "Al-Noor Sanctuary",
      updatedAt: new Date(Date.now() - 50),
    })
  );
  await assertSucceeds(aliceDb.collection("circles").doc("FAM-7K9M2").delete());
});
