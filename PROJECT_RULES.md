# KajKhuji (কাজখুঁজি) — Pure Kotlin Native Android App Rules

> **STRICT CONSTITUTION — 100% PURE KOTLIN NATIVE ANDROID APP ONLY**  
> Build **KajKhuji (`com.kajkhujibd.app` / `kajkhujibd.com`)** as a complete, production-grade Native Kotlin Android Application (`androidApp` + `shared` Kotlin core) using strictly Kotlin 2.x.

## 1. Strict Rules
- **Only Pure Kotlin Android App**: Zero React, Next.js, TypeScript, Node.js, Java source files, Python, or web portal code. Every source file is 100% idiomatic Kotlin 2.x.
- **Zero Placeholders**: Zero `// TODO`, zero stub methods, zero mock placeholders in UI or security logic.
- **16GB RAM Optimization**: `-Xmx2048m` Gradle/Kotlin daemons, parallel builds, build & configuration cache, KSP2, physical USB Android debugging (API 26–35), R8 full mode shrinking keeping release APK/AAB under 15 MB.

## 2. Six Non-Negotiable Platform Laws
1. **Mandatory Numeric Salary Law**: Reject private jobs lacking `salaryMinBdt > 0` and `salaryMaxBdt >= salaryMinBdt`. "Negotiable" without bounds is strictly forbidden.
2. **Verified Employers Only**: Companies require Legal Name, Physical Division/District/Thana/Street Address, and Trade License or NBR e-TIN document (`VERIFIED_BADGE`) before publishing jobs.
3. **Real-Time 5-Stage Tracker (Zero Black Hole)**: `APPLIED -> CV_VIEWED -> SHORTLISTED -> INTERVIEW_SCHEDULED -> OFFERED | REJECTED`. Employer opening candidate CV triggers `CV_VIEWED` atomically with UTC timestamp & push notification.
4. **Candidate Privacy Shield**: Phone, email, and E2EE messaging stay strictly masked/locked until `SHORTLISTED`, `INTERVIEW_SCHEDULED`, or `OFFERED`.
5. **14-Day Ghost-Job Protection**: Unread `APPLIED` submissions >14 days old pause/demote the job (`PAUSED_GHOST_RULE`) and reduce `hrResponseRatePercent`.
6. **Commute-Smart Location Filtering**: Complete 8 Divisions -> 64 Districts -> Exact Thana/Area + `ON_SITE`, `HYBRID`, `REMOTE_BD`, `REMOTE_GLOBAL`.

## 3. 2026 Android Security Requirements
- **NO `EncryptedSharedPreferences`**: Use **Google Tink (`AndroidKeysetManager` + `Aead`) + Android Keystore** wired to **Jetpack DataStore** (`kotlinx.serialization.protobuf`).
- **Offline Encrypted DB**: **Room + SQLCipher** (`net.zetetic:sqlcipher-android`) 256-bit AES encryption.
- **Network & Integrity**: Ktor Client (OkHttp) with TLS 1.3 + SHA-256 Certificate Pinning + mutex-locked 401 token refresh + Google Play Integrity attestation.
- **Screen & Auth Hardening**: `FLAG_SECURE` + `setHideOverlayWindows(true)` + Class 3 `BiometricPrompt` + Chrome Custom Tabs for SSLCommerz/bKash checkout with server status verification.
- **True E2EE**: X25519 + Ed25519 + HKDF-SHA256 + AES-256-GCM + 6-digit PIN PBKDF2-HMAC-SHA256 backup key wrapping.
