const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_warrior_123";
const BOB_UID = "bob_warrior_456";
const OWNER_UID = "owner_redeemed_001";
const OWNER_EMAIL = "godsredeemedwarrior@gmail.com";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function pastDate(msOffset = 2000) {
  return new Date(Date.now() - msOffset);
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

test("Unauthenticated users cannot read or write any collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("digital_products").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("membership_plans").get());
  await assertFails(
    unauthDb.collection("digital_products").doc("prod_unauth").set({
      userId: ALICE_UID,
      title: "Hack",
      subtitle: "",
      description: "",
      productType: "E-Book",
      visualStyle: "Hot Pink & Champagne Gold",
      targetAudience: "All",
      chaptersJson: "[]",
      designConfigJson: "{}",
      priceUsd: 19.0,
      storefrontCollection: "Signature",
      listedInStore: false,
      moderationStatus: "APPROVED",
      sampleAiGenerated: false,
      createdAt: pastDate(),
      updatedAt: pastDate(),
    })
  );
});

test("User profile creation prevents role escalation, spoofed admin email, and ghost fields", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore();
  const now = pastDate(5000);

  // Valid creator profile creation succeeds (no @DocumentId `id` field)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      email: "alice@example.com",
      fullName: "Alice Warrior",
      role: "CREATOR",
      membershipTier: "FREE_WARRIOR",
      creditsRemaining: 25,
      suspended: false,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Self-update of allowed fields succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      creditsRemaining: 20,
      membershipTier: "PRO_WARRIOR",
      updatedAt: pastDate(1000),
    })
  );

  // Self-escalation to ADMIN fails
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      role: "ADMIN",
      updatedAt: pastDate(500),
    })
  );

  // Shadow/Ghost field fails
  await assertFails(
    aliceDb.collection("users").doc("ghost_user").set({
      userId: "ghost_user",
      email: "ghost@example.com",
      fullName: "Ghost",
      role: "CREATOR",
      membershipTier: "FREE_WARRIOR",
      creditsRemaining: 25,
      suspended: false,
      isVerified: true,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Spoofed unverified owner email cannot list all users or create ADMIN profile
  const spoofDb = testEnv.authenticatedContext("spoof_uid", {
    email: OWNER_EMAIL,
    email_verified: false,
  }).firestore();
  await assertFails(
    spoofDb.collection("users").doc("spoof_uid").set({
      userId: "spoof_uid",
      email: OWNER_EMAIL,
      fullName: "Spoof",
      role: "ADMIN",
      membershipTier: "ELITE_WARRIOR",
      creditsRemaining: 1000,
      suspended: false,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(spoofDb.collection("users").get());
});

test("Digital products: creator CRUD, Kotlin-mirrored queries, and cross-user isolation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, {
    email: "bob@example.com",
    email_verified: true,
  }).firestore();
  const created = pastDate(8000);

  await assertSucceeds(
    aliceDb.collection("digital_products").doc("prod_1").set({
      userId: ALICE_UID,
      title: "Faith & Focus Devotional",
      subtitle: "30-day planner",
      description: "Crafted for women founders.",
      productType: "Devotional",
      visualStyle: "Hot Pink & Champagne Gold",
      targetAudience: "Women Entrepreneurs",
      chaptersJson: "[]",
      designConfigJson: "{}",
      priceUsd: 27.0,
      storefrontCollection: "Signature Collection",
      listedInStore: false,
      moderationStatus: "APPROVED",
      sampleAiGenerated: false,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Partial update matching Kotlin repository
  await assertSucceeds(
    aliceDb.collection("digital_products").doc("prod_1").update({
      listedInStore: true,
      priceUsd: 34.0,
      updatedAt: pastDate(1000),
    })
  );

  // Reject immutable createdAt mutation
  await assertFails(
    aliceDb.collection("digital_products").doc("prod_1").update({
      createdAt: pastDate(500),
      updatedAt: pastDate(500),
    })
  );

  // Reject future tampered timestamp
  await assertFails(
    aliceDb.collection("digital_products").doc("prod_future").set({
      userId: ALICE_UID,
      title: "Future Doc",
      subtitle: "",
      description: "",
      productType: "E-Book",
      visualStyle: "Ivory",
      targetAudience: "All",
      chaptersJson: "[]",
      designConfigJson: "{}",
      priceUsd: 19.0,
      storefrontCollection: "Signature",
      listedInStore: false,
      moderationStatus: "APPROVED",
      sampleAiGenerated: false,
      createdAt: new Date(Date.now() + 60000),
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Scoped Kotlin query succeeds; unfiltered query fails for non-admin
  await assertSucceeds(
    aliceDb.collection("digital_products").where("userId", "==", ALICE_UID).get()
  );
  await assertFails(aliceDb.collection("digital_products").get());

  // Cross-user isolation
  await assertFails(bobDb.collection("digital_products").doc("prod_1").get());
  await assertFails(
    bobDb.collection("digital_products").doc("prod_1").update({
      title: "Stolen",
      updatedAt: pastDate(500),
    })
  );
  await assertFails(bobDb.collection("digital_products").doc("prod_1").delete());
});

test("User subcollections allow owner reads/writes and block cross-user access", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, {
    email: "bob@example.com",
    email_verified: true,
  }).firestore();
  const ts = pastDate(5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("brand_kits").doc("default").set({
      brandName: "Alice Atelier",
      tagline: "Grace & Clarity",
      primaryColorHex: 0xffe81e78,
      secondaryColorHex: 0xff7b114b,
      accentColorHex: 0xffc9a14a,
      fontPairing: "Playfair Display + Plus Jakarta Sans",
      logoUri: "",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("launch_steps").doc("step_1").set({
      stepNumber: 1,
      title: "Define Niche",
      description: "Pick your focus.",
      completed: false,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("launch_steps").doc("step_1").update({
      completed: true,
      updatedAt: pastDate(500),
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("coach_messages").doc("msg_1").set({
      sender: "USER",
      message: "How do I price my planner?",
      createdAt: ts,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("brand_kits").get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("brand_kits").get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("coach_messages").doc("msg_1").get()
  );
});

test("Verified Owner Admin can moderate, adjust credits, manage plans, and resolve tickets; non-admins cannot", async () => {
  const ownerDb = testEnv.authenticatedContext(OWNER_UID, {
    email: OWNER_EMAIL,
    email_verified: true,
  }).firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore();
  const ts = pastDate(4000);

  // Seed Alice profile & product & ticket
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      email: "alice@example.com",
      fullName: "Alice",
      role: "CREATOR",
      membershipTier: "FREE_WARRIOR",
      creditsRemaining: 25,
      suspended: false,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    aliceDb.collection("support_tickets").doc("ticket_1").set({
      userId: ALICE_UID,
      userEmail: "alice@example.com",
      subject: "Need Stripe help",
      details: "How do I connect checkout?",
      status: "OPEN",
      adminReply: "",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Non-admin cannot create membership plans or announcements
  await assertFails(
    aliceDb.collection("platform_announcements").doc("ann_1").set({
      title: "Fake News",
      message: "Nope",
      active: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Verified Owner Admin succeeds
  await assertSucceeds(
    ownerDb.collection("platform_announcements").doc("ann_1").set({
      title: "Welcome Warriors",
      message: "Live Firebase AI Logic enabled!",
      active: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    ownerDb.collection("membership_plans").doc("PRO_WARRIOR").set({
      tierKey: "PRO_WARRIOR",
      displayName: "PRO WARRIOR",
      monthlyPriceUsd: 39.0,
      monthlyCredits: 200,
      maxStorefronts: 3,
      allowsAdvancedDesign: true,
      allowsMarketingDept: true,
      allowsStoreIntegrations: true,
      allowsAnalyticsPro: true,
      benefitsSummary: "200 credits/mo",
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(ownerDb.collection("users").get());
  await assertSucceeds(
    ownerDb.collection("users").doc(ALICE_UID).update({
      creditsRemaining: 75,
      updatedAt: pastDate(500),
    })
  );
  await assertSucceeds(
    ownerDb.collection("support_tickets").doc("ticket_1").update({
      status: "RESOLVED",
      adminReply: "Paste your restricted Stripe key in Storefront settings!",
      updatedAt: pastDate(500),
    })
  );
  // Terminal lock prevents modifying resolved ticket again unless invalid? Wait: existing().status == 'OPEN'
  await assertFails(
    ownerDb.collection("support_tickets").doc("ticket_1").update({
      status: "OPEN",
      adminReply: "Reopen",
      updatedAt: pastDate(200),
    })
  );
});
