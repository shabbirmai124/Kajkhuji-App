const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const SEEKER_UID = "seeker_alice";
const OTHER_SEEKER_UID = "seeker_charlie";
const EMPLOYER_UID = "employer_bob";
const OTHER_EMPLOYER_UID = "employer_dave";
const ADMIN_UID = "admin_owner";
const ADMIN_EMAIL = "mdshabbirmia516@gmail.com";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

const pastDate = (offsetMs = 2000) => new Date(Date.now() - offsetMs);

function makeCompanyPayload(ownerUserId, verificationStatus = "PENDING_REVIEW") {
  const ts = pastDate(5000);
  return {
    ownerUserId,
    companyNameEn: "Padma Tech Solutions Ltd",
    companyNameBn: "পদ্মা টেক সলিউশনস লিঃ",
    slug: "padma-tech-solutions",
    industry: "IT & Software",
    companySize: "51-200",
    division: "Dhaka",
    district: "Dhaka",
    thanaArea: "Banani",
    streetAddress: "House 14, Road 11, Block F, Banani, Dhaka",
    contactPersonName: "Tariq Rahman",
    tradeLicenseNumber: "TRAD/DNCC/045891/2025",
    etinNumber: "123456789012",
    licenseDocName: "trade_license_2025.pdf",
    verificationStatus,
    hrResponseRatePercent: 92,
    hrLastActiveEpochMs: Date.now() - 60000,
    proPlanActive: false,
    createdAt: ts,
    updatedAt: ts,
  };
}

function makeJobPayload(ownerUserId, companyId, overrides = {}) {
  const ts = pastDate(4000);
  return {
    ownerUserId,
    companyId,
    companyNameEn: "Padma Tech Solutions Ltd",
    companyNameBn: "পদ্মা টেক সলিউশনস লিঃ",
    companyVerified: true,
    hrResponseRatePercent: 92,
    sourceType: "DIRECT_EMPLOYER",
    titleEn: "Junior Kotlin Android Engineer",
    titleBn: "জুনিয়র কোটলিন অ্যান্ড্রয়েড ইঞ্জিনিয়ার",
    slug: "junior-kotlin-android-engineer",
    category: "IT_ENGINEERING",
    workplaceType: "HYBRID",
    employmentType: "FULL_TIME",
    division: "Dhaka",
    district: "Dhaka",
    thanaArea: "Banani",
    salaryMinBdt: 40000,
    salaryMaxBdt: 65000,
    currency: "BDT",
    salaryPeriod: "MONTHLY",
    minExperienceMonths: 0,
    fresherFriendly: true,
    vacancies: 2,
    descriptionEn: "Build modern Jetpack Compose Android applications for Bangladesh.",
    descriptionBn: "বাংলাদেশের জন্য আধুনিক অ্যান্ড্রয়েড অ্যাপ তৈরি করুন।",
    requiredSkills: ["Kotlin", "Jetpack Compose", "SQL"],
    screeningQuestions: ["Can you commute to Banani?"],
    featuredBoosted: false,
    status: "PUBLISHED",
    deadlineEpochMs: Date.now() + 14 * 86400000,
    unreadAppliedAgeDays: 0,
    scamReportCount: 0,
    createdAt: ts,
    updatedAt: ts,
    ...overrides,
  };
}

function makeApplicationPayload(jobId, companyId, employerUserId, seekerUserId, overrides = {}) {
  const ts = pastDate(3000);
  return {
    jobId,
    jobTitleEn: "Junior Kotlin Android Engineer",
    jobTitleBn: "জুনিয়র কোটলিন অ্যান্ড্রয়েড ইঞ্জিনিয়ার",
    companyId,
    companyNameEn: "Padma Tech Solutions Ltd",
    companyNameBn: "পদ্মা টেক সলিউশনস লিঃ",
    companyVerified: true,
    employerUserId,
    seekerUserId,
    candidateNameEn: "Nusrat Jahan",
    candidateNameBn: "নুসরাত জাহান",
    candidateDistrict: "Dhaka",
    candidateThana: "Mirpur",
    candidateEducation: "BACHELORS",
    candidateExperienceMonths: 12,
    candidateSkills: ["Kotlin", "Jetpack Compose"],
    candidateBadgeTitles: ["Software Logic"],
    candidateCvSummary: "BSc in CSE, 1 year Android Compose experience.",
    candidatePhoneMasked: "+88017****890",
    candidateEmailMasked: "nu***@gmail.com",
    candidatePhoneUnlocked: "",
    candidateEmailUnlocked: "",
    screeningAnswers: ["Yes"],
    matchScore: 88,
    currentStage: "APPLIED",
    contactUnlocked: false,
    candidateConfirmed: false,
    hrStarRating: 0,
    createdAt: ts,
    updatedAt: ts,
    ...overrides,
  };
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
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

test("Unauthenticated users are blocked from all collections", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauth.collection("jobs").where("status", "==", "PUBLISHED").get());
  await assertFails(unauth.collection("companies").where("verificationStatus", "==", "VERIFIED_BADGE").get());
  await assertFails(unauth.collection("users").doc(SEEKER_UID).get());
});

test("User PII isolation & anti-privilege-escalation checks", async () => {
  const seekerDb = testEnv.authenticatedContext(SEEKER_UID).firestore();
  const otherDb = testEnv.authenticatedContext(OTHER_SEEKER_UID).firestore();
  const ts = pastDate(5000);

  // Self-assigning SUPER_ADMIN must fail
  await assertFails(
    seekerDb.collection("users").doc(SEEKER_UID).set({
      userId: SEEKER_UID,
      role: "SUPER_ADMIN",
      displayNameEn: "Attacker",
      preferredLanguage: "BN",
      banned: false,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Valid SEEKER account creation succeeds
  await assertSucceeds(
    seekerDb.collection("users").doc(SEEKER_UID).set({
      userId: SEEKER_UID,
      role: "SEEKER",
      displayNameEn: "Nusrat Jahan",
      preferredLanguage: "BN",
      banned: false,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Private PII doc succeeds for owner, fails for other user
  await assertSucceeds(
    seekerDb.collection("users").doc(SEEKER_UID).collection("private_info").doc("contact").set({
      userId: SEEKER_UID,
      phoneNumber: "+8801712345678",
      email: "nusrat@example.com",
      securityPinConfigured: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertFails(
    otherDb.collection("users").doc(SEEKER_UID).collection("private_info").doc("contact").get()
  );

  // Spoofed unverified admin email must be rejected from reading other user PII
  const spoofAdminDb = testEnv.authenticatedContext("spoof_uid", {
    email: ADMIN_EMAIL,
    email_verified: false,
  }).firestore();
  await assertFails(
    spoofAdminDb.collection("users").doc(SEEKER_UID).collection("private_info").doc("contact").get()
  );
});

test("Law 1 & Law 2: Unverified employer cannot publish live; zero/inverted salary rejected", async () => {
  const empDb = testEnv.authenticatedContext(EMPLOYER_UID).firestore();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();

  // Employer cannot self-verify company
  await assertFails(
    empDb.collection("companies").doc("comp_1").set(makeCompanyPayload(EMPLOYER_UID, "VERIFIED_BADGE"))
  );

  // Employer creates company in PENDING_REVIEW
  await assertSucceeds(
    empDb.collection("companies").doc("comp_1").set(makeCompanyPayload(EMPLOYER_UID, "PENDING_REVIEW"))
  );

  // Law 2: Unverified company CANNOT publish a live PUBLISHED job
  await assertFails(
    empDb.collection("jobs").doc("job_live_fail").set(makeJobPayload(EMPLOYER_UID, "comp_1", { status: "PUBLISHED" }))
  );

  // Unverified company CAN save a PENDING_APPROVAL job
  await assertSucceeds(
    empDb.collection("jobs").doc("job_pending").set(
      makeJobPayload(EMPLOYER_UID, "comp_1", { status: "PENDING_APPROVAL", companyVerified: false })
    )
  );

  // Admin approves company -> VERIFIED_BADGE
  await assertSucceeds(
    adminDb.collection("companies").doc("comp_1").update({
      verificationStatus: "VERIFIED_BADGE",
      updatedAt: pastDate(1000),
    })
  );

  // Law 1: Zero salary or max < min salary MUST fail even for verified company
  await assertFails(
    empDb.collection("jobs").doc("job_zero_salary").set(
      makeJobPayload(EMPLOYER_UID, "comp_1", { salaryMinBdt: 0, salaryMaxBdt: 25000 })
    )
  );
  await assertFails(
    empDb.collection("jobs").doc("job_inverted_salary").set(
      makeJobPayload(EMPLOYER_UID, "comp_1", { salaryMinBdt: 50000, salaryMaxBdt: 30000 })
    )
  );

  // Verified company with valid numeric BDT salary CAN publish live
  await assertSucceeds(
    empDb.collection("jobs").doc("job_live_ok").set(makeJobPayload(EMPLOYER_UID, "comp_1"))
  );

  // Filtered public job query succeeds; unfiltered query fails
  const seekerDb = testEnv.authenticatedContext(SEEKER_UID).firestore();
  await assertSucceeds(seekerDb.collection("jobs").where("status", "==", "PUBLISHED").get());
  await assertFails(seekerDb.collection("jobs").get());
});

test("Law 3 & Law 4: Cross-company isolation, Contact Privacy Shield, & E2EE ciphertext-only messages", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("companies").doc("comp_1").set(makeCompanyPayload(EMPLOYER_UID, "VERIFIED_BADGE"));
    await db.collection("jobs").doc("job_1").set(makeJobPayload(EMPLOYER_UID, "comp_1"));
  });

  const seekerDb = testEnv.authenticatedContext(SEEKER_UID).firestore();
  const empDb = testEnv.authenticatedContext(EMPLOYER_UID).firestore();
  const otherEmpDb = testEnv.authenticatedContext(OTHER_EMPLOYER_UID).firestore();
  const otherSeekerDb = testEnv.authenticatedContext(OTHER_SEEKER_UID).firestore();

  const appId = "job_1_" + SEEKER_UID;

  // Seeker submits application (contactUnlocked must be false)
  await assertSucceeds(
    seekerDb.collection("applications").doc(appId).set(
      makeApplicationPayload("job_1", "comp_1", EMPLOYER_UID, SEEKER_UID)
    )
  );

  // Cross-company & cross-candidate isolation
  await assertFails(otherEmpDb.collection("applications").doc(appId).get());
  await assertFails(otherSeekerDb.collection("applications").doc(appId).get());
  await assertSucceeds(empDb.collection("applications").where("employerUserId", "==", EMPLOYER_UID).get());
  await assertSucceeds(seekerDb.collection("applications").where("seekerUserId", "==", SEEKER_UID).get());

  // Law 4: E2EE message MUST FAIL before SHORTLISTED (contactUnlocked == false)
  await assertFails(
    empDb.collection("applications").doc(appId).collection("messages").doc("msg_1").set({
      seekerUserId: SEEKER_UID,
      employerUserId: EMPLOYER_UID,
      senderUserId: EMPLOYER_UID,
      ciphertextBase64: "YWJjZGVmZ2hpamtsbW5vcA==",
      ivNonceBase64: "MTIzNDU2Nzg5MDEy",
      senderPublicKeyBase64: "MFkwEwYHKoZIzj0CAQYIKoZIzj0DAQcDQgAE",
      signatureBase64: "c2lnbmF0dXJlMTIzNA==",
      read: false,
      createdAt: pastDate(1000),
    })
  );

  // Law 4: Employer cannot set contactUnlocked=true during CV_VIEWED
  await assertFails(
    empDb.collection("applications").doc(appId).update({
      currentStage: "CV_VIEWED",
      contactUnlocked: true,
      updatedAt: pastDate(1000),
    })
  );

  // Law 3: Employer moves APPLIED -> CV_VIEWED cleanly
  await assertSucceeds(
    empDb.collection("applications").doc(appId).update({
      currentStage: "CV_VIEWED",
      updatedAt: pastDate(1000),
    })
  );

  // Employer moves CV_VIEWED -> SHORTLISTED and unlocks contact/E2EE chat
  await assertSucceeds(
    empDb.collection("applications").doc(appId).update({
      currentStage: "SHORTLISTED",
      contactUnlocked: true,
      updatedAt: pastDate(500),
    })
  );

  // E2EE ciphertext-only message now succeeds
  await assertSucceeds(
    empDb.collection("applications").doc(appId).collection("messages").doc("msg_1").set({
      seekerUserId: SEEKER_UID,
      employerUserId: EMPLOYER_UID,
      senderUserId: EMPLOYER_UID,
      ciphertextBase64: "YWJjZGVmZ2hpamtsbW5vcA==",
      ivNonceBase64: "MTIzNDU2Nzg5MDEy",
      senderPublicKeyBase64: "MFkwEwYHKoZIzj0CAQYIKoZIzj0DAQcDQgAE",
      signatureBase64: "c2lnbmF0dXJlMTIzNA==",
      read: false,
      createdAt: pastDate(400),
    })
  );

  // Shadow field / plaintext body in E2EE message MUST FAIL
  await assertFails(
    empDb.collection("applications").doc(appId).collection("messages").doc("msg_plain").set({
      seekerUserId: SEEKER_UID,
      employerUserId: EMPLOYER_UID,
      senderUserId: EMPLOYER_UID,
      plaintext: "Should never be stored",
      ciphertextBase64: "YWJjZGVmZ2hpamtsbW5vcA==",
      ivNonceBase64: "MTIzNDU2Nzg5MDEy",
      senderPublicKeyBase64: "MFkwEwYHKoZIzj0CAQYIKoZIzj0DAQcDQgAE",
      signatureBase64: "c2lnbmF0dXJlMTIzNA==",
      read: false,
      createdAt: pastDate(300),
    })
  );

  // Terminal state locking: once REJECTED, non-admin cannot alter stage again
  await assertSucceeds(
    empDb.collection("applications").doc(appId).update({
      currentStage: "REJECTED",
      contactUnlocked: false,
      politeRejectionReason: "Role Filled",
      updatedAt: pastDate(200),
    })
  );
  await assertFails(
    empDb.collection("applications").doc(appId).update({
      currentStage: "OFFERED",
      updatedAt: pastDate(100),
    })
  );
});

test("LinkedIn Hybrid Network: public_profiles (zero PII), career_posts, comments, & peer endorsements", async () => {
  const seekerDb = testEnv.authenticatedContext(SEEKER_UID).firestore();
  const peerDb = testEnv.authenticatedContext(OTHER_SEEKER_UID).firestore();
  const unauth = testEnv.unauthenticatedContext().firestore();
  const ts = pastDate(3000);

  // Unauthenticated blocked from career_posts and public_profiles
  await assertFails(unauth.collection("career_posts").get());
  await assertFails(unauth.collection("public_profiles").get());

  // Seeker publishes own public profile (zero PII allowed)
  await assertSucceeds(
    seekerDb.collection("public_profiles").doc(SEEKER_UID).set({
      userId: SEEKER_UID,
      fullNameEn: "Nusrat Jahan",
      fullNameBn: "নুসরাত জাহান",
      headlineEn: "Android Engineer | Kotlin & Jetpack Compose",
      headlineBn: "অ্যান্ড্রয়েড ইঞ্জিনিয়ার",
      currentCompany: "Padma Tech",
      division: "Dhaka",
      district: "Dhaka",
      thanaArea: "Mirpur",
      highestEducation: "BACHELORS",
      totalExperienceMonths: 18,
      skills: ["Kotlin", "Compose"],
      badgeTitles: ["Software Logic"],
      openToWork: true,
      endorsementCount: 0,
      verifiedMember: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Peer cannot overwrite seeker's headline, CAN endorse (+1 only)
  await assertFails(
    peerDb.collection("public_profiles").doc(SEEKER_UID).update({
      headlineEn: "Hacked",
      updatedAt: pastDate(1000),
    })
  );
  await assertSucceeds(
    peerDb.collection("public_profiles").doc(SEEKER_UID).update({
      endorsementCount: 1,
      updatedAt: pastDate(1000),
    })
  );

  // Career post creation, like, and comment
  await assertSucceeds(
    seekerDb.collection("career_posts").doc("post_1").set({
      authorUserId: SEEKER_UID,
      authorName: "Nusrat Jahan",
      authorHeadline: "Android Engineer",
      authorRole: "SEEKER",
      authorVerified: true,
      postType: "CAREER_TIP",
      bodyEn: "Always verify company Trade License before sharing personal documents!",
      bodyBn: "ব্যক্তিগত নথি দেওয়ার আগে কোম্পানির ট্রেড লাইসেন্স যাচাই করুন!",
      tags: ["BangladeshCareers", "Trust"],
      likedByUserIds: [],
      commentCount: 0,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    peerDb.collection("career_posts").doc("post_1").update({
      likedByUserIds: [OTHER_SEEKER_UID],
      commentCount: 1,
      updatedAt: pastDate(500),
    })
  );
  await assertSucceeds(
    peerDb.collection("career_posts").doc("post_1").collection("comments").doc("c1").set({
      postId: "post_1",
      authorUserId: OTHER_SEEKER_UID,
      authorName: "Tariq Hasan",
      authorHeadline: "Product Designer",
      text: "Great advice for fresh graduates in Dhaka!",
      createdAt: pastDate(400),
    })
  );

  // Connections are owner-only
  await assertSucceeds(
    seekerDb.collection("users").doc(SEEKER_UID).collection("connections").doc(OTHER_SEEKER_UID).set({
      userId: SEEKER_UID,
      targetId: OTHER_SEEKER_UID,
      targetType: "PERSON",
      targetName: "Tariq Hasan",
      targetSubtitle: "Product Designer",
      targetLocation: "Banani, Dhaka",
      status: "CONNECTED",
      createdAt: ts,
    })
  );
  await assertFails(
    peerDb.collection("users").doc(SEEKER_UID).collection("connections").doc(OTHER_SEEKER_UID).get()
  );
});
