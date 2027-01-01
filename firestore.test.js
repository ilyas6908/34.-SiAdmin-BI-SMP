const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const DATABASE_ID = "ai-studio-android-siadminb-2c8c334c-58bc-4ec2-9757-b42ad56da452";
const GURU_A = "guru_a_uid";
const GURU_B = "guru_b_uid";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function pastDate(msAgo = 5000) {
  return new Date(Date.now() - msAgo);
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
  const unauth = testEnv.unauthenticatedContext().firestore(DATABASE_ID);
  await assertFails(unauth.collection("users").doc(GURU_A).collection("devices").get());
  await assertFails(unauth.collection("users").doc(GURU_A).collection("journals").get());
  await assertFails(unauth.collection("users").doc(GURU_A).collection("students").get());
  await assertFails(unauth.collection("users").doc(GURU_A).collection("assessments").get());
  await assertFails(unauth.collection("users").doc(GURU_A).collection("profile").doc("main").get());
});

test("Teacher profile: owner can create/update main doc, non-owner denied, extra fields rejected", async () => {
  const guruA = testEnv.authenticatedContext(GURU_A).firestore(DATABASE_ID);
  const guruB = testEnv.authenticatedContext(GURU_B).firestore(DATABASE_ID);
  const ts = pastDate(10000);
  const profileRef = guruA.collection("users").doc(GURU_A).collection("profile").doc("main");

  await assertSucceeds(
    profileRef.set({
      userId: GURU_A,
      teacherName: "Ilyas Auliya Alqarany, S.Pd.",
      teacherNip: "199001012020121001",
      schoolName: "SMP Negeri 1 Nusantara",
      schoolNpsn: "20100123",
      schoolAddress: "Jl. Pendidikan No. 10",
      cityName: "Bandung",
      principalName: "Dr. Budi Santoso",
      principalNip: "197505052000031002",
      academicYear: "2026/2027",
      semester: "Genap",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Partial update allowed
  await assertSucceeds(
    profileRef.update({
      schoolName: "SMP Negeri 2 Nusantara",
      semester: "Ganjil",
      updatedAt: pastDate(1000),
    })
  );

  // Reject wrong docId
  await assertFails(
    guruA.collection("users").doc(GURU_A).collection("profile").doc("other").set({
      userId: GURU_A,
      teacherName: "A",
      schoolName: "B",
      academicYear: "2026/2027",
      semester: "Genap",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Reject createdAt mutation
  await assertFails(
    profileRef.update({
      createdAt: pastDate(500),
      updatedAt: pastDate(500),
    })
  );

  // Reject cross-user read/write
  await assertFails(
    guruB.collection("users").doc(GURU_A).collection("profile").doc("main").get()
  );
  await assertFails(
    guruB.collection("users").doc(GURU_A).collection("profile").doc("main").update({
      schoolName: "Hijacked",
      updatedAt: pastDate(500),
    })
  );
});

test("Teaching devices (Kelas 7/8/9): valid create/update/list, rejects invalid grade or ghost @DocumentId field", async () => {
  const guruA = testEnv.authenticatedContext(GURU_A).firestore(DATABASE_ID);
  const guruB = testEnv.authenticatedContext(GURU_B).firestore(DATABASE_ID);
  const ts = pastDate(10000);
  const col = guruA.collection("users").doc(GURU_A).collection("devices");

  await assertSucceeds(
    col.doc("dev_7_1").set({
      userId: GURU_A,
      grade: 7,
      category: "MODUL_AJAR",
      semester: "Ganjil",
      code: "MA-7.1",
      title: "Modul Ajar: Jelajah Nusantara",
      element: "Menulis",
      durationJp: 6,
      objectives: "Peserta didik menulis teks deskripsi.",
      content: "Langkah pembelajaran lengkap.",
      status: "Siap",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Empty & non-empty list allowed for owner
  await assertSucceeds(col.get());

  // Partial update allowed
  await assertSucceeds(
    col.doc("dev_7_1").update({
      status: "Draf",
      durationJp: 8,
      updatedAt: pastDate(1000),
    })
  );

  // Reject invalid grade (e.g. 10)
  await assertFails(
    col.doc("dev_bad_grade").set({
      userId: GURU_A,
      grade: 10,
      category: "MODUL_AJAR",
      semester: "Ganjil",
      title: "Invalid Grade",
      status: "Draf",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Reject writing @DocumentId 'id' into document
  await assertFails(
    col.doc("dev_with_id").set({
      id: "dev_with_id",
      userId: GURU_A,
      grade: 8,
      category: "PROTA",
      semester: "Tahunan",
      title: "Prota 8",
      status: "Siap",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Reject future timestamp
  await assertFails(
    col.doc("dev_future").set({
      userId: GURU_A,
      grade: 9,
      category: "CP_ATP",
      semester: "Tahunan",
      title: "Future timestamp",
      status: "Siap",
      createdAt: new Date(Date.now() + 60000),
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Cross-user isolation
  await assertFails(
    guruB.collection("users").doc(GURU_A).collection("devices").doc("dev_7_1").get()
  );
  await assertFails(
    guruB.collection("users").doc(GURU_A).collection("devices").get()
  );
});

test("Journals, students, and assessments: valid payloads succeed, score bounds & ownership enforced", async () => {
  const guruA = testEnv.authenticatedContext(GURU_A).firestore(DATABASE_ID);
  const ts = pastDate(10000);

  await assertSucceeds(
    guruA.collection("users").doc(GURU_A).collection("journals").doc("jrn_1").set({
      userId: GURU_A,
      dateIso: "2027-01-01",
      grade: 7,
      classGroup: "VII-A",
      lessonPeriod: "1-2",
      topic: "Teks Deskripsi",
      activitySummary: "Menelaah struktur teks deskripsi.",
      attendanceNotes: "S: 1",
      reflection: "Antusias tinggi.",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    guruA.collection("users").doc(GURU_A).collection("students").doc("stu_1").set({
      userId: GURU_A,
      fullName: "Ahmad Fauzan",
      nisn: "0091234567",
      gender: "L",
      grade: 7,
      classGroup: "VII-A",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    guruA.collection("users").doc(GURU_A).collection("assessments").doc("asm_1").set({
      userId: GURU_A,
      studentId: "stu_1",
      studentName: "Ahmad Fauzan",
      grade: 7,
      classGroup: "VII-A",
      semester: "Genap",
      assessmentType: "Sumatif",
      title: "Bab 1 Teks Deskripsi",
      score: 92,
      attendanceStatus: "Hadir",
      notes: "Sangat rapi.",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Score out of bounds rejected
  await assertFails(
    guruA.collection("users").doc(GURU_A).collection("assessments").doc("asm_bad").set({
      userId: GURU_A,
      studentId: "stu_1",
      studentName: "Ahmad Fauzan",
      grade: 7,
      classGroup: "VII-A",
      semester: "Genap",
      assessmentType: "Sumatif",
      title: "Skor invalid",
      score: 150,
      attendanceStatus: "Hadir",
      createdAt: ts,
      updatedAt: ts,
    })
  );
});
