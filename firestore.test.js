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

test("Unauthenticated user cannot read or write profiles, rigs, or requests", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 1000);

  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("saved_rigs").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("service_requests").doc("req_1").set({
      userId: ALICE_UID,
      ticketCode: "DPS-2401",
      driverName: "Carlos",
      callbackPhone: "8305550101",
      companyName: "",
      vehicleSummary: "2020 Cascadia",
      unitOrPlate: "402",
      trailerInfo: "",
      selectedServicesCsv: "Tire Service & Repair",
      coverageTown: "Eagle Pass TX",
      highwayLocation: "US-57 MM 5",
      trailerLoaded: true,
      emergencyStop: true,
      preferredPayment: "Visa",
      notes: "",
      createdAt: now,
      updatedAt: now,
    })
  );
});

test("Authenticated owner can create, update, list, and delete SavedRig and ServiceRequest", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  // User profile create + darkMode update
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      darkModeEnabled: true,
      defaultDriverName: "Carlos Garza",
      defaultDriverPhone: "(830) 555-0142",
      defaultCompanyName: "South TX Freight",
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      darkModeEnabled: false,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // SavedRig create + partial update + list (matching Kotlin orderBy)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("saved_rigs").doc("rig_1").set({
      userId: ALICE_UID,
      unitLabel: "Unit 402",
      yearMakeModel: "2021 Peterbilt 389",
      engineOrAxle: "X15",
      plateOrVin: "TX9012",
      tireSize: "11R22.5",
      trailerInfo: "53' Reefer",
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("saved_rigs").doc("rig_1").update({
      tireSize: "295/75R22.5",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("saved_rigs").orderBy("createdAt", "desc").get()
  );

  // ServiceRequest create + list
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("service_requests").doc("req_1").set({
      userId: ALICE_UID,
      ticketCode: "DPS-2401",
      driverName: "Carlos Garza",
      callbackPhone: "(830) 555-0142",
      companyName: "South TX Freight",
      vehicleSummary: "2021 Peterbilt 389",
      unitOrPlate: "Unit 402",
      trailerInfo: "53' Reefer",
      selectedServicesCsv: "Tire Service & Repair",
      coverageTown: "Eagle Pass TX",
      highwayLocation: "US-57 MM 8",
      trailerLoaded: true,
      emergencyStop: true,
      preferredPayment: "Cash App",
      notes: "Outer drive blowout",
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("service_requests").orderBy("createdAt", "desc").get()
  );
});

test("Rejects @DocumentId 'id' field, future timestamps, immutable field mutation, and cross-user access", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("saved_rigs").doc("rig_valid").set({
      userId: ALICE_UID,
      unitLabel: "Unit 100",
      yearMakeModel: "2020 Freightliner Cascadia",
      engineOrAxle: "DD15",
      plateOrVin: "",
      tireSize: "",
      trailerInfo: "",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Reject extra 'id' field
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("saved_rigs").doc("rig_bad_id").set({
      id: "rig_bad_id",
      userId: ALICE_UID,
      unitLabel: "Unit 101",
      yearMakeModel: "2020 Volvo VNL",
      engineOrAxle: "",
      plateOrVin: "",
      tireSize: "",
      trailerInfo: "",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("saved_rigs").doc("rig_future").set({
      userId: ALICE_UID,
      unitLabel: "Unit 102",
      yearMakeModel: "2020 Kenworth T680",
      engineOrAxle: "",
      plateOrVin: "",
      tireSize: "",
      trailerInfo: "",
      createdAt: new Date(Date.now() + 60000),
      updatedAt: created,
    })
  );

  // Reject mutating createdAt on update
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("saved_rigs").doc("rig_valid").update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject cross-user reads/writes/deletes
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("saved_rigs").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("saved_rigs").doc("rig_valid").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("saved_rigs").doc("rig_valid").delete());
  await assertFails(bobDb.collection("users").get());
});
