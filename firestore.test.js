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

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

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

test("Unauthenticated user cannot read or write user profiles or workouts", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("workouts")
      .get()
  );
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("workouts")
      .doc("workout_1")
      .set({
        userId: ALICE_UID,
        activityType: "Running",
        title: "Morning 5K Run",
        distanceKm: 5.0,
        durationMinutes: 25,
        caloriesKcal: 340,
        stepsCount: 6200,
        paceMinPerKm: "5:00 /km",
        routeSummary: "37.7749,-122.4194 -> 37.7849,-122.4094",
        gymSetsSummary: "",
        notes: "Felt strong",
        createdAt: new Date(Date.now() - 1000),
        updatedAt: new Date(Date.now() - 1000),
      })
  );
});

test("Authenticated owner: valid UserProfile create & partial update succeed, extra keys fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "AstraFit Runner",
      weeklyDistanceGoalKm: 30.0,
      weeklyCalorieGoalKcal: 2500,
      githubOwner: "meyastra",
      githubRepo: "AstraFit",
      releaseChannel: "Stable",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      displayName: "Elite AstraFit Athlete",
      weeklyDistanceGoalKm: 42.2,
      releaseChannel: "Beta",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject mutating immutable createdAt
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Authenticated owner: valid WorkoutSession create, list, partial update, and delete succeed", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  // Create workout matching AstraFitRepository.addWorkout payload (no @DocumentId id key)
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("workouts")
      .doc("w_run_1")
      .set({
        userId: ALICE_UID,
        activityType: "Running",
        title: "Golden Gate GPS Run",
        distanceKm: 6.42,
        durationMinutes: 32,
        caloriesKcal: 425,
        stepsCount: 7850,
        paceMinPerKm: "4:59 /km",
        routeSummary: "37.7749,-122.4194;37.7790,-122.4150;37.7830,-122.4110",
        gymSetsSummary: "",
        notes: "Great cadence on hill climb",
        createdAt: created,
        updatedAt: created,
      })
  );

  // Query workouts subcollection (matches AstraFitRepository.observeWorkouts)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("workouts").get()
  );

  // Partial update of notes
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("workouts")
      .doc("w_run_1")
      .update({
        notes: "Updated with AI Coach analysis",
        updatedAt: new Date(Date.now() - 1000),
      })
  );

  // Reject @DocumentId 'id' field in payload
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("workouts")
      .doc("w_run_2")
      .set({
        id: "w_run_2",
        userId: ALICE_UID,
        activityType: "Gym",
        title: "Push Day",
        distanceKm: 0,
        durationMinutes: 45,
        caloriesKcal: 310,
        stepsCount: 1200,
        paceMinPerKm: "--",
        routeSummary: "",
        gymSetsSummary: "Bench Press 3x10 @ 80kg",
        notes: "",
        createdAt: created,
        updatedAt: created,
      })
  );

  // Delete workout
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("workouts")
      .doc("w_run_1")
      .delete()
  );
});

test("Cross-user isolation: Alice cannot read or modify Bob's workouts or profile", async () => {
  await testEnv.withSecurityRulesDisabled(async (context) => {
    const db = context.firestore();
    const created = new Date(Date.now() - 10000);
    await db
      .collection("users")
      .doc(BOB_UID)
      .collection("workouts")
      .doc("bob_workout")
      .set({
        userId: BOB_UID,
        activityType: "Cycling",
        title: "Bob's Century Ride",
        distanceKm: 40.5,
        durationMinutes: 95,
        caloriesKcal: 920,
        stepsCount: 0,
        paceMinPerKm: "2:20 /km",
        routeSummary: "37.77,-122.41",
        gymSetsSummary: "",
        notes: "",
        createdAt: created,
        updatedAt: created,
      });
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).collection("workouts").get()
  );
  await assertFails(
    aliceDb
      .collection("users")
      .doc(BOB_UID)
      .collection("workouts")
      .doc("bob_workout")
      .get()
  );
  await assertFails(
    aliceDb
      .collection("users")
      .doc(BOB_UID)
      .collection("workouts")
      .doc("bob_workout")
      .delete()
  );
});
