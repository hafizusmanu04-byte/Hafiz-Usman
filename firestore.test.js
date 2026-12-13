const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_teacher_1";
const BOB_UID = "bob_teacher_2";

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

function validStudentPayload(uid) {
  const now = new Date(Date.now() - 2000);
  return {
    userId: uid,
    fullName: "Zayd Al-Mansoor",
    guardianName: "Tariq Al-Mansoor",
    guardianPhone: "+1-555-0142",
    track: "HIFZ",
    halqa: "Fajr Circle",
    currentJuz: 12,
    currentSurahNumber: 12,
    monthlyFee: 85.0,
    status: "ACTIVE",
    notes: "Strong memorization pace",
    createdAt: now,
    updatedAt: now,
  };
}

test("Unauthenticated access is denied across all academy collections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("students").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("students").doc("stu_1").set(validStudentPayload(ALICE_UID))
  );
});

test("User profile creation, update, and cross-user isolation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Ustadh Usman",
      email: "usman@example.com",
      academyName: "Al-Huda Quran Academy",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      academyName: "Al-Huda Central Campus",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject ghost field (shadow update) and future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      academyName: "Future",
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Cross-user access denied
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).update({ academyName: "Hijacked" }));
});

test("Students CRUD: owner succeeds, extra @DocumentId field fails, cross-user fails", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("students").doc("stu_1").set(validStudentPayload(ALICE_UID))
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("students").doc("stu_1").update({
      currentJuz: 13,
      currentSurahNumber: 13,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // List query on empty or populated user subcollection succeeds for owner, fails for Bob
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("students").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("students").get());

  // Reject writing @DocumentId `id` field
  const badPayload = { ...validStudentPayload(ALICE_UID), id: "stu_2" };
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("students").doc("stu_2").set(badPayload)
  );

  // Reject invalid Juz bounds
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("students").doc("stu_1").update({
      currentJuz: 35,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Recitation logs, attendance, and fee records enforce parent student existence and valid ranges", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 3000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("students").doc("stu_1").set(validStudentPayload(ALICE_UID))
  );

  // Orphaned recitation log (nonexistent student) must fail
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("recitationLogs").doc("log_orphan").set({
      userId: ALICE_UID,
      studentId: "nonexistent",
      studentName: "Ghost",
      sessionType: "SABAQ",
      surahNumber: 2,
      ayahFrom: 1,
      ayahTo: 10,
      juzNumber: 1,
      grade: "MUMTAZ",
      sessionDate: "2026-12-12",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Valid recitation log succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("recitationLogs").doc("log_1").set({
      userId: ALICE_UID,
      studentId: "stu_1",
      studentName: "Zayd Al-Mansoor",
      sessionType: "SABAQ",
      surahNumber: 12,
      ayahFrom: 1,
      ayahTo: 15,
      juzNumber: 12,
      grade: "MUMTAZ",
      sessionDate: "2026-12-12",
      notes: "Clear Madd and Ghunnah",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Valid attendance record succeeds & updates status cleanly
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("attendance").doc("2026-12-12_stu_1").set({
      userId: ALICE_UID,
      studentId: "stu_1",
      studentName: "Zayd Al-Mansoor",
      halqa: "Fajr Circle",
      sessionDate: "2026-12-12",
      status: "PRESENT",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("attendance").doc("2026-12-12_stu_1").update({
      status: "LATE",
      note: "Arrived 10 mins after Fajr",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Valid fee record succeeds & rejects negative amount
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("feeRecords").doc("fee_1").set({
      userId: ALICE_UID,
      studentId: "stu_1",
      studentName: "Zayd Al-Mansoor",
      billingMonth: "2026-12",
      amount: 85.0,
      status: "PAID",
      paymentMethod: "BANK_TRANSFER",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("feeRecords").doc("fee_1").update({
      amount: -10,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});
