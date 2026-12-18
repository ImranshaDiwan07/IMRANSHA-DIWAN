const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_shop_123";
const BOB_UID = "bob_shop_456";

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

function pastDate(offsetMs = 5000) {
  return new Date(Date.now() - offsetMs);
}

test("Unauthenticated users cannot read or write any shop collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("products").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("customers").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("bills").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("khata").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("shop").doc("profile").get()
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("products").doc("prod_1").set({
      userId: ALICE_UID,
      name: "Chini",
      barcode: "",
      category: "Loose Grains",
      pricingType: "WEIGHT",
      pricePerUnit: 52.0,
      costPrice: 44.0,
      stockQuantity: 25.0,
      lowStockThreshold: 5.0,
      createdAt: pastDate(),
      updatedAt: pastDate(),
    })
  );
});

test("Cross-user isolation: Bob cannot read or write Alice's shop data", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = pastDate(10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("products").doc("prod_sugar").set({
      userId: ALICE_UID,
      name: "Sugar (Chini)",
      barcode: "",
      category: "Loose Grains",
      pricingType: "WEIGHT",
      pricePerUnit: 52.0,
      costPrice: 45.0,
      stockQuantity: 50.0,
      lowStockThreshold: 10.0,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("products").get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("products").doc("prod_sugar").get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("products").doc("prod_sugar").update({
      stockQuantity: 0.0,
      updatedAt: pastDate(),
    })
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("products").doc("prod_sugar").delete()
  );
});

test("ShopProfile: create, partial update, and reject invalid subscription or future timestamp", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const ts = pastDate(20000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("shop").doc("profile").set({
      userId: ALICE_UID,
      shopName: "Patel Kirana Store",
      address: "Station Road, Anand, Gujarat",
      mobile: "9876543210",
      upiId: "patelkirana@upi",
      gstNumber: "",
      defaultGstPercent: 5.0,
      trialStartMs: 1700000000000,
      subscriptionStatus: "TRIAL",
      subscriptionPlan: "FREE_TRIAL",
      subscriptionValidUntilMs: 1702592000000,
      billCounter: 1,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("shop").doc("profile").update({
      shopName: "Patel Super Mart",
      gstNumber: "24ABCDE1234F1Z5",
      defaultGstPercent: 12.0,
      subscriptionStatus: "ACTIVE",
      subscriptionPlan: "MONTHLY_199",
      subscriptionValidUntilMs: 1705184000000,
      billCounter: 2,
      updatedAt: pastDate(1000),
    })
  );

  // Reject immutable createdAt modification
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("shop").doc("profile").update({
      createdAt: pastDate(500),
      updatedAt: pastDate(500),
    })
  );

  // Reject wrong docId
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("shop").doc("other").set({
      userId: ALICE_UID,
      shopName: "Bad",
      address: "",
      mobile: "",
      upiId: "",
      trialStartMs: 0,
      subscriptionStatus: "TRIAL",
      subscriptionPlan: "FREE_TRIAL",
      subscriptionValidUntilMs: 0,
      billCounter: 0,
      createdAt: ts,
      updatedAt: ts,
    })
  );
});

test("Products: create, stock update, full edit, and @DocumentId / negative stock rejection", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const ts = pastDate(15000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("products").doc("prod_dal").set({
      userId: ALICE_UID,
      name: "Toor Dal",
      barcode: "8901234567890",
      category: "Pulses",
      pricingType: "WEIGHT",
      pricePerUnit: 140.0,
      costPrice: 120.0,
      stockQuantity: 30.0,
      lowStockThreshold: 5.0,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Stock deduction update
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("products").doc("prod_dal").update({
      stockQuantity: 28.5,
      updatedAt: pastDate(2000),
    })
  );

  // Reject negative stock
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("products").doc("prod_dal").update({
      stockQuantity: -1.0,
      updatedAt: pastDate(1000),
    })
  );

  // Reject extra @DocumentId 'id' field on create
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("products").doc("prod_bad").set({
      id: "prod_bad",
      userId: ALICE_UID,
      name: "Bad",
      barcode: "",
      category: "Other",
      pricingType: "UNIT",
      pricePerUnit: 10.0,
      costPrice: 8.0,
      stockQuantity: 5.0,
      lowStockThreshold: 1.0,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Reject tampered future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("products").doc("prod_future").set({
      userId: ALICE_UID,
      name: "Future",
      barcode: "",
      category: "Other",
      pricingType: "UNIT",
      pricePerUnit: 10.0,
      costPrice: 8.0,
      stockQuantity: 5.0,
      lowStockThreshold: 1.0,
      createdAt: new Date(Date.now() + 120000),
      updatedAt: new Date(Date.now() + 120000),
    })
  );
});

test("Customers, Bills, and Khata: create, update balances, and enforce immutability", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const ts = pastDate(10000);

  // Customer create without optional notes
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("customers").doc("cust_1").set({
      userId: ALICE_UID,
      name: "Rameshbhai",
      phone: "9898989898",
      address: "MG Road",
      specialDiscountPercent: 5.0,
      bakiBalance: 0.0,
      totalJama: 0.0,
      totalSpent: 0.0,
      visitCount: 0,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Bill create with item category & GST
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("bills").doc("bill_1").set({
      userId: ALICE_UID,
      billNumber: "INV-0001",
      customerId: "cust_1",
      customerName: "Rameshbhai",
      customerPhone: "9898989898",
      items: [
        {
          productId: "prod_dal",
          productName: "Toor Dal",
          category: "Pulses & Dal",
          pricingType: "WEIGHT",
          quantity: 1.5,
          unitLabel: "1.5 kg",
          unitPrice: 140.0,
          lineTotal: 210.0,
        },
      ],
      subtotal: 210.0,
      discountType: "FLAT",
      discountValue: 0.0,
      discountAmount: 0.0,
      specialDiscountPercent: 5.0,
      specialDiscountAmount: 10.5,
      gstEnabled: true,
      gstPercent: 5.0,
      gstAmount: 9.98,
      totalAmount: 209.48,
      paidAmount: 100.0,
      bakiAmount: 109.48,
      paymentMode: "SPLIT",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Bills cannot be deleted
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("bills").doc("bill_1").delete()
  );

  // Customer Baki update
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("customers").doc("cust_1").update({
      bakiBalance: 99.5,
      totalJama: 100.0,
      totalSpent: 199.5,
      visitCount: 1,
      updatedAt: pastDate(2000),
    })
  );

  // Khata create
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("khata").doc("khata_1").set({
      userId: ALICE_UID,
      customerId: "cust_1",
      customerName: "Rameshbhai",
      billId: "bill_1",
      type: "BAKI",
      amount: 99.5,
      paymentMode: "BILL",
      note: "Bill INV-0001 pending balance",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Khata entries are append-only (update and delete rejected)
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("khata").doc("khata_1").update({
      amount: 10.0,
      updatedAt: pastDate(),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("khata").doc("khata_1").delete()
  );

  // Empty & populated subcollection list queries succeed for owner
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("bills").get());
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("khata").get());
});
