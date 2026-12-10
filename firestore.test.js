const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ADMIN_UID = "admin_user_1";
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

function adminContext() {
  return testEnv.authenticatedContext(ADMIN_UID, {
    email: "alolhanlover@gmail.com",
    email_verified: true,
  });
}

function spoofedAdminContext() {
  return testEnv.authenticatedContext("spoof_1", {
    email: "alolhanlover@gmail.com",
    email_verified: false,
  });
}

test("Unauthenticated users are denied everywhere", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauth.collection("products").where("active", "==", true).get());
  await assertFails(unauth.collection("categories").where("active", "==", true).get());
  await assertFails(unauth.collection("orders").where("userId", "==", ALICE_UID).get());
  await assertFails(unauth.collection("users").doc(ALICE_UID).get());
});

test("Admin can manage categories, products, banners, and store settings; non-admin cannot", async () => {
  const adminDb = adminContext().firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const spoofDb = spoofedAdminContext().firestore();
  const now = new Date(Date.now() - 2000);

  const catPayload = {
    nameAr: "العطور الرجالية",
    nameEn: "Men Perfumes",
    iconKey: "perfume_men",
    imageKey: "banner_perfumes",
    sortOrder: 1,
    active: true,
    createdAt: now,
    updatedAt: now,
  };

  await assertFails(aliceDb.collection("categories").doc("cat_men").set(catPayload));
  await assertFails(spoofDb.collection("categories").doc("cat_men").set(catPayload));
  await assertSucceeds(adminDb.collection("categories").doc("cat_men").set(catPayload));

  const prodPayload = {
    nameAr: "عود ملكي فاخر",
    nameEn: "Royal Oud",
    brand: "AMEEN ALDABAI",
    descriptionAr: "عطر شرقي فاخر بعبق العود والعنبر",
    categoryId: "cat_men",
    priceSar: 320.0,
    oldPriceSar: 400.0,
    discountPercent: 20,
    stock: 15,
    rating: 4.8,
    reviewCount: 42,
    soldCount: 120,
    colors: ["ذهبي", "أسود"],
    sizes: ["100 مل", "50 مل"],
    imageKey: "banner_perfumes",
    featured: true,
    newArrival: true,
    bestSeller: true,
    trending: true,
    active: true,
    createdAt: now,
    updatedAt: now,
  };

  await assertFails(aliceDb.collection("products").doc("prod_1").set(prodPayload));
  await assertSucceeds(adminDb.collection("products").doc("prod_1").set(prodPayload));

  // Customer filtered query succeeds; unfiltered query fails
  await assertSucceeds(aliceDb.collection("products").where("active", "==", true).get());
  await assertFails(aliceDb.collection("products").get());

  // Customer cannot change price, but can decrement stock on checkout
  await assertFails(
    aliceDb.collection("products").doc("prod_1").update({
      priceSar: 1.0,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertSucceeds(
    aliceDb.collection("products").doc("prod_1").update({
      stock: 13,
      soldCount: 122,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("User profile, addresses, cart, and favorites are strictly owner-isolated", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      fullName: "أحمد محمد",
      email: "ahmed@example.com",
      phone: "+966500000001",
      preferredCurrency: "SAR",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      fullName: "Hacker",
      email: "a@b.com",
      phone: "123456",
      preferredCurrency: "SAR",
      isAdmin: true,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Address CRUD
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("addresses").doc("addr_1").set({
      label: "المنزل",
      city: "الرياض",
      district: "العليا",
      street: "شارع التحلية",
      phone: "+966500000001",
      notes: "بجوار البوابة",
      defaultAddress: true,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("addresses").get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("addresses").get()
  );

  // Cart CRUD
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("cart").doc("cart_1").set({
      productId: "prod_1",
      productNameAr: "عود ملكي فاخر",
      imageKey: "banner_perfumes",
      unitPriceSar: 320.0,
      selectedColor: "ذهبي",
      selectedSize: "100 مل",
      quantity: 2,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("cart").doc("cart_1").update({
      quantity: 3,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("cart").get()
  );

  // Favorites
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("favorites").doc("prod_1").set({
      productId: "prod_1",
      createdAt: now,
    })
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("favorites").get()
  );
});

test("Orders enforce ownership, initial pending status, and admin status transitions", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const adminDb = adminContext().firestore();
  const now = new Date(Date.now() - 2000);

  const orderPayload = {
    orderNumber: "AD-2026-1001",
    userId: ALICE_UID,
    customerName: "أحمد محمد",
    customerPhone: "+966500000001",
    city: "الرياض",
    district: "العليا",
    street: "شارع التحلية",
    currency: "SAR",
    exchangeRate: 1.0,
    subtotalSar: 400.0,
    discountSar: 80.0,
    totalSar: 320.0,
    paymentMethod: "COD",
    status: "pending",
    items: [
      {
        productId: "prod_1",
        productNameAr: "عود ملكي فاخر",
        quantity: 1,
        unitPriceSar: 320.0,
        selectedColor: "ذهبي",
        selectedSize: "100 مل",
      },
    ],
    notes: "",
    createdAt: now,
    updatedAt: now,
  };

  // Cannot forge delivered status on create
  await assertFails(
    aliceDb.collection("orders").doc("ord_bad").set({ ...orderPayload, status: "delivered" })
  );
  await assertSucceeds(aliceDb.collection("orders").doc("ord_1").set(orderPayload));

  // Query alignment
  await assertSucceeds(aliceDb.collection("orders").where("userId", "==", ALICE_UID).get());
  await assertFails(aliceDb.collection("orders").get());
  await assertFails(bobDb.collection("orders").doc("ord_1").get());

  // Customer cannot set own order to delivered, only Admin can
  await assertFails(
    aliceDb.collection("orders").doc("ord_1").update({
      status: "delivered",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertSucceeds(
    adminDb.collection("orders").doc("ord_1").update({
      status: "shipped",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Suppliers are strictly admin-only and non-admins cannot access or modify them", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const adminDb = adminContext().firestore();
  const now = new Date(Date.now() - 2000);

  const supplierPayload = {
    name: "شركة النخبة للعطور",
    company: "دار العود الدولية",
    phone: "+966550001122",
    email: "supply@example.com",
    city: "الرياض",
    categorySpecialization: "العطور الرجالية والنسائية",
    balanceSar: 4500.0,
    notes: "مورد معتمد",
    active: true,
    createdAt: now,
    updatedAt: now,
  };

  await assertFails(aliceDb.collection("suppliers").doc("sup_1").set(supplierPayload));
  await assertSucceeds(adminDb.collection("suppliers").doc("sup_1").set(supplierPayload));
  await assertFails(aliceDb.collection("suppliers").get());
  await assertFails(aliceDb.collection("suppliers").doc("sup_1").get());
  await assertSucceeds(adminDb.collection("suppliers").get());
});

test("Invoices enforce sales ownership, block customer purchase invoices, and isolate admin updates", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const adminDb = adminContext().firestore();
  const now = new Date(Date.now() - 2000);

  const salesInvoice = {
    invoiceNumber: "INV-S-261208-1001",
    invoiceType: "SALES",
    orderId: "ord_1",
    supplierId: "",
    userId: ALICE_UID,
    partyName: "أحمد محمد",
    partyPhone: "+966500000001",
    currency: "YER",
    exchangeRate: 142.0,
    subtotalSar: 400.0,
    discountSar: 80.0,
    totalSar: 320.0,
    paymentMethod: "COD",
    paymentStatus: "UNPAID",
    items: [
      {
        productId: "prod_1",
        productNameAr: "عود ملكي فاخر",
        quantity: 1,
        unitPriceSar: 320.0,
        selectedColor: "ذهبي",
        selectedSize: "100 مل",
      },
    ],
    notes: "",
    createdAt: now,
    updatedAt: now,
  };

  // Customer can create their own SALES invoice tied to an order (UNPAID for COD)
  await assertSucceeds(aliceDb.collection("invoices").doc("inv_s_1").set(salesInvoice));

  // Customer cannot forge PAID status on COD or create PURCHASE invoice
  await assertFails(
    aliceDb.collection("invoices").doc("inv_s_bad").set({ ...salesInvoice, paymentStatus: "PAID" })
  );
  await assertFails(
    aliceDb.collection("invoices").doc("inv_p_bad").set({
      ...salesInvoice,
      invoiceType: "PURCHASE",
      orderId: "",
      supplierId: "sup_1",
    })
  );

  // Scoped query works for owner; unfiltered or cross-user read fails
  await assertSucceeds(
    aliceDb.collection("invoices")
      .where("userId", "==", ALICE_UID)
      .where("invoiceType", "==", "SALES")
      .get()
  );
  await assertFails(aliceDb.collection("invoices").get());
  await assertFails(bobDb.collection("invoices").doc("inv_s_1").get());
  await assertFails(
    bobDb.collection("invoices")
      .where("userId", "==", ALICE_UID)
      .where("invoiceType", "==", "SALES")
      .get()
  );

  // Admin can create PURCHASE invoice and update paymentStatus
  await assertSucceeds(
    adminDb.collection("invoices").doc("inv_p_1").set({
      ...salesInvoice,
      invoiceNumber: "INV-P-261208-2001",
      invoiceType: "PURCHASE",
      orderId: "",
      supplierId: "sup_1",
      userId: ADMIN_UID,
      partyName: "شركة النخبة للعطور",
      currency: "SAR",
      exchangeRate: 1.0,
      paymentMethod: "TRANSFER",
      paymentStatus: "PAID",
    })
  );
  await assertSucceeds(
    adminDb.collection("invoices").doc("inv_s_1").update({
      paymentStatus: "PAID",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    aliceDb.collection("invoices").doc("inv_s_1").update({
      paymentStatus: "PAID",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});
