const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_um_123";
const BOB_UID = "bob_um_456";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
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

test("Unauthenticated user cannot read or write any Mili collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("facility_reviews").where("campus", "==", "UM").get());
  await assertFails(unauthDb.collection("faculty_leaderboard").where("campus", "==", "UM").get());
});

test("User profile isolation, valid create, partial updates, and ghost-field rejection", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      fullName: "Nadiyah Amin",
      siswaEmail: "22001234@siswa.um.edu.my",
      googleEmail: "b23.nadiyah@gmail.com",
      faculty: "Faculty of Computer Science & Information Technology",
      matricNumber: "22001234",
      points: 120,
      completedMissionIds: ["mission_refill"],
      claimedRewardIds: [],
      createdAt: now,
      updatedAt: now,
    })
  );

  // Bob cannot read or overwrite Alice's PII profile
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      points: 9999,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Valid mission completion update succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      points: 170,
      completedMissionIds: ["mission_refill", "mission_rate"],
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Shadow update with ghost field fails
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      points: 200,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Immutable createdAt mutation fails
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      points: 200,
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Student reviews & technician reports enforce owner-only subcollections and schema", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("reviews").doc("rev_1").set({
      userId: ALICE_UID,
      facilityId: "fsktm_dispenser_1",
      facilityName: "FSKTM Block A Dispenser",
      facultyName: "Faculty of Computer Science & Information Technology",
      facilityType: "DISPENSER",
      rating: 5,
      comment: "Cold and clean water refill station near lecture hall!",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("reviews").get());

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("reports").doc("rep_1").set({
      userId: ALICE_UID,
      facultyName: "Faculty of Engineering",
      facilityType: "RESTROOM",
      floorLocation: "Level 2 West Wing",
      issueTags: ["Leaking Tap"],
      description: "Sink tap dripping continuously.",
      emailDraft: "Dear UM Maintenance...",
      recipientEmail: "hep_maintenance@um.edu.my",
      status: "submitted",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("reports").get());
});

test("Campus facility_reviews & faculty_leaderboard require UM campus filter and valid bounds", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("facility_reviews").doc("frev_1").set({
      userId: ALICE_UID,
      campus: "UM",
      facilityId: "fsktm_dispenser_1",
      authorName: "Nadiyah",
      authorFaculty: "FSKTM",
      rating: 5,
      comment: "Very cold water and fast flow.",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Aligned campus query succeeds, unfiltered query fails
  await assertSucceeds(
    bobDb.collection("facility_reviews").where("campus", "==", "UM").get()
  );
  await assertFails(bobDb.collection("facility_reviews").get());

  // Bob cannot delete Alice's review
  await assertFails(bobDb.collection("facility_reviews").doc("frev_1").delete());

  // Faculty leaderboard create + bounded increment
  await assertSucceeds(
    aliceDb.collection("faculty_leaderboard").doc("fsktm").set({
      campus: "UM",
      facultyCode: "FSKTM",
      facultyName: "Faculty of Computer Science & Information Technology",
      totalPoints: 450,
      reviewCount: 4,
      reportCount: 2,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    bobDb.collection("faculty_leaderboard").where("campus", "==", "UM").get()
  );
  await assertFails(bobDb.collection("faculty_leaderboard").get());

  await assertSucceeds(
    bobDb.collection("faculty_leaderboard").doc("fsktm").update({
      totalPoints: 475,
      reviewCount: 5,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Excessive point jump (> 500) rejected
  await assertFails(
    bobDb.collection("faculty_leaderboard").doc("fsktm").update({
      totalPoints: 99999,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Shared reports readable by all signed-in; status update only technician", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID, fullName: "Alice", siswaEmail: "a@siswa.um.edu.my",
      faculty: "FSKTM", matricNumber: "1", points: 0, role: "student",
      completedMissionIds: [], claimedRewardIds: [], createdAt: now, updatedAt: now,
    });
    await ctx.firestore().collection("users").doc(BOB_UID).set({
      userId: BOB_UID, fullName: "Bob", siswaEmail: "b@siswa.um.edu.my",
      faculty: "FSKTM", matricNumber: "2", points: 0, role: "technician",
      completedMissionIds: [], claimedRewardIds: [], createdAt: now, updatedAt: now,
    });
  });

  await assertSucceeds(
    aliceDb.collection("reports").doc("rep_shared").set({
      userId: ALICE_UID, facultyName: "FSKTM", facilityType: "DISPENSER",
      floorLocation: "L1", issueTags: [], description: "Empty", emailDraft: "draft",
      recipientEmail: "hep_maintenance@um.edu.my", status: "submitted",
      createdAt: now, updatedAt: now,
    })
  );
  await assertSucceeds(bobDb.collection("reports").doc("rep_shared").get());

  // student cannot change status
  await assertFails(
    aliceDb.collection("reports").doc("rep_shared").update({ status: "done", updatedAt: new Date() })
  );
  // technician can
  await assertSucceeds(
    bobDb.collection("reports").doc("rep_shared").update({ status: "under_review", updatedAt: new Date() })
  );
});

test("Notifications: student can only create new_report for technician for owned report", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID, fullName: "Alice", siswaEmail: "a@siswa.um.edu.my",
      faculty: "FSKTM", matricNumber: "1", points: 0, role: "student",
      completedMissionIds: [], claimedRewardIds: [], createdAt: now, updatedAt: now,
    });
    await ctx.firestore().collection("reports").doc("rep_owned").set({
      userId: ALICE_UID, facultyName: "FSKTM", facilityType: "DISPENSER",
      floorLocation: "L1", issueTags: [], description: "Empty", emailDraft: "draft",
      recipientEmail: "hep_maintenance@um.edu.my", status: "submitted",
      createdAt: now, updatedAt: now,
    });
  });

  // valid new_report notification by owner succeeds
  await assertSucceeds(
    aliceDb.collection("notifications").doc("n1").set({
      recipientRole: "technician", recipientUserId: "", type: "new_report",
      title: "New", body: "b", relatedReportId: "rep_owned", read: false, createdAt: now,
    })
  );
  // arbitrary notification by student fails
  await assertFails(
    aliceDb.collection("notifications").doc("n2").set({
      recipientUserId: ALICE_UID, recipientRole: "", type: "status_changed",
      title: "x", body: "y", relatedReportId: "rep_owned", read: false, createdAt: now,
    })
  );
});
