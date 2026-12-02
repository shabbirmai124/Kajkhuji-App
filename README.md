<div align="center">

<img src="docs/images/kajkhuji-brand-logo.png" alt="KajKhuji Official Emblem" width="112" />

# KajKhuji (কাজখুঁজি)
### Bangladesh's High-Trust BDJobs × LinkedIn Hybrid Job Portal, ATS & Professional Network

[![Kotlin](https://img.shields.io/badge/Kotlin-100%25%20Pure%20Kotlin-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)](https://kotlinlang.org/)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white)](https://developer.android.com/compose)
[![Bilingual](https://img.shields.io/badge/Bilingual-%E0%A6%AC%E0%A6%BE%E0%A6%82%E0%A6%B2%E0%A6%BE%20%26%20English-064B38?style=for-the-badge)](#)
[![Zero-Trust E2EE](https://img.shields.io/badge/Security-ECDH%20%2B%20AES--256--GCM-D96B27?style=for-the-badge)](#10-zero-trust-security-privacy-shield--e2ee-flow)

*Verified Jobs • Exact Numeric Salary • Zero Black-Hole Applications • Trusted Bangladesh Career Network*

</div>

---

## Visual Tour — 10 Detailed Platform Previews

| # | Showcase Visual | Focus Area |
|---|---|---|
| **01** | [Platform Hero & Bilingual Vision](#1-platform-hero--bilingual-vision) | Mass-market & corporate Bangladesh career ecosystem |
| **02** | [Executive Brand Identity & Adaptive Icon](#2-executive-brand-identity--adaptive-launcher-icon) | Sculpted Bengal emerald & burnished gold emblem system |
| **03** | [Unified Multi-Screen Experience](#3-unified-multi-screen-experience) | 5-tab hybrid Seeker navigation + instant EN/বাংলা toggle |
| **04** | [BDJobs-Style Verified Jobs Portal](#4-bdjobs-style-verified-jobs-portal) | Hot Jobs carousel, live sector counts & 3-tier Bangladesh geo |
| **05** | [LinkedIn-Style Career Feed & Network](#5-linkedin-style-career-feed--professional-network) | Bilingual Career Pulse, `#OpenToWork` directory & endorsements |
| **06** | [6-Stage Live Tracker & 100-Point Match](#6-zero-black-hole-6-stage-tracker--100-point-match) | Atomic `CV_VIEWED` tracking, match scoring & skill badges |
| **07** | [Employer ATS & AI Bilingual Drafting](#7-employer-ats--ai-bilingual-drafting-workspace) | Trade License shield, bilingual JD studio & 14-day ghost-job law |
| **08** | [Super Admin Control Room & PDF CV Builder](#8-super-admin-control-room--printable-a4-pdf-cv) | Circular governance, scam freeze & QR-verified printable CV |
| **09** | [Pure Kotlin Multi-Module Architecture](#9-pure-kotlin-multi-module-architecture) | `:shared` KMP domain engine + `:app` Compose MVVM + Room/Firestore |
| **10** | [Zero-Trust Security, Privacy Shield & E2EE](#10-zero-trust-security-privacy-shield--e2ee-flow) | Hardware Tink Keystore, SQLCipher, masked PII & ECDH P-256 chat |

---

## The Six Non-Negotiable Platform Laws

Every validation rule across both the shared Kotlin domain engine (`:shared`) and Cloud Firestore security rules (`firestore.rules`) strictly enforces six core trust guarantees:

1. **Law 1 — Mandatory Numeric Salary Transparency**: Private-sector employers are blocked from posting vague *"Negotiable"* placeholders. Every private role requires valid numeric `Minimum Salary > 0` and `Maximum Salary >= Minimum Salary` in **BDT** (or **USD** for verified global remote roles) with explicit pay frequency (`Monthly`, `Daily`, or `Hourly`).
2. **Law 2 — Zero Anonymous Employers**: *"A Renowned Group of Companies"* circulars are prohibited. Employers must submit their registered legal name, exact physical street address, Bangladesh location hierarchy, contact person, and **Trade License** or **NBR e-TIN** proof. Unverified company postings remain locked in `PENDING_APPROVAL` until a Super Admin grants the **Verified Employer Shield**.
3. **Law 3 — Zero "Black Hole" Applications**: Every application follows an audited 6-stage lifecycle (`APPLIED → CV_VIEWED → SHORTLISTED → INTERVIEW_SCHEDULED → OFFERED / REJECTED`), with `CV_VIEWED` triggered automatically the exact moment HR previews a candidate profile.
4. **Law 4 — Candidate Contact Privacy Shield**: Candidate phone numbers and email addresses are stored in an isolated private vault (`users/{uid}/private_info/contact`) and remain masked on applications until an employer formally **Shortlists** the candidate.
5. **Law 5 — 14-Day Ghost-Job Auto-Pause**: Published roles with unread `APPLIED` submissions older than 14 days are automatically audited, paused (`PAUSED_GHOST_RULE`), stripped of featured boosts, and reflected in the employer's live **HR Response Rate %**.
6. **Law 6 — Hyper-Local 3-Tier Bangladesh Geography**: Built-in offline-capable location data covering all **8 Divisions → 64 Districts → Thana / Upazila / Area** with commute-aware scoring.

---

## 1. Platform Hero & Bilingual Vision

![KajKhuji Hero Banner](docs/images/kajkhuji-hero-banner.jpg)

**KajKhuji (কাজখুঁজি)** unites the structured, high-volume job discovery power of **BDJobs** (sector directories, Hot Jobs, Govt & Bank circulars, hyper-local Thana search) with the living professional graph of **LinkedIn** (Career Pulse feed, `#OpenToWork` profiles, peer connections, skill endorsements, and verified company pages).

- **Instant Zero-Reload Bilingual Toggle (`বাংলা` ⇄ `English`)**: Switch languages with one tap on any screen without signing out, losing form inputs, or resetting scroll position.
- **Data-Saver / Lite Mode**: Paginates job feeds (20 items per load), disables heavy illustrations, and caches saved circulars locally in an encrypted SQLCipher database for zero-data commute reading.
- **Enterprise High-Contrast Light & Dark Themes**: Tailored Material 3 color schemes pairing **Bengal Emerald (`#064B38` / `#006B4E`)**, **Warm Paper Ivory (`#F6F8F7`)**, and **Terracotta Gold (`#D96B27`)** with locally bundled **Plus Jakarta Sans**, **Noto Sans Bengali**, and **JetBrains Mono** typography.

---

## 2. Executive Brand Identity & Adaptive Launcher Icon

<div align="center">
<img src="docs/images/kajkhuji-brand-logo.png" alt="KajKhuji Executive Logo Mark" width="240" />
</div>

The bespoke **KajKhuji** brand mark fuses an architectural ivory-white **`K`** monogram, an upward career trajectory arrow, and a burnished-gold verification crest on deep Bengal Emerald (`#064B38`):

- **Adaptive Android Launcher Icons**: Properly configured in `mipmap-anydpi-v26/ic_launcher.xml` and `ic_launcher_round.xml` using a dedicated `#064B38` background layer (`ic_launcher_background.xml`) and a 66dp safe-zone foreground emblem (`ic_launcher_foreground.xml`).
- **Full Density Legacy Fallback Coverage**: Crisp pre-rendered square and circular-masked PNG assets across all five Android density buckets (`mdpi`, `hdpi`, `xhdpi`, `xxhdpi`, `xxxhdpi`) with zero clipping across circular, squircle, and rounded-square device masks.
- **In-App Brand Framing**: Rendered inside `KajKhujiBrandLogoMark` on the Top App Bar and Authentication hero header with subtle burnished-gold border elevation.

---

## 3. Unified Multi-Screen Experience

![KajKhuji Multi-Screen Showcase](docs/images/kajkhuji-screens-showcase.jpg)

A single Google account unlocks role-based workspaces directly from the Top App Bar while keeping the primary **Job Seeker** shell responsive across phones (`NavigationBar`) and tablets/foldables (`NavigationRail` at `>= 600.dp`):

- **5-Tab Hybrid Seeker Navigation**:
  1. **Jobs (`চাকরি`)** — BDJobs-style verified jobs portal, Hot Jobs carousel, sector directory, and smart filters.
  2. **Feed (`ফিড`)** — LinkedIn-style Career Pulse with bilingual posts, hashtags, helpful reactions, and live threaded comments.
  3. **Network (`নেটওয়ার্ক`)** — Discoverable zero-PII peer directory, verified companies directory, endorsements, and active connections.
  4. **Tracker (`ট্র্যাকার`)** — 6-stage live application timeline, interview confirmation, E2EE chat launch, and 5-minute Skill Quizzes.
  5. **Profile (`প্রোফাইল`)** — Executive `#OpenToWork` header, dual-mode Guided Visual / AI PDF CV builder, printable A4 PDF CV generator, and device session manager.

---

## 4. BDJobs-Style Verified Jobs Portal

![KajKhuji BDJobs-Style Jobs Portal](docs/images/kajkhuji-jobs-portal.jpg)

Engineered for rapid scanning across both corporate tech graduates and mass-market retail, garments, showroom, and logistics seekers:

- **Hot Jobs • Verified Employers Carousel**: Highlights boosted and high-response verified openings with exact BDT/USD `SalaryPill` badges (`JetBrains Mono`), company location, and 1-tap inspection.
- **Live Bangladesh Sector Directory**: One-tap industry tiles (`IT & Engineering`, `Corporate & Finance`, `Retail & Showroom`, `Garments & Textile`, `Delivery & Logistics`, `Govt & Bank`) displaying real-time open circular counts.
- **Personalized Discovery Tabs & Smart Filter Drawer**: Filter instantly by `Recommended`, `Near My Area`, `Fresher`, `Part-Time`, `Remote`, and `Govt & Bank`, plus 3-tier **Division → District → Thana**, workplace mode, minimum salary slider, fast-responder HR toggle (`>= 80%`), and 1-tap **Save Instant Alert**.
- **Official Govt & Bank Circular Integration**: Displays circular reference numbers, age limits, official government fee details, and opens official portals safely via Android **Chrome Custom Tabs**.
- **Offline Commute Bookmarks & Scam Reporting**: Save any circular into encrypted local Room + SQLCipher storage for offline reading, or flag suspicious fee demands directly to the Super Admin emergency queue.

---

## 5. LinkedIn-Style Career Feed & Professional Network

![KajKhuji LinkedIn Career Feed and Professional Network](docs/images/kajkhuji-linkedin-network.jpg)

Brings community-driven career growth and verified company following directly alongside Bangladesh's job board:

- **Career Pulse Feed (`career_posts`)**:
  - LinkedIn-style *"Start a post"* composer supporting **Hiring Now**, **Career Tips**, **Interview Prep**, **Milestones**, and **BD Salary Trends** with bilingual English/Bangla content and `#hashtags`.
  - Real-time **Helpful** toggles (`likedByUserIds`), interactive live **Comments** modal (`career_posts/{postId}/comments`), and 1-tap shortcuts from hiring posts straight to verified roles.
- **Zero-PII Professional Directory (`public_profiles`)**:
  - Displays verified members with `#OpenToWork` emerald avatar rings, bilingual names, headlines, current company, `Thana, District`, skills, and **1-tap Connect** & **Skill Endorsement** counters.
  - **Strict Privacy Guarantee**: Phone numbers and private email addresses are *never* stored in or exposed by `public_profiles` or `career_posts`.
- **Verified Company Directory (`companies`)**:
  - Browse Trade License / e-TIN verified employers with live HR Response Rate %, live open job counts, **1-tap Follow**, and instant jump to that company's active job listings.

---

## 6. Zero Black-Hole 6-Stage Tracker & 100-Point Match

![KajKhuji 6-Stage Application Tracker and 100-Point Match Breakdown](docs/images/kajkhuji-six-stage-tracker.jpg)

Eliminates the uncertainty of traditional job applications through transparent scoring and live stage events:

- **Transparent 100-Point Commute & Skill Match (`MatchScoreCalculator`)**:
  - **Skills Alignment (50 pts)** — Compares candidate profile skills against required job skills and highlights missing skills to level up.
  - **Experience Fit (20 pts)** — Evaluates candidate months of experience against role minimums and fresher eligibility.
  - **Salary Compatibility (15 pts)** — Checks candidate expected minimum BDT salary against the verified numeric salary ceiling.
  - **Hyper-Local Thana Commute (15 pts)** — Rewards same-Thana, same-District, or Remote-BD alignment to minimize Dhaka/Chattogram commute friction.
- **6-Stage Live Application Timeline**: Visualizes real-time progression (`Applied → CV Viewed → Shortlisted → Interview → Offered / Polite Decline`) backed by an immutable per-application timeline subcollection.
- **5-Minute Verified Skill Badge Assessments**: Timed, interactive bilingual quizzes (e.g., *Workplace English*, *Spreadsheet & Accounting*, *Retail POS & Customer Care*, *Kotlin & Android*) that award verified profile badges (`>= 80%`) and enforce a 30-day anti-cheat retake cooldown on failed attempts.

---

## 7. Employer ATS & AI Bilingual Drafting Workspace

![KajKhuji Employer ATS and AI Bilingual Drafting Workspace](docs/images/kajkhuji-employer-ats.jpg)

Provides Bangladeshi HR teams and SMEs with an end-to-end verified hiring suite inside the same app:

- **Company Verification Onboarding (Law 2)**: Submit registered legal details, physical address, contact person, and Trade License / NBR e-TIN document metadata (`PENDING_REVIEW → VERIFIED_BADGE`).
- **Gemini AI Bilingual Job Description Studio**: Powered by **Firebase AI Logic (`gemini-3.8-flash`)** with structured JSON schema output (`Schema.obj`), transforming brief English or Bangla bullet notes into polished, non-discriminatory **English + Bangla** job circulars and suggested skill tags side-by-side.
- **Privacy-Aware Candidate Pipeline**:
  - Ranks applicants automatically by 100-point match score with verified skill badges and up to 3 screening question answers.
  - Opening any candidate preview atomically advances `APPLIED → CV_VIEWED`.
  - Contact phone/email remain masked until HR clicks **Shortlist**, which unlocks contact access and enables **ECDH + AES-256-GCM E2EE Chat**, interview scheduling, private HR star ratings/notes, and polite preset rejection feedback.
- **14-Day Ghost-Job Audit & Local Payment Boosts**: Monitors unread applicant aging and supports structured boost orders (`bKash Tokenized` / `SSLCommerz` catalog records).

---

## 8. Super Admin Control Room & Printable A4 PDF CV

![KajKhuji Super Admin Control Room and Printable PDF CV](docs/images/kajkhuji-admin-pdf-cv.jpg)

Combines high-trust platform governance with practical career tooling for every Bangladeshi job seeker:

- **Super Admin Control Room**:
  - **Company KYC Queue**: Inspect Trade License / e-TIN submissions and approve (`VERIFIED_BADGE`) or reject with logged reasons.
  - **Official Govt & Bank Circular Publisher**: Publish verified public-sector and combined bank circulars with reference numbers, age limits, fee details, and official portal URLs—plus 1-tap catalog seeding for verified Bangladesh starter roles and community posts.
  - **Emergency Scam Freeze & Payment Ledger**: Review candidate scam reports and immediately freeze fraudulent circulars, settle payment records, and inspect the append-only **Immutable Audit Log**.
- **Free 1-Page Printable A4 PDF CV Builder (`PrintableCvGenerator`)**:
  - Generates a crisp, emerald-header A4 PDF resume natively on-device using Android `PdfDocument`—complete with career summary, education/experience grid, skill pills, earned KajKhuji verified badges, and a **deterministic SHA-256 Verification QR Matrix** shared safely via `FileProvider`.
- **Dual-Mode Profile & AI PDF CV Parser**: Choose between zero-typing **Guided Visual Skill Cards** or **Magic-Byte Verified PDF CV Upload (`<= 2 MB`)** parsed into structured bilingual profile fields via Gemini AI.

---

## 9. Pure Kotlin Multi-Module Architecture

![KajKhuji Clean Kotlin Multi-Module Architecture](docs/images/kajkhuji-architecture.jpg)

Built 100% in **Kotlin 2.x** with clean separation between cross-platform domain rules and the native Android Jetpack Compose application:

```text
KajKhuji/
├── shared/                                  # Pure Kotlin Multiplatform Domain Core
│   └── src/commonMain/kotlin/com/kajkhujibd/shared/
│       ├── domain/                          # MatchScoreCalculator, PlatformLawEngine (Privacy & Ghost Rules)
│       ├── geo/                             # BangladeshLocations (8 Divisions → 64 Districts → Thanas)
│       ├── i18n/                            # AppLanguage (EN / BN)
│       ├── model/                           # DomainEnums, ApiDtos, ApiResponse
│       └── validation/                      # BangladeshValidators (BD Phone, Trade License/e-TIN, PIN, Salary)
├── app/                                     # Native Android Jetpack Compose Material 3 App
│   └── src/main/kotlin/com/kajkhujibd/app/
│       ├── data/ai/                         # KajKhujiAiService (Firebase AI Logic — gemini-3.8-flash)
│       ├── data/cv/                         # PrintableCvGenerator (Native A4 PdfDocument + QR Matrix)
│       ├── data/local/                      # OfflineCircularDatabase (Room + SQLCipher encrypted cache)
│       ├── data/remote/                     # KajKhujiRepository, FirestoreModels, FirestoreErrorHandler
│       ├── security/                        # E2eeCryptoManager, PdfSanitizer, TinkEncryptedStore, AppCheckInit
│       ├── viewmodel/                       # KajKhujiViewModel (Lifecycle-safe StateFlows & Coroutines)
│       └── ui/
│           ├── auth/                        # AuthScreen (Credential Manager Google Sign-In)
│           ├── seeker/                      # JobDiscoveryScreen, ApplicationsAndQuizScreen, SeekerProfileScreen
│           ├── network/                     # CareerFeedScreen, ProfessionalNetworkScreen
│           ├── employer/                    # EmployerWorkspaceScreen (KYC, AI JD Studio, ATS)
│           ├── admin/                       # SuperAdminScreen (KYC Queue, Govt Publisher, Scam Freeze, Audit)
│           ├── chat/                        # E2eeChatScreen (ECDH + AES-256-GCM encrypted messaging)
│           ├── components/                  # KajKhujiTopBar, BrandLogoMark, SalaryPill, LocationPicker
│           └── theme/                       # Material 3 Emerald/Ivory Theme + Local Bundled Fonts
├── firestore.rules                          # Zero-trust Firestore Security Rules (RBAC + Schema Validation)
├── firestore.test.js                        # Automated Local Firestore Emulator Security Rule Test Suite
└── firebase-blueprint.json                  # Canonical Entity & Collection Schema Blueprint
```

---

## 10. Zero-Trust Security, Privacy Shield & E2EE Flow

![KajKhuji Zero-Trust Security and E2EE Encryption Flow](docs/images/kajkhuji-security-flow.jpg)

Security is enforced across transport, storage, authentication, file ingestion, and messaging layers:

- **Google Sign-In Only (Jetpack Credential Manager)**: Exclusive `GetSignInWithGoogleOption` interactive sign-in and separate `GetGoogleIdOption` silent returning sign-in; zero anonymous or insecure password fallbacks.
- **True End-to-End Encrypted Messaging (`E2eeCryptoManager`)**:
  - Generates per-user **EC P-256 (`secp256r1`)** identity key pairs stored locally via hardware-backed **Google Tink AES256-GCM + Android Keystore + Jetpack DataStore** (no deprecated `EncryptedSharedPreferences`).
  - Derives per-application symmetric keys via **ECDH + HKDF-SHA256**, encrypts every message with **AES-256-GCM (12-byte random IV + conversation AAD)**, and signs payloads with **ECDSA-SHA256**.
  - Supports zero-knowledge multi-device key backup wrapped with a user-chosen **6-digit Security PIN** using **PBKDF2-HMAC-SHA256 (100,000 iterations)** while rejecting weak sequences (`123456`, `000000`).
- **Sensitive Screen Protection (`SecureScreenEffect`)**: Applies `FLAG_SECURE` on E2EE Chat and PIN entry screens to block screenshots and screen capture.
- **PDF Magic-Byte & Malware Sanitizer (`PdfSanitizer`)**: Strictly enforces size caps (`<= 2 MB` CVs), verifies `%PDF-` binary headers, and blocks embedded `/JavaScript`, `/Launch`, `/RichMedia`, and `/EmbeddedFile` payloads before AI extraction.
- **Zero-Trust Firestore Rules (`firestore.rules`)**: Default-deny posture with strict ownership checks, participant-scoped application/chat access, immutable audit/timeline records, isolated PII vault (`users/{uid}/private_info/contact`), and verified automated emulator test coverage (`firestore.test.js`).
- **Firebase App Check**: Configured in `MainActivity.onCreate()` before UI or ViewModel initialization to protect AI Logic and backend calls without hardcoding API keys.

---

## Tech Stack Summary

| Layer | Technology |
|---|---|
| **Language** | 100% Pure Kotlin 2.x (JVM + Android + KMP `:shared`) |
| **UI & Design** | Jetpack Compose, Material Design 3, Edge-to-Edge, Adaptive `NavigationBar` / `NavigationRail` |
| **Typography** | Locally bundled Google Fonts (`Plus Jakarta Sans`, `Noto Sans Bengali`, `JetBrains Mono`) |
| **Cloud Backend** | Firebase Authentication (Google Sign-In via Credential Manager), Cloud Firestore Enterprise |
| **AI Features** | Firebase AI Logic (`gemini-3.8-flash` structured JSON schema) + Firebase App Check |
| **Local Persistence** | Room + SQLCipher (encrypted offline circulars), Jetpack DataStore + Google Tink (secure prefs) |
| **Cryptography** | EC P-256 ECDH, HKDF-SHA256, AES-256-GCM, ECDSA-SHA256, PBKDF2-HMAC-SHA256 |
| **Document Engine** | Native Android `PdfDocument` A4 CV Generator + `FileProvider` + Chrome Custom Tabs |

---

## Build, Run & Verification

### Prerequisites
- **JDK 21** and **Android SDK 36** (`minSdk = 26`, `targetSdk = 35`)
- Firebase project configuration (`app/google-services.json` and `app/src/main/res/values/firebase_applet_config.xml`) — kept out of version control for security; connect your Firebase project with Google Sign-In, Firestore, and Firebase AI Logic enabled.
- Optional third-party integration environment placeholders are documented in `.env.example` (never hardcode secrets in source code).

### Build & Test Commands

```bash
# 1. Run pure Kotlin shared domain, salary law, match score & validator unit tests
gradle :shared:jvmTest

# 2. Build the signed debug APK (output: app/build/outputs/apk/debug/app-debug.apk)
gradle :app:assembleDebug

# 3. Run zero-trust Firestore security rule tests against the local emulator
firebase emulators:exec --only firestore --project demo-no-project \
  'FIRESTORE_EMULATOR_HOST="127.0.0.1:8085" node --test firestore.test.js'
```

---

## License

This project is licensed under the terms of the [LICENSE](LICENSE) file in this repository.
