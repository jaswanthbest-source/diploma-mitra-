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

test("Unauthenticated users cannot read or write any user or curriculum data", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("study_blocks").get());
  await assertFails(
    unauthDb.collection("curriculum_items").where("published", "==", true).get()
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("doubts").doc("d1").set({
      userId: ALICE_UID,
      question: "Test?",
      answer: "Test",
      source: "ai",
      createdAtMillis: 1000,
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("UserSettings: owner create, partial update, cross-user denial, and immutable createdAt guard", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      darkMode: false,
      useTeluguScript: true,
      examName: "AP SBTET C-23 Sem 5",
      examDateMillis: Date.now() + 86400000,
      englishLessonIndex: 1,
      completedEnglishQuizIds: ["0"],
      remindersEnabled: true,
      reminderHour: 19,
      reminderMinute: 30,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      useTeluguScript: false,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Immutable createdAt mutation must fail
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Future timestamp must fail
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Cross-user read/write must fail
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      darkMode: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("StudyBlocks: owner CRUD, shadow field rejection, and cross-user denial", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("study_blocks").doc("blk_1").set({
      userId: ALICE_UID,
      dayOfWeek: "Mon",
      timeSlot: "07:00 PM - 08:00 PM",
      subjectOrSkill: "CM-503 Android Programming",
      focusType: "College",
      completed: false,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("study_blocks").get()
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("study_blocks").doc("blk_1").update({
      completed: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject ghost "id" field
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("study_blocks").doc("blk_2").set({
      id: "blk_2",
      userId: ALICE_UID,
      dayOfWeek: "Tue",
      timeSlot: "07:00 PM - 08:00 PM",
      subjectOrSkill: "DBMS",
      focusType: "College",
      completed: false,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Cross-user isolation
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("study_blocks").get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("study_blocks").doc("blk_1").delete()
  );
});

test("LearningLogs, ProjectSteps, and Doubts: owner operations and validation bounds", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("learning_logs").doc("log_1").set({
      userId: ALICE_UID,
      dateIso: "2026-12-17",
      topic: "SQL Joins",
      minutesSpent: 30,
      note: "INNER JOIN vs LEFT JOIN",
      confidence: "Confident",
      createdAtMillis: 1700000000000,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("learning_logs").doc("log_bad").set({
      userId: ALICE_UID,
      dateIso: "bad-date",
      topic: "SQL",
      minutesSpent: 30,
      note: "",
      confidence: "Confident",
      createdAtMillis: 1700000000000,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("project_steps").doc("proj_student_card_0").set({
      userId: ALICE_UID,
      projectId: "proj_student_card",
      stepIndex: 0,
      done: true,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("project_steps").doc("proj_student_card_0").update({
      done: false,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("doubts").doc("dbt_1").set({
      userId: ALICE_UID,
      question: "What is normalization in DBMS?",
      answer: "Normalization organizes tables to reduce duplicate data.",
      source: "ai",
      createdAtMillis: 1700000000000,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("doubts").get()
  );
});

test("CurriculumItems: signed-in users can read published items only; client writes blocked", async () => {
  await testEnv.withSecurityRulesDisabled(async (context) => {
    const adminDb = context.firestore();
    await adminDb.collection("curriculum_items").doc("c23_cm503").set({
      itemType: "c23_note",
      title: "CM-503 Android Programming Notes",
      category: "Sem 5",
      summary: "Activity lifecycle, Compose UI, and Room basics.",
      tenglishNote: "Lifecycle callbacks gurthu pettukondi.",
      teluguUnicodeNote: "లైఫ్ సైకిల్ కాల్‌బ్యాక్‌లు గుర్తు పెట్టుకోండి.",
      extraUrl: "",
      semesterOrLevel: "Semester 5",
      published: true,
    });
    await adminDb.collection("curriculum_items").doc("draft_hidden").set({
      itemType: "topic",
      title: "Draft Lesson",
      category: "Sem 5",
      summary: "Draft",
      tenglishNote: "",
      teluguUnicodeNote: "",
      extraUrl: "",
      semesterOrLevel: "Semester 5",
      published: false,
    });
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();

  // Filtered query matches rule constraint
  await assertSucceeds(
    aliceDb.collection("curriculum_items").where("published", "==", true).get()
  );
  await assertSucceeds(aliceDb.collection("curriculum_items").doc("c23_cm503").get());

  // Unfiltered list or unpublished doc read must fail
  await assertFails(aliceDb.collection("curriculum_items").get());
  await assertFails(aliceDb.collection("curriculum_items").doc("draft_hidden").get());

  // Client writes must fail
  await assertFails(
    aliceDb.collection("curriculum_items").doc("hack").set({
      itemType: "topic",
      title: "Hack",
      category: "Sem 5",
      summary: "x",
      tenglishNote: "",
      teluguUnicodeNote: "",
      extraUrl: "",
      semesterOrLevel: "Sem 5",
      published: true,
    })
  );
});

test("SkillProgress: owner create/update, enum validation, and cross-user denial", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("skill_progress").doc("skill_sql").set({
      userId: ALICE_UID,
      skillId: "skill_sql",
      status: "LEARNING",
      updatedAtMillis: 1700000000000,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("skill_progress").doc("skill_sql").update({
      status: "COMPLETED",
      updatedAtMillis: 1700000010000,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Invalid enum must fail
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("skill_progress").doc("skill_html").set({
      userId: ALICE_UID,
      skillId: "skill_html",
      status: "EXPERT",
      updatedAtMillis: 1700000000000,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Cross-user read/write must fail
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("skill_progress").get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("skill_progress").doc("skill_sql").update({
      status: "NOT_STARTED",
      updatedAtMillis: 1700000020000,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("GuideSessions and GuideMessages: owner CRUD, role immutability, feedback update, and cross-user denial", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("guide_sessions").doc("sess_1").set({
      userId: ALICE_UID,
      title: "SQL JOINs help",
      createdAtMillis: 1700000000000,
      updatedAtMillis: 1700000000000,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("guide_messages").doc("msg_1").set({
      userId: ALICE_UID,
      sessionId: "sess_1",
      role: "model",
      text: "Chala simple! INNER JOIN matches rows in both tables.",
      feedback: "none",
      createdAtMillis: 1700000001000,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("guide_messages").doc("msg_1").update({
      feedback: "like",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Role mutation must fail
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("guide_messages").doc("msg_1").update({
      role: "user",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Invalid feedback enum must fail
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("guide_messages").doc("msg_1").update({
      feedback: "love",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Cross-user isolation
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("guide_sessions").get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("guide_messages").where("sessionId", "==", "sess_1").get()
  );
});

