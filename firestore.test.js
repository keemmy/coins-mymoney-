const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_google_uid_1";
const BOB_UID = "bob_google_uid_2";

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

test("Unauthenticated user cannot read or write profiles, transactions, or plans", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("transactions").get()
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("plans").get()
  );
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("transactions")
      .doc("tx_1")
      .set({
        userId: ALICE_UID,
        type: "income",
        category: "เงินเดือน",
        note: "Salary",
        amount: 25000,
        dateStr: "2026-12-07",
        createdAt: new Date(Date.now() - 1000),
        updatedAt: new Date(Date.now() - 1000),
      })
  );
});

test("Authenticated user can create and update their own profile without PII leaks to others", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      email: "alice@gmail.com",
      displayName: "Alice",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Partial update on profile succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      displayName: "Alice Updated",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Bob cannot read or modify Alice's profile
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      displayName: "Hacked",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // List query on /users must fail
  await assertFails(aliceDb.collection("users").get());
});

test("Authenticated owner can create, list, and delete transactions; extra id field and invalid bounds rejected", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const txCol = aliceDb.collection("users").doc(ALICE_UID).collection("transactions");
  const now = new Date(Date.now() - 2000);

  // Valid transaction create (matches Kotlin MoneyRepository payload)
  await assertSucceeds(
    txCol.doc("tx_001").set({
      userId: ALICE_UID,
      type: "expense",
      category: "ค่าอาหาร",
      note: "ข้าวกลางวัน",
      amount: 120.5,
      dateStr: "2026-12-07",
      createdAt: now,
      updatedAt: now,
    })
  );

  // List own transactions succeeds (even when empty or populated)
  await assertSucceeds(txCol.get());

  // Reject payload containing @DocumentId 'id' field
  await assertFails(
    txCol.doc("tx_002").set({
      id: "tx_002",
      userId: ALICE_UID,
      type: "income",
      category: "เงินเดือน",
      note: "Salary",
      amount: 1000,
      dateStr: "2026-12-07",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Reject negative or zero amount
  await assertFails(
    txCol.doc("tx_003").set({
      userId: ALICE_UID,
      type: "expense",
      category: "ค่าอาหาร",
      note: "Zero",
      amount: 0,
      dateStr: "2026-12-07",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Reject future tampered timestamp
  await assertFails(
    txCol.doc("tx_004").set({
      userId: ALICE_UID,
      type: "expense",
      category: "ค่าอาหาร",
      note: "Future",
      amount: 50,
      dateStr: "2026-12-07",
      createdAt: new Date(Date.now() + 60000),
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Delete own transaction succeeds
  await assertSucceeds(txCol.doc("tx_001").delete());
});

test("Authenticated owner can create, list, toggle completed, and delete plans", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const planCol = aliceDb.collection("users").doc(ALICE_UID).collection("plans");
  const now = new Date(Date.now() - 5000);

  await assertSucceeds(
    planCol.doc("plan_001").set({
      userId: ALICE_UID,
      dateStr: "2026-12-15",
      title: "ออมเงินซื้อโทรศัพท์",
      amount: 5000,
      completed: false,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Empty & populated list works
  await assertSucceeds(planCol.get());

  // Partial toggle update works
  await assertSucceeds(
    planCol.doc("plan_001").update({
      completed: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Immutable createdAt mutation fails
  await assertFails(
    planCol.doc("plan_001").update({
      createdAt: new Date(Date.now() - 200),
      updatedAt: new Date(Date.now() - 200),
    })
  );

  // Ghost field fails
  await assertFails(
    planCol.doc("plan_002").set({
      userId: ALICE_UID,
      dateStr: "2026-12-15",
      title: "Ghost",
      amount: 100,
      completed: false,
      isAdmin: true,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(planCol.doc("plan_001").delete());
});

test("Cross-user isolation: Bob cannot read, list, create, update, or delete Alice's transactions or plans", async () => {
  const now = new Date(Date.now() - 5000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db
      .collection("users")
      .doc(ALICE_UID)
      .collection("transactions")
      .doc("alice_tx")
      .set({
        userId: ALICE_UID,
        type: "income",
        category: "เงินเดือน",
        note: "Alice Salary",
        amount: 30000,
        dateStr: "2026-12-07",
        createdAt: now,
        updatedAt: now,
      });
    await db
      .collection("users")
      .doc(ALICE_UID)
      .collection("plans")
      .doc("alice_plan")
      .set({
        userId: ALICE_UID,
        dateStr: "2026-12-20",
        title: "Alice Goal",
        amount: 1000,
        completed: false,
        createdAt: now,
        updatedAt: now,
      });
  });

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const aliceTxCol = bobDb.collection("users").doc(ALICE_UID).collection("transactions");
  const alicePlanCol = bobDb.collection("users").doc(ALICE_UID).collection("plans");

  await assertFails(aliceTxCol.get());
  await assertFails(aliceTxCol.doc("alice_tx").get());
  await assertFails(
    aliceTxCol.doc("alice_tx").update({ note: "Stolen", updatedAt: new Date(Date.now() - 500) })
  );
  await assertFails(aliceTxCol.doc("alice_tx").delete());
  await assertFails(
    aliceTxCol.doc("spoof_tx").set({
      userId: BOB_UID,
      type: "expense",
      category: "อื่นๆ",
      note: "Spoof",
      amount: 10,
      dateStr: "2026-12-07",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertFails(alicePlanCol.get());
  await assertFails(alicePlanCol.doc("alice_plan").get());
  await assertFails(
    alicePlanCol.doc("alice_plan").update({ completed: true, updatedAt: new Date(Date.now() - 500) })
  );
  await assertFails(alicePlanCol.doc("alice_plan").delete());
});
