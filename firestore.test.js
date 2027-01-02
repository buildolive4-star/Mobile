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
    customerName: "Aarav",
    customerPhone: "+919999888877",
    customerLat: 12.97,
    customerLng: 77.64,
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
    paymentLabel: "Razorpay Ready • Pending",
    destX: 0.7,
    destY: 0.25,
    destLat: 12.97,
    destLng: 77.64,
    addressArea: "Indiranagar",
    addressText: "100ft Rd, Indiranagar",
    problemNote: "Flickering hinge display",
    issueImageUrls: ["https://i.ibb.co/demo/issue1.jpg"],
    isCustomProblem: false,
    selectedProblems: ["Broken Screen"],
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
  await assertFails(getDocs(collection(db, "home_banners")));
  await assertFails(getDocs(collection(db, "expert_applications")));
  await assertFails(setDoc(doc(db, "bookings", "FXL-1"), sampleBooking("u1")));
});

test("Customer can create, list own bookings, cancel own booking, and admin can read user profiles", async () => {
  const u1Db = dbForUser("user_1", { email: "user1@gmail.com", email_verified: true });
  const u2Db = dbForUser("user_2", { email: "user2@gmail.com", email_verified: true });
  const adminDb = dbForAdmin();
  const now = Timestamp.now();

  await assertSucceeds(setDoc(doc(u1Db, "users", "user_1"), {
    userId: "user_1",
    displayName: "Aarav",
    email: "user1@gmail.com",
    phone: "+919999888877",
    photoUrl: "https://lh3.googleusercontent.com/demo.jpg",
    loyaltyPoints: 0,
    primeActive: false,
    pushNotificationsEnabled: true,
    liveEtaAlertsEnabled: true,
    autoWarrantySyncEnabled: true,
    savedAddress: "Sector 14",
    cityName: "Jaipur",
    lat: 26.9124,
    lng: 75.7873,
    createdAt: now,
    updatedAt: now,
  }));
  await assertFails(getDoc(doc(u2Db, "users", "user_1")));
  await assertFails(getDocs(collection(u2Db, "users")));
  await assertSucceeds(getDoc(doc(adminDb, "users", "user_1")));
  await assertSucceeds(getDocs(collection(adminDb, "users")));

  await assertSucceeds(setDoc(doc(u1Db, "bookings", "FXL-101"), sampleBooking("user_1", "PENDING")));
  await assertFails(setDoc(doc(u1Db, "bookings", "FXL-102"), sampleBooking("user_1", "ACTIVE")));
  await assertFails(getDoc(doc(u2Db, "bookings", "FXL-101")));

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

test("Co-Admin granular permissions and service area enforcement", async () => {
  const superAdminDb = dbForAdmin();
  const coAdminDb = dbForUser("co_uid_1", { email: "partner@gmail.com", email_verified: true });
  const now = Timestamp.now();
  const validHash = sha256Invite("Rohan Partner", "Aru@2026");

  await assertSucceeds(setDoc(doc(superAdminDb, "co_admin_invites", validHash), {
    inviteHash: validHash,
    displayName: "Rohan Partner",
    active: true,
    createdByEmail: ADMIN_EMAIL,
    canOrders: true,
    canCatalog: false,
    canSupport: false,
    canExperts: false,
    canMap: true,
    canHome: false,
    areaName: "Jaipur South",
    serviceLat: 26.85,
    serviceLng: 75.80,
    serviceRadiusKm: 15,
    createdAt: now,
    updatedAt: now,
  }));

  // Co-Admin cannot escalate privileges while claiming invite
  await assertFails(setDoc(doc(coAdminDb, "admins", "co_uid_1"), {
    uid: "co_uid_1",
    email: "partner@gmail.com",
    displayName: "Rohan Partner",
    role: "CO_ADMIN",
    inviteHash: validHash,
    active: true,
    canOrders: true,
    canCatalog: true,
    canSupport: false,
    canExperts: false,
    canMap: true,
    canHome: false,
    areaName: "Jaipur South",
    serviceLat: 26.85,
    serviceLng: 75.80,
    serviceRadiusKm: 15,
    createdAt: now,
    updatedAt: now,
  }));

  // Co-Admin claims with matching permissions
  await assertSucceeds(setDoc(doc(coAdminDb, "admins", "co_uid_1"), {
    uid: "co_uid_1",
    email: "partner@gmail.com",
    displayName: "Rohan Partner",
    role: "CO_ADMIN",
    inviteHash: validHash,
    active: true,
    canOrders: true,
    canCatalog: false,
    canSupport: false,
    canExperts: false,
    canMap: true,
    canHome: false,
    areaName: "Jaipur South",
    serviceLat: 26.85,
    serviceLng: 75.80,
    serviceRadiusKm: 15,
    createdAt: now,
    updatedAt: now,
  }));

  // Allowed: orders & technicians (map)
  await assertSucceeds(getDocs(collection(coAdminDb, "bookings")));
  await assertSucceeds(setDoc(doc(coAdminDb, "technicians", "tech_1"), sampleTechnician()));

  // Denied: catalog, home banners, ai_config
  await assertFails(setDoc(doc(coAdminDb, "catalog_services", "srv_x"), {
    name: "Battery",
    price: 999,
    enabled: true,
    updatedAt: now,
  }));
  await assertFails(setDoc(doc(coAdminDb, "home_banners", "ban_1"), {
    title: "Hero",
    subtitle: "3D",
    mediaType: "GLB_3D",
    mediaUrl: "https://res.cloudinary.com/demo/laptop.glb",
    ctaLabel: "Explore",
    order: 0,
    enabled: true,
    updatedAt: now,
  }));
  await assertFails(setDoc(doc(coAdminDb, "app_settings", "ai_config"), {
    enabled: true,
    welcomeMessage: "Hi",
    systemPrompts: ["Be concise"],
    updatedAt: now,
  }));

  // Super Admin can do all of them
  await assertSucceeds(setDoc(doc(superAdminDb, "home_banners", "ban_1"), {
    title: "Hero",
    subtitle: "3D",
    mediaType: "GLB_3D",
    mediaUrl: "https://res.cloudinary.com/demo/laptop.glb",
    ctaLabel: "Explore",
    order: 0,
    enabled: true,
    updatedAt: now,
  }));
  await assertSucceeds(setDoc(doc(superAdminDb, "app_settings", "ai_config"), {
    enabled: true,
    welcomeMessage: "Hi! Ask me anything about your laptop.",
    systemPrompts: ["Always answer in Hinglish if asked in Hinglish."],
    updatedAt: now,
  }));
});

test("Dynamic home, catalog, warranty, FAQ, and storefront collections validate properly", async () => {
  const adminDb = dbForAdmin();
  const u1Db = dbForUser("user_1", { email: "user1@gmail.com", email_verified: true });
  const now = Timestamp.now();

  await assertSucceeds(setDoc(doc(adminDb, "quick_categories", "cat_screen"), {
    name: "Screen Fix",
    subtitle: "45 min swap",
    iconUrl: "https://i.ibb.co/demo/screen_1x1.png",
    targetKind: "SCREEN",
    order: 0,
    enabled: true,
    updatedAt: now,
  }));
  await assertSucceeds(setDoc(doc(adminDb, "why_choose_us", "why_1"), {
    title: "90-Day Warranty",
    subtitle: "Verified spare parts",
    imageUrl: "https://i.ibb.co/demo/warranty.png",
    order: 0,
    enabled: true,
    updatedAt: now,
  }));
  await assertSucceeds(setDoc(doc(adminDb, "laptop_problems", "prob_1"), {
    title: "Battery Draining",
    description: "Backup drops quickly",
    severityTag: "Medium",
    estimatedTime: "35 min",
    estimatedCost: 1999,
    linkedServiceKind: "BATTERY",
    fixPoints: ["Battery cycle test", "OEM swap"],
    hotspotZone: "battery",
    enabled: true,
    updatedAt: now,
  }));
  await assertSucceeds(setDoc(doc(adminDb, "warranty_offers", "war_1"), {
    title: "Extended Care 1 Year",
    subtitle: "Covers display & battery",
    badge: "POPULAR",
    durationLabel: "12 Months",
    price: 999,
    imageUrl: "",
    enabled: true,
    updatedAt: now,
  }));
  await assertSucceeds(setDoc(doc(adminDb, "support_faqs", "faq_1"), {
    question: "How long does repair take?",
    answer: "Most doorstep repairs complete in 45–60 minutes.",
    order: 0,
    enabled: true,
    updatedAt: now,
  }));
  await assertSucceeds(setDoc(doc(adminDb, "price_cards", "pc_screen"), {
    issueTitle: "Broken / Flickering Display",
    category: "Display",
    serviceKind: "SCREEN",
    partsPrice: 3800,
    labourPrice: 699,
    warrantyLabel: "6 Months",
    details: "OEM panel replacement, eDP cable check, hinge alignment & display test.",
    enabled: true,
    updatedAt: now,
  }));
  await assertFails(setDoc(doc(u1Db, "price_cards", "pc_hack"), {
    issueTitle: "Hack",
    category: "Display",
    serviceKind: "SCREEN",
    partsPrice: 1,
    labourPrice: 1,
    warrantyLabel: "None",
    details: "Bad",
    enabled: true,
    updatedAt: now,
  }));
  await assertSucceeds(getDocs(collection(u1Db, "price_cards")));
  await assertSucceeds(setDoc(doc(adminDb, "app_settings", "storefront"), {
    storeName: "ARU Laptop Care",
    tagline: "Doorstep Repair Experts",
    supportPhone: "+919800001111",
    whatsappNumber: "919800001111",
    whatsappNumbers: ["Main Support|919800001111", "Urgent|919800002222"],
    gstImageUrl: "https://i.ibb.co/demo/gst.png",
    customProblemFee: 199,
    commissionPercent: 20,
    defaultVisitCharge: 199,
    serviceAreas: ["Jaipur", "Delhi"],
    updatedAt: now,
  }));

  await assertFails(setDoc(doc(u1Db, "support_faqs", "faq_bad"), {
    question: "Hack?",
    answer: "No",
    order: 0,
    enabled: true,
    updatedAt: now,
  }));
  await assertSucceeds(getDocs(collection(u1Db, "quick_categories")));
  await assertSucceeds(getDocs(collection(u1Db, "warranty_offers")));
  await assertSucceeds(getDocs(collection(u1Db, "support_faqs")));
});

test("Expert applications & WebRTC call sessions enforce approval and participant isolation", async () => {
  const expertDb = dbForUser("exp_1", { email: "exp1@gmail.com", email_verified: true });
  const callerDb = dbForUser("caller_1", { email: "caller1@gmail.com", email_verified: true });
  const outsiderDb = dbForUser("out_1", { email: "out1@gmail.com", email_verified: true });
  const adminDb = dbForAdmin();
  const now = Timestamp.now();

  // Cannot self-approve
  await assertFails(setDoc(doc(expertDb, "expert_applications", "exp_1"), {
    userId: "exp_1",
    displayName: "Vikram",
    email: "exp1@gmail.com",
    phone: "+919811112222",
    specialty: "Motherboard IC",
    experienceYears: 6,
    bio: "Chip-level repair specialist",
    areaName: "Delhi",
    lat: 28.6139,
    lng: 77.209,
    photoUrl: "",
    status: "APPROVED",
    createdAt: now,
    updatedAt: now,
  }));

  // Apply as PENDING
  await assertSucceeds(setDoc(doc(expertDb, "expert_applications", "exp_1"), {
    userId: "exp_1",
    displayName: "Vikram",
    email: "exp1@gmail.com",
    phone: "+919811112222",
    specialty: "Motherboard IC",
    experienceYears: 6,
    bio: "Chip-level repair specialist",
    areaName: "Delhi",
    lat: 28.6139,
    lng: 77.209,
    photoUrl: "",
    status: "PENDING",
    createdAt: now,
    updatedAt: now,
  }));

  // Outsider cannot read PENDING application
  await assertFails(getDoc(doc(outsiderDb, "expert_applications", "exp_1")));

  // Admin approves expert
  await assertSucceeds(updateDoc(doc(adminDb, "expert_applications", "exp_1"), {
    status: "APPROVED",
    updatedAt: Timestamp.now(),
  }));

  // Now any signed-in user can read APPROVED expert profile
  await assertSucceeds(getDoc(doc(callerDb, "expert_applications", "exp_1")));

  // WebRTC call session created by Admin and answered by exp_1
  await assertSucceeds(setDoc(doc(adminDb, "call_sessions", "call_101"), {
    callerUid: "admin_uid_1",
    callerName: "ARU Admin",
    expertUid: "exp_1",
    expertName: "Vikram",
    offerSdp: "v=0...",
    answerSdp: "",
    callerIce: [],
    calleeIce: [],
    status: "RINGING",
    createdAt: now,
    updatedAt: now,
  }));

  // Outsider blocked from reading/updating call
  await assertFails(getDoc(doc(outsiderDb, "call_sessions", "call_101")));
  await assertFails(updateDoc(doc(outsiderDb, "call_sessions", "call_101"), {
    status: "ACCEPTED",
    updatedAt: Timestamp.now(),
  }));

  // Expert answers call
  await assertSucceeds(updateDoc(doc(expertDb, "call_sessions", "call_101"), {
    answerSdp: "v=0 answer",
    status: "ACCEPTED",
    updatedAt: Timestamp.now(),
  }));
});

test("Complaints support Admin location tracking and approval", async () => {
  const u1Db = dbForUser("user_1", { email: "user1@gmail.com", email_verified: true });
  const adminDb = dbForAdmin();
  const now = Timestamp.now();

  await assertSucceeds(setDoc(doc(u1Db, "support_complaints", "CMP-100"), {
    userId: "user_1",
    subject: "Trackpad loose",
    status: "Open • Assigned",
    adminLocation: "Awaiting review",
    adminNote: "",
    approved: false,
    updatedAgo: "Just now",
    createdAt: now,
    updatedAt: now,
  }));

  await assertFails(updateDoc(doc(u1Db, "support_complaints", "CMP-100"), {
    approved: true,
    updatedAt: Timestamp.now(),
  }));

  await assertSucceeds(updateDoc(doc(adminDb, "support_complaints", "CMP-100"), {
    status: "Approved • In Hub",
    adminLocation: "Jaipur Main Service Hub",
    adminNote: "Replacement trackpad approved under warranty",
    approved: true,
    updatedAgo: "Just now",
    updatedAt: Timestamp.now(),
  }));
});

test("Approved Engineer can execute full 14-step repair workflow and Customer can approve/reject estimate", async () => {
  const customerDb = dbForUser("cust_1", { email: "cust1@gmail.com", email_verified: true });
  const expertDb = dbForUser("exp_wf_1", { email: "expwf1@gmail.com", email_verified: true });
  const adminDb = dbForAdmin();
  const now = Timestamp.now();

  await assertSucceeds(setDoc(doc(expertDb, "expert_applications", "exp_wf_1"), {
    userId: "exp_wf_1",
    displayName: "Arjun Partner",
    email: "expwf1@gmail.com",
    phone: "+919822223333",
    specialty: "Laptop Motherboard",
    experienceYears: 5,
    bio: "Certified partner",
    areaName: "Kalyan East",
    lat: 19.23,
    lng: 73.13,
    photoUrl: "",
    status: "PENDING",
    createdAt: now,
    updatedAt: now,
  }));
  await assertSucceeds(updateDoc(doc(adminDb, "expert_applications", "exp_wf_1"), {
    status: "APPROVED",
    updatedAt: Timestamp.now(),
  }));

  await assertSucceeds(setDoc(doc(customerDb, "bookings", "FXL-WF-1"), sampleBooking("cust_1", "PENDING", {
    arrivalStatus: "NONE",
    arrivalOtp: "4821",
    workflowStage: "ASSIGNED",
  })));

  // 1. Accept job
  await assertSucceeds(updateDoc(doc(expertDb, "bookings", "FXL-WF-1"), {
    status: "ACTIVE",
    workflowStage: "ACCEPTED",
    expertUid: "exp_wf_1",
    statusLabel: "Job Accepted by Partner",
    etaText: "On the way",
    progress: 0.25,
    updatedAt: Timestamp.now(),
  }));

  // 2. Verify location
  await assertSucceeds(updateDoc(doc(expertDb, "bookings", "FXL-WF-1"), {
    expertUid: "exp_wf_1",
    locationVerifiedDistanceM: 120.0,
    status: "ACTIVE",
    workflowStage: "LOCATION_VERIFIED",
    locationVerifiedAt: Timestamp.now(),
    arrivalStatus: "PENDING_USER",
    statusLabel: "Location Verified (120m) • Ask OTP",
    etaText: "At Doorstep",
    progress: 0.35,
    updatedAt: Timestamp.now(),
  }));

  // 3. Verify OTP
  await assertSucceeds(updateDoc(doc(expertDb, "bookings", "FXL-WF-1"), {
    arrivalStatus: "VERIFIED",
    arrivalVerifiedAt: Timestamp.now(),
    workflowStage: "OTP_VERIFIED",
    statusLabel: "Customer OTP Verified • Ready for Diagnosis",
    progress: 0.42,
    expertUid: "exp_wf_1",
    updatedAt: Timestamp.now(),
  }));

  // 4. Diagnosis + 5. Estimate (with Price Card, Visit Charge Adjusted, Commission)
  await assertSucceeds(updateDoc(doc(expertDb, "bookings", "FXL-WF-1"), {
    expertUid: "exp_wf_1",
    workflowStage: "DIAGNOSIS",
    diagnosisNote: "Flex cable torn",
    statusLabel: "Diagnosis Completed • Preparing Estimate",
    progress: 0.50,
    updatedAt: Timestamp.now(),
  }));
  await assertSucceeds(updateDoc(doc(expertDb, "bookings", "FXL-WF-1"), {
    expertUid: "exp_wf_1",
    workflowStage: "ESTIMATE_GENERATED",
    diagnosisNote: "Flex cable torn",
    estimatePriceCardId: "pc_screen",
    estimateIssueTitle: "Broken / Flickering Display",
    estimatePartsCost: 1500,
    estimateLabourCost: 499,
    visitChargeAdjusted: 199,
    estimateTax: 0,
    estimateTotal: 1800,
    commissionPercent: 20,
    commissionAmount: 360,
    partnerNetEarning: 1440,
    estimateNote: "OEM display cable",
    estimateDecision: "PENDING",
    statusLabel: "Estimate Sent (₹1800) • Awaiting Approval",
    etaText: "Review pending",
    progress: 0.55,
    updatedAt: Timestamp.now(),
  }));

  // 6. Customer Approves Estimate
  await assertSucceeds(updateDoc(doc(customerDb, "bookings", "FXL-WF-1"), {
    estimateDecision: "APPROVED",
    workflowStage: "ESTIMATE_APPROVED",
    statusLabel: "Estimate Approved • Repair Authorized",
    etaText: "Starting repair",
    progress: 0.60,
    updatedAt: Timestamp.now(),
  }));

  // 7-14: Start Repair -> Pause -> Material Available -> Re-verify -> Resume -> Complete -> Proof -> Invoice -> Payment -> Close
  await assertSucceeds(updateDoc(doc(expertDb, "bookings", "FXL-WF-1"), {
    expertUid: "exp_wf_1",
    workflowStage: "JOB_IN_PROGRESS",
    status: "ACTIVE",
    statusLabel: "Repair In Progress",
    etaText: "Working on site",
    progress: 0.65,
    updatedAt: Timestamp.now(),
  }));
  await assertSucceeds(updateDoc(doc(expertDb, "bookings", "FXL-WF-1"), {
    expertUid: "exp_wf_1",
    workflowStage: "JOB_PAUSED",
    materialPausedReason: "Part out of stock",
    materialExpectedDays: 2,
    status: "ACTIVE",
    statusLabel: "Paused • Material Unavailable (2 d)",
    etaText: "Parts in ~2 days",
    progress: 0.62,
    updatedAt: Timestamp.now(),
  }));
  await assertSucceeds(updateDoc(doc(expertDb, "bookings", "FXL-WF-1"), {
    expertUid: "exp_wf_1",
    workflowStage: "MATERIAL_AVAILABLE",
    statusLabel: "Material Available • Re-Verify Location",
    etaText: "Ready to revisit",
    progress: 0.66,
    updatedAt: Timestamp.now(),
  }));
  await assertSucceeds(updateDoc(doc(expertDb, "bookings", "FXL-WF-1"), {
    expertUid: "exp_wf_1",
    locationVerifiedDistanceM: 45.0,
    status: "ACTIVE",
    workflowStage: "LOCATION_VERIFIED_AGAIN",
    locationReverifiedAt: Timestamp.now(),
    statusLabel: "Location Re-Verified (45m)",
    etaText: "At Doorstep",
    progress: 0.68,
    updatedAt: Timestamp.now(),
  }));
  await assertSucceeds(updateDoc(doc(expertDb, "bookings", "FXL-WF-1"), {
    expertUid: "exp_wf_1",
    workflowStage: "JOB_RESUMED",
    status: "ACTIVE",
    statusLabel: "Job Resumed • Repair Continuing",
    etaText: "Repairing now",
    progress: 0.72,
    updatedAt: Timestamp.now(),
  }));
  await assertSucceeds(updateDoc(doc(expertDb, "bookings", "FXL-WF-1"), {
    expertUid: "exp_wf_1",
    workflowStage: "WORK_COMPLETED",
    statusLabel: "Work Completed • Upload Proof Photos",
    etaText: "Testing done",
    progress: 0.80,
    updatedAt: Timestamp.now(),
  }));
  await assertSucceeds(updateDoc(doc(expertDb, "bookings", "FXL-WF-1"), {
    expertUid: "exp_wf_1",
    workflowStage: "PROOF_UPLOADED",
    proofImageUrls: ["https://i.ibb.co/demo/proof1.jpg"],
    proofNote: "Tested OK",
    statusLabel: "Work Proof Uploaded • Ready for Invoice",
    progress: 0.86,
    updatedAt: Timestamp.now(),
  }));
  await assertSucceeds(updateDoc(doc(expertDb, "bookings", "FXL-WF-1"), {
    expertUid: "exp_wf_1",
    workflowStage: "INVOICE_GENERATED",
    invoiceNumber: "INV-WF1-101",
    invoiceSubtotal: 1800,
    invoiceTax: 0,
    invoiceTotal: 1800,
    visitChargeAdjusted: 199,
    commissionPercent: 20,
    commissionAmount: 360,
    partnerNetEarning: 1440,
    statusLabel: "Invoice INV-WF1-101 Generated (₹1800)",
    etaText: "Payment due",
    progress: 0.92,
    updatedAt: Timestamp.now(),
  }));
  await assertSucceeds(updateDoc(doc(expertDb, "bookings", "FXL-WF-1"), {
    expertUid: "exp_wf_1",
    workflowStage: "PAYMENT_RECEIVED",
    paymentMethodCollected: "ONLINE",
    paymentReceivedAt: Timestamp.now(),
    statusLabel: "Payment Received (ONLINE)",
    etaText: "Paid",
    progress: 0.96,
    updatedAt: Timestamp.now(),
  }));
  await assertSucceeds(updateDoc(doc(expertDb, "bookings", "FXL-WF-1"), {
    expertUid: "exp_wf_1",
    workflowStage: "JOB_CLOSED",
    paymentMethodCollected: "ONLINE",
    status: "COMPLETED",
    statusLabel: "Job Closed • Completed",
    etaText: "Completed",
    progress: 1.0,
    closedAt: Timestamp.now(),
    updatedAt: Timestamp.now(),
  }));
});
