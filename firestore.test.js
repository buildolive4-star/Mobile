import { test, before, after, beforeEach } from "node:test";
import assert from "node:assert/strict";
import crypto from "node:crypto";
import fs from "node:fs";
import { createRequire } from "node:module";

const require = createRequire("/usr/local/lib/node_modules/@firebase/rules-unit-testing/package.json");
const {
  initializeTestEnvironment,
  assertSucceeds,
  assertFails,
} = require("@firebase/rules-unit-testing");
const {
  doc,
  getDoc,
  getDocs,
  setDoc,
  updateDoc,
  deleteDoc,
  collection,
  query,
  where,
  Timestamp,
} = require("firebase/firestore");

const PROJECT_ID = "gen-lang-client-0723952664";
const DATABASE_ID = "ai-studio-android-fixora-534d5f99-194b-4889-87ec-2954a89caf14";
const ADMIN_EMAIL = "buildolive4@gmail.com";

let testEnv;

function sha256Invite(name, password) {
  return crypto
    .createHash("sha256")
    .update(`${name.trim().toLowerCase()}|${password.trim()}`)
    .digest("hex");
}

function dbForUser(uid, extra = {}) {
  return testEnv.authenticatedContext(uid, extra).firestore(DATABASE_ID);
}

function dbForAdmin() {
  return testEnv
    .authenticatedContext("admin_uid_1", {
      email: ADMIN_EMAIL,
      email_verified: true,
    })
    .firestore(DATABASE_ID);
}

function dbUnauth() {
  return testEnv.unauthenticatedContext().firestore(DATABASE_ID);
}

function sampleBooking(userId, status = "PENDING", extra = {}) {
  const now = Timestamp.now();
  return {
    userId,
    serviceId: "srv_screen",
    serviceName: "Screen Replacement",
    serviceKind: "SCREEN",
    laptopName: "MacBook Air M3",
    brandName: "Apple",
    technicianId: "tech_rohan",
    price: 4499,
    discount: 500,
    status,
    statusLabel: "New Request • Sent to Admin",
    etaText: "ETA 25 min",
    progress: 0.2,
    scheduledLabel: "Today • 11:30 AM",
    paymentLabel: "Paid via UPI",
    destX: 0.7,
    destY: 0.25,
    destLat: 12.97,
    destLng: 77.64,
    addressArea: "Indiranagar",
    addressText: "100ft Rd, Indiranagar",
    problemNote: "Flickering hinge display",
    issueImageUrls: ["https://i.ibb.co/demo/issue1.jpg"],
    milestonesJson: "[]",
    createdAt: now,
    updatedAt: now,
    ...extra,
  };
}

function sampleTechnician() {
  return {
    name: "Rohan Deshmukh",
    title: "Senior MacBook Specialist",
    experienceYears: 7,
    rating: 4.97,
    completedRepairs: 3420,
    available: true,
    distanceText: "1.8 km • ETA 18 min",
    baseCharge: 199,
    phone: "+91 9876543210",
    imageUrl: "https://i.ibb.co/demo/tech.jpg",
    skills: ["MacBook", "Screen"],
    mapX: 0.56,
    mapY: 0.34,
    lat: 12.9719,
    lng: 77.6412,
    areaName: "Indiranagar 100ft Rd",
    updatedAt: Timestamp.now(),
  };
}

before(async () => {
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules: fs.readFileSync("firestore.rules", "utf8"),
      host: "127.0.0.1",
      port: 8085,
    },
  });
});

beforeEach(async () => {
  await testEnv.clearFirestore();
});

after(async () => {
  await testEnv.cleanup();
});

test("Unauthenticated users are denied everywhere", async () => {
  const db = dbUnauth();
  await assertFails(getDoc(doc(db, "bookings", "FXL-1")));
  await assertFails(getDocs(collection(db, "technicians")));
  await assertFails(setDoc(doc(db, "bookings", "FXL-1"), sampleBooking("u1")));
});

test("Customer can create, list own bookings, cancel own booking, but cannot spoof admin status or read others", async () => {
  const u1Db = dbForUser("user_1", { email: "user1@gmail.com", email_verified: true });
  const u2Db = dbForUser("user_2", { email: "user2@gmail.com", email_verified: true });

  await assertSucceeds(setDoc(doc(u1Db, "bookings", "FXL-101"), sampleBooking("user_1", "PENDING")));
  await assertFails(setDoc(doc(u1Db, "bookings", "FXL-102"), sampleBooking("user_1", "ACTIVE")));

  await assertFails(getDoc(doc(u2Db, "bookings", "FXL-101")));
  await assertFails(getDocs(collection(u2Db, "bookings")));

  const ownSnap = await assertSucceeds(
    getDocs(query(collection(u1Db, "bookings"), where("userId", "==", "user_1")))
  );
  assert.equal(ownSnap.size, 1);

  await assertFails(
    updateDoc(doc(u1Db, "bookings", "FXL-101"), { price: 1, updatedAt: Timestamp.now() })
  );

  await assertSucceeds(
    updateDoc(doc(u1Db, "bookings", "FXL-101"), {
      status: "CANCELLED",
      statusLabel: "Cancelled by User",
      etaText: "Refunded",
      progress: 0,
      updatedAt: Timestamp.now(),
    })
  );
});

test("Super Admin manages full catalog (services, brands, models, offers) and rejects invalid ImgBB URLs", async () => {
  const u1Db = dbForUser("user_1", { email: "user1@gmail.com", email_verified: true });
  const adminDb = dbForAdmin();
  const fakeAdminDb = dbForUser("fake_admin", { email: ADMIN_EMAIL, email_verified: false });

  await assertSucceeds(setDoc(doc(u1Db, "bookings", "FXL-201"), sampleBooking("user_1", "PENDING")));

  await assertFails(getDocs(collection(fakeAdminDb, "bookings")));
  await assertFails(setDoc(doc(fakeAdminDb, "technicians", "tech_rohan"), sampleTechnician()));

  const allSnap = await assertSucceeds(getDocs(collection(adminDb, "bookings")));
  assert.equal(allSnap.size, 1);

  await assertSucceeds(setDoc(doc(adminDb, "technicians", "tech_rohan"), sampleTechnician()));

  // Valid Brand & Model with ImgBB HTTPS URL
  await assertSucceeds(
    setDoc(doc(adminDb, "catalog_brands", "brand_apple"), {
      name: "Apple",
      monogram: "AP",
      popularModelsText: "MacBook Pro, Air",
      imageUrl: "https://i.ibb.co/demo/apple.png",
      accentIndex: 0,
      updatedAt: Timestamp.now(),
    })
  );

  await assertSucceeds(
    setDoc(doc(adminDb, "catalog_models", "model_m3"), {
      brandId: "brand_apple",
      brandName: "Apple",
      name: "MacBook Air M3",
      processor: "Apple M3",
      ram: "16GB",
      storage: "512GB SSD",
      screenSize: "13.6\"",
      startingRepairPrice: 2499,
      imageUrl: "https://i.ibb.co/demo/m3.png",
      glbUrl: "https://modelviewer.dev/shared-assets/models/Astronaut.glb",
      isPopular: true,
      updatedAt: Timestamp.now(),
    })
  );

  // Reject unsafe javascript: URL
  await assertFails(
    setDoc(doc(adminDb, "catalog_brands", "brand_bad"), {
      name: "BadBrand",
      monogram: "BB",
      popularModelsText: "None",
      imageUrl: "javascript:alert(1)",
      accentIndex: 1,
      updatedAt: Timestamp.now(),
    })
  );

  // Service with ImgBB image
  await assertSucceeds(
    setDoc(doc(adminDb, "catalog_services", "srv_screen"), {
      name: "Screen Replacement",
      category: "Display",
      kind: "SCREEN",
      shortDesc: "OLED & Retina replacement",
      price: 3499,
      originalPrice: 4999,
      duration: "45 min",
      warrantyLabel: "180 Days Warranty",
      imageUrl: "https://i.ibb.co/demo/screen.jpg",
      isPopular: true,
      isRecommended: true,
      enabled: true,
      updatedAt: Timestamp.now(),
    })
  );

  await assertSucceeds(getDocs(collection(u1Db, "catalog_brands")));
  await assertSucceeds(getDocs(collection(u1Db, "catalog_models")));
  await assertFails(deleteDoc(doc(u1Db, "catalog_models", "model_m3")));
});

test("Co-Admin Name + Password invite claim, full admin access, and Super Admin revocation", async () => {
  const superAdminDb = dbForAdmin();
  const u1Db = dbForUser("user_1", { email: "user1@gmail.com", email_verified: true });
  const coAdminDb = dbForUser("co_uid_1", { email: "partner@gmail.com", email_verified: true });
  const outsiderDb = dbForUser("outsider_1", { email: "outsider@gmail.com", email_verified: true });

  await assertSucceeds(setDoc(doc(u1Db, "bookings", "FXL-301"), sampleBooking("user_1", "PENDING")));

  const validHash = sha256Invite("Rohan Partner", "Aru@2026");
  const wrongHash = sha256Invite("Rohan Partner", "WrongPass");
  const now = Timestamp.now();

  // Outsider cannot read or create co_admin_invites
  await assertFails(getDocs(collection(outsiderDb, "co_admin_invites")));
  await assertFails(
    setDoc(doc(outsiderDb, "co_admin_invites", wrongHash), {
      inviteHash: wrongHash,
      displayName: "Rogue",
      active: true,
      createdByEmail: ADMIN_EMAIL,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Super Admin creates valid Co-Admin invite hash
  await assertSucceeds(
    setDoc(doc(superAdminDb, "co_admin_invites", validHash), {
      inviteHash: validHash,
      displayName: "Rohan Partner",
      active: true,
      createdByEmail: ADMIN_EMAIL,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Outsider with wrong hash cannot claim /admins/{uid}
  await assertFails(
    setDoc(doc(outsiderDb, "admins", "outsider_1"), {
      uid: "outsider_1",
      email: "outsider@gmail.com",
      displayName: "Outsider",
      role: "CO_ADMIN",
      inviteHash: wrongHash,
      active: true,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Valid Co-Admin claims /admins/co_uid_1 using Name+Password SHA-256 hash
  await assertSucceeds(
    setDoc(doc(coAdminDb, "admins", "co_uid_1"), {
      uid: "co_uid_1",
      email: "partner@gmail.com",
      displayName: "Rohan Partner",
      role: "CO_ADMIN",
      inviteHash: validHash,
      active: true,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Co-Admin can list all bookings, advance orders, and add catalog services
  const allSnap = await assertSucceeds(getDocs(collection(coAdminDb, "bookings")));
  assert.equal(allSnap.size, 1);

  await assertSucceeds(
    updateDoc(doc(coAdminDb, "bookings", "FXL-301"), {
      status: "ACTIVE",
      statusLabel: "Engineer Dispatched",
      etaText: "20 min left",
      progress: 0.5,
      updatedAt: Timestamp.now(),
    })
  );

  await assertSucceeds(
    setDoc(doc(coAdminDb, "catalog_services", "srv_battery"), {
      name: "Battery Swap",
      price: 2999,
      enabled: true,
      updatedAt: Timestamp.now(),
    })
  );

  // Co-Admin CANNOT list invites or create other admins
  await assertFails(getDocs(collection(coAdminDb, "co_admin_invites")));
  await assertFails(getDocs(collection(coAdminDb, "admins")));

  // Super Admin revokes Co-Admin access
  await assertSucceeds(
    updateDoc(doc(superAdminDb, "admins", "co_uid_1"), {
      active: false,
      updatedAt: Timestamp.now(),
    })
  );

  // Revoked Co-Admin is immediately blocked
  await assertFails(getDocs(collection(coAdminDb, "bookings")));
  await assertFails(
    setDoc(doc(coAdminDb, "catalog_services", "srv_hack"), {
      name: "Hack",
      price: 199,
      enabled: true,
      updatedAt: Timestamp.now(),
    })
  );
});

test("Support messages & complaints enforce user/admin isolation and role correctness", async () => {
  const u1Db = dbForUser("user_1", { email: "user1@gmail.com", email_verified: true });
  const u2Db = dbForUser("user_2", { email: "user2@gmail.com", email_verified: true });
  const adminDb = dbForAdmin();
  const now = Timestamp.now();

  await assertSucceeds(
    setDoc(doc(u1Db, "support_messages", "msg_1"), {
      userId: "user_1",
      senderRole: "USER",
      text: "Need battery check",
      fromUser: true,
      timeLabel: "Now",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertFails(
    setDoc(doc(u1Db, "support_messages", "msg_spoof"), {
      userId: "user_1",
      senderRole: "ADMIN",
      text: "Fake refund",
      fromUser: false,
      timeLabel: "Now",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    setDoc(doc(adminDb, "support_messages", "msg_2"), {
      userId: "user_1",
      senderRole: "ADMIN",
      text: "Technician assigned!",
      fromUser: false,
      timeLabel: "Now",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertFails(getDocs(query(collection(u2Db, "support_messages"), where("userId", "==", "user_1"))));

  await assertSucceeds(
    setDoc(doc(u1Db, "support_complaints", "CMP-100"), {
      userId: "user_1",
      subject: "Trackpad loose",
      status: "Open • Assigned",
      updatedAgo: "Just now",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(
    updateDoc(doc(u1Db, "support_complaints", "CMP-100"), { status: "Resolved", updatedAt: Timestamp.now() })
  );
  await assertSucceeds(
    updateDoc(doc(adminDb, "support_complaints", "CMP-100"), {
      status: "Resolved by Admin",
      updatedAgo: "Just now",
      updatedAt: Timestamp.now(),
    })
  );
});

test("Storefront settings allow signed-in reads and restrict writes to active admins", async () => {
  const u1Db = dbForUser("user_1", { email: "user1@gmail.com", email_verified: true });
  const adminDb = dbForAdmin();
  const payload = {
    storeName: "ARU Laptop Care",
    tagline: "Doorstep Repair Experts",
    supportPhone: "+919800001111",
    whatsappNumber: "919800001111",
    serviceAreas: ["Jaipur", "Delhi"],
    updatedAt: Timestamp.now(),
  };

  await assertFails(setDoc(doc(u1Db, "app_settings", "storefront"), payload));
  await assertSucceeds(setDoc(doc(adminDb, "app_settings", "storefront"), payload));
  await assertFails(setDoc(doc(adminDb, "app_settings", "other_doc"), payload));

  const snap = await assertSucceeds(getDoc(doc(u1Db, "app_settings", "storefront")));
  assert.equal(snap.data().storeName, "ARU Laptop Care");
  await assertFails(deleteDoc(doc(adminDb, "app_settings", "storefront")));
});

