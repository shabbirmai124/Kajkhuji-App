package com.kajkhujibd.app.data.remote

import android.content.Context
import android.os.Build
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import com.kajkhujibd.app.R
import com.kajkhujibd.app.security.E2eeCipherPayload
import com.kajkhujibd.shared.domain.PlatformLawEngine
import com.kajkhujibd.shared.model.ApplicationStage
import com.kajkhujibd.shared.model.CompanyVerificationStatus
import com.kajkhujibd.shared.model.JobSourceType
import com.kajkhujibd.shared.model.JobStatus
import com.kajkhujibd.shared.model.PaymentGateway
import com.kajkhujibd.shared.model.PaymentProductType
import com.kajkhujibd.shared.model.UserRole
import com.kajkhujibd.shared.validation.BangladeshValidators
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.UUID

const val BOOTSTRAP_ADMIN_EMAIL = "mdshabbirmia516@gmail.com"

/**
 * Authenticated Firestore Repository for KajKhuji.
 * Always connects to the provisioned enterprise database ID (R.string.firestore_database_id).
 */
class KajKhujiRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    fun isCurrentUserAdmin(): Boolean {
        val user = auth.currentUser ?: return false
        return user.isEmailVerified && user.email.equals(BOOTSTRAP_ADMIN_EMAIL, ignoreCase = true)
    }

    private fun <T> Flow<T>.logAndRethrow(uid: String, op: OperationType, path: String): Flow<T> =
        this.catch { error ->
            val fsErr = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (fsErr == null && error is CancellationException) throw error
            val toLog = fsErr ?: (error as? Exception)
            if (toLog != null && auth.currentUser?.uid == uid) {
                handleFirestoreError(toLog, op, path)
            }
            throw error
        }

    // --- Account, PII, E2EE Keys & Sessions ---

    suspend fun ensureUserAccountInitialized(
        displayName: String,
        email: String,
        preferredLanguage: String,
        publicKeyBase64: String,
        deviceSessionId: String
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        return try {
            val userRef = db.collection("users").document(uid)
            val snap = userRef.get().await()
            val safeName = displayName.trim().ifBlank { "KajKhuji Member" }.take(120)
            if (!snap.exists()) {
                val initialRole = if (isCurrentUserAdmin()) "SUPER_ADMIN" else "SEEKER"
                val userPayload = mapOf(
                    "userId" to uid,
                    "role" to initialRole,
                    "displayNameEn" to safeName,
                    "displayNameBn" to safeName,
                    "preferredLanguage" to preferredLanguage,
                    "publicIdentityKey" to publicKeyBase64.take(512),
                    "publicSigningKey" to publicKeyBase64.take(512),
                    "banned" to false,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                userRef.set(userPayload).await()
            } else if (publicKeyBase64.isNotBlank() && snap.getString("publicIdentityKey").isNullOrBlank()) {
                userRef.update(
                    mapOf(
                        "publicIdentityKey" to publicKeyBase64.take(512),
                        "publicSigningKey" to publicKeyBase64.take(512),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            // Ensure isolated PII doc
            val piiRef = userRef.collection("private_info").document("contact")
            if (!piiRef.get().await().exists()) {
                piiRef.set(
                    mapOf(
                        "userId" to uid,
                        "phoneNumber" to "",
                        "email" to email.take(160),
                        "securityPinConfigured" to false,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            // Register active device session for remote revocation
            val safeSessId = deviceSessionId.replace(Regex("[^a-zA-Z0-9_\\-]"), "").take(64).ifBlank { "android_main" }
            val sessionRef = userRef.collection("sessions").document(safeSessId)
            val deviceName = "${Build.MANUFACTURER} ${Build.MODEL}".trim().take(120).ifBlank { "Android Device" }
            if (!sessionRef.get().await().exists()) {
                sessionRef.set(
                    mapOf(
                        "userId" to uid,
                        "deviceName" to deviceName,
                        "platform" to "Android ${Build.VERSION.RELEASE}",
                        "revoked" to false,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "users/$uid")
            Result.failure(e)
        }
    }

    fun observeUserAccount(uid: String): Flow<UserAccountDoc?> = flow {
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid).snapshots()
                .map { it.toObject(UserAccountDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logAndRethrow(uid, OperationType.GET, path)
        )
    }

    fun observePrivateInfo(uid: String): Flow<UserPrivateInfoDoc?> = flow {
        val path = "users/$uid/private_info/contact"
        emitAll(
            db.collection("users").document(uid).collection("private_info").document("contact")
                .snapshots()
                .map { it.toObject(UserPrivateInfoDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logAndRethrow(uid, OperationType.GET, path)
        )
    }

    fun observeDeviceSessions(uid: String): Flow<List<UserDeviceSessionDoc>> = flow {
        val path = "users/$uid/sessions"
        emitAll(
            db.collection("users").document(uid).collection("sessions")
                .snapshots()
                .map { it.toObjects(UserDeviceSessionDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logAndRethrow(uid, OperationType.LIST, path)
        )
    }

    suspend fun revokeDeviceSession(sessionId: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid/sessions/$sessionId"
        return try {
            db.collection("users").document(uid).collection("sessions").document(sessionId)
                .update(mapOf("revoked" to true, "updatedAt" to FieldValue.serverTimestamp()))
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun savePhoneAndPinBackup(
        phoneNumber: String,
        email: String,
        encryptedKeyBlob: String?,
        keySalt: String?,
        publicKeyBase64: String?
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        return try {
            val normalizedPhone = if (phoneNumber.isBlank()) {
                ""
            } else {
                val res = BangladeshValidators.normalizeAndValidateBdPhone(phoneNumber)
                if (!res.isValid) return Result.failure(IllegalArgumentException(res.errorEn ?: "Invalid BD phone"))
                res.normalizedValue.orEmpty()
            }
            val piiRef = db.collection("users").document(uid).collection("private_info").document("contact")
            val exists = piiRef.get().await().exists()
            if (exists) {
                piiRef.update(
                    mapOf(
                        "phoneNumber" to normalizedPhone,
                        "email" to email.trim().take(160),
                        "securityPinConfigured" to (!encryptedKeyBlob.isNullOrBlank()),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                piiRef.set(
                    mapOf(
                        "userId" to uid,
                        "phoneNumber" to normalizedPhone,
                        "email" to email.trim().take(160),
                        "securityPinConfigured" to (!encryptedKeyBlob.isNullOrBlank()),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            if (!encryptedKeyBlob.isNullOrBlank() && !keySalt.isNullOrBlank()) {
                val userUpdate = mutableMapOf<String, Any>(
                    "encryptedKeyBackupBlob" to encryptedKeyBlob.take(4096),
                    "keyBackupSalt" to keySalt.take(256),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (!publicKeyBase64.isNullOrBlank()) {
                    userUpdate["publicIdentityKey"] = publicKeyBase64.take(512)
                    userUpdate["publicSigningKey"] = publicKeyBase64.take(512)
                }
                db.collection("users").document(uid).update(userUpdate).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "users/$uid/private_info/contact")
            Result.failure(e)
        }
    }

    // --- Seeker Profile, Skill Badges & Saved Alerts ---

    fun observeSeekerProfile(uid: String): Flow<SeekerProfileDoc?> = flow {
        val path = "users/$uid/seeker_profile/main"
        emitAll(
            db.collection("users").document(uid).collection("seeker_profile").document("main")
                .snapshots()
                .map { it.toObject(SeekerProfileDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logAndRethrow(uid, OperationType.GET, path)
        )
    }

    suspend fun saveSeekerProfile(
        profile: SeekerProfileDoc,
        earnedBadgeTitles: List<String> = emptyList()
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid/seeker_profile/main"
        return try {
            val docRef = db.collection("users").document(uid).collection("seeker_profile").document("main")
            val exists = docRef.get().await().exists()
            val cleanedSkills = profile.skills.map { it.trim() }.filter { it.isNotBlank() }.distinct().take(25)
            val cleanedBadges = earnedBadgeTitles.map { it.trim() }.filter { it.isNotBlank() }.distinct().take(10)
            val completeness = computeProfileCompleteness(profile, cleanedSkills)
            val fields = mutableMapOf<String, Any>(
                "fullNameEn" to profile.fullNameEn.trim().ifBlank { "KajKhuji Candidate" }.take(120),
                "fullNameBn" to profile.fullNameBn.trim().take(120),
                "headlineEn" to profile.headlineEn.trim().take(140),
                "headlineBn" to profile.headlineBn.trim().take(140),
                "currentCompany" to profile.currentCompany.trim().take(120),
                "openToWork" to profile.openToWork,
                "profileMode" to profile.profileMode,
                "division" to profile.division.ifBlank { "Dhaka" }.take(60),
                "district" to profile.district.ifBlank { "Dhaka" }.take(60),
                "thanaArea" to profile.thanaArea.ifBlank { "Mirpur" }.take(80),
                "highestEducation" to profile.highestEducation,
                "institutionName" to profile.institutionName.trim().take(160),
                "cgpaOrGrade" to profile.cgpaOrGrade.trim().take(40),
                "totalExperienceMonths" to profile.totalExperienceMonths.coerceIn(0, 600),
                "expectedSalaryMinBdt" to profile.expectedSalaryMinBdt.coerceIn(0, 5_000_000),
                "skills" to cleanedSkills,
                "portfolioUrl" to profile.portfolioUrl.trim().take(300),
                "cvSummaryText" to profile.cvSummaryText.trim().take(4000),
                "cvFileName" to profile.cvFileName.trim().take(160),
                "completenessPercent" to completeness,
                "discoverable" to profile.discoverable,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (exists) {
                docRef.update(fields).await()
            } else {
                fields["userId"] = uid
                fields["createdAt"] = FieldValue.serverTimestamp()
                docRef.set(fields).await()
            }

            // Sync or remove LinkedIn-style zero-PII public professional card based on discoverability
            val pubRef = db.collection("public_profiles").document(uid)
            val pubSnap = pubRef.get().await()
            if (profile.discoverable) {
                val headlineDefault = profile.headlineEn.trim().ifBlank {
                    cleanedSkills.take(3).joinToString(" • ").ifBlank { "KajKhuji Professional • Bangladesh" }
                }.take(140)
                val existingBadges = (pubSnap.get("badgeTitles") as? List<*>)
                    ?.mapNotNull { it as? String }
                    .orEmpty()
                val mergedBadges = (cleanedBadges + existingBadges).distinct().take(10)
                val pubFields = mutableMapOf<String, Any>(
                    "fullNameEn" to profile.fullNameEn.trim().ifBlank { "KajKhuji Member" }.take(120),
                    "fullNameBn" to profile.fullNameBn.trim().take(120),
                    "headlineEn" to headlineDefault,
                    "headlineBn" to profile.headlineBn.trim().ifBlank { headlineDefault }.take(140),
                    "currentCompany" to profile.currentCompany.trim().take(120),
                    "division" to profile.division.ifBlank { "Dhaka" }.take(60),
                    "district" to profile.district.ifBlank { "Dhaka" }.take(60),
                    "thanaArea" to profile.thanaArea.ifBlank { "Mirpur" }.take(80),
                    "highestEducation" to profile.highestEducation,
                    "totalExperienceMonths" to profile.totalExperienceMonths.coerceIn(0, 600),
                    "skills" to cleanedSkills,
                    "badgeTitles" to mergedBadges,
                    "openToWork" to profile.openToWork,
                    "verifiedMember" to true,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (pubSnap.exists()) {
                    pubRef.update(pubFields).await()
                } else {
                    pubFields["userId"] = uid
                    pubFields["endorsementCount"] = 0
                    pubFields["createdAt"] = FieldValue.serverTimestamp()
                    pubRef.set(pubFields).await()
                }
            } else if (pubSnap.exists()) {
                pubRef.delete().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    private fun computeProfileCompleteness(p: SeekerProfileDoc, skills: List<String>): Int {
        var score = 20
        if (p.fullNameEn.isNotBlank()) score += 15
        if (p.thanaArea.isNotBlank()) score += 15
        if (p.institutionName.isNotBlank() || p.profileMode == "MASS_MARKET") score += 15
        if (p.expectedSalaryMinBdt > 0) score += 10
        if (skills.size >= 2) score += 15
        if (p.cvSummaryText.isNotBlank() || p.cvFileName.isNotBlank()) score += 10
        return score.coerceIn(0, 100)
    }

    fun observeSkillBadges(uid: String): Flow<List<SkillBadgeDoc>> = flow {
        val path = "users/$uid/skill_badges"
        emitAll(
            db.collection("users").document(uid).collection("skill_badges")
                .snapshots()
                .map { it.toObjects(SkillBadgeDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logAndRethrow(uid, OperationType.LIST, path)
        )
    }

    suspend fun recordSkillQuizAttempt(
        skillSlug: String,
        titleEn: String,
        titleBn: String,
        scorePercent: Int,
        passed: Boolean
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val safeSlug = skillSlug.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(80)
        val path = "users/$uid/skill_badges/$safeSlug"
        return try {
            val docRef = db.collection("users").document(uid).collection("skill_badges").document(safeSlug)
            val exists = docRef.get().await().exists()
            val cooldownMs = if (passed) 0L else System.currentTimeMillis() + 30L * 24L * 60L * 60L * 1000L
            if (exists) {
                docRef.update(
                    mapOf(
                        "scorePercent" to scorePercent.coerceIn(0, 100),
                        "passed" to passed,
                        "cooldownUntilEpochMs" to cooldownMs,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "skillSlug" to safeSlug,
                        "badgeTitleEn" to titleEn.take(120),
                        "badgeTitleBn" to titleBn.take(120),
                        "scorePercent" to scorePercent.coerceIn(0, 100),
                        "passed" to passed,
                        "cooldownUntilEpochMs" to cooldownMs,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            // Mirror newly earned verified badge onto public professional directory card if active
            if (passed) {
                runCatching {
                    val pubRef = db.collection("public_profiles").document(uid)
                    val pubSnap = pubRef.get().await()
                    if (pubSnap.exists()) {
                        val existing = (pubSnap.get("badgeTitles") as? List<*>)
                            ?.mapNotNull { it as? String }
                            .orEmpty()
                        val updatedBadges = (existing + titleEn.trim().take(120)).distinct().take(10)
                        pubRef.update(
                            mapOf(
                                "badgeTitles" to updatedBadges,
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        ).await()
                    }
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    fun observeSavedAlerts(uid: String): Flow<List<SavedAlertDoc>> = flow {
        val path = "users/$uid/saved_alerts"
        emitAll(
            db.collection("users").document(uid).collection("saved_alerts")
                .snapshots()
                .map { it.toObjects(SavedAlertDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logAndRethrow(uid, OperationType.LIST, path)
        )
    }

    suspend fun createSavedAlert(
        label: String,
        keyword: String,
        district: String,
        thanaArea: String,
        category: String,
        minSalaryBdt: Int,
        fresherOnly: Boolean
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val alertId = "alrt_" + UUID.randomUUID().toString().replace("-", "").take(12)
        val path = "users/$uid/saved_alerts/$alertId"
        return try {
            db.collection("users").document(uid).collection("saved_alerts").document(alertId)
                .set(
                    mapOf(
                        "userId" to uid,
                        "label" to label.trim().ifBlank { "Custom Alert" }.take(120),
                        "keyword" to keyword.trim().take(120),
                        "district" to district.trim().take(60),
                        "thanaArea" to thanaArea.trim().take(80),
                        "category" to category.take(60),
                        "minSalaryBdt" to minSalaryBdt.coerceIn(0, 5_000_000),
                        "fresherOnly" to fresherOnly,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteSavedAlert(alertId: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid/saved_alerts/$alertId"
        return try {
            db.collection("users").document(uid).collection("saved_alerts").document(alertId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- Companies (Law 2: Zero Anonymous Employers) ---

    fun observeMyCompanies(uid: String): Flow<List<CompanyDoc>> = flow {
        val path = "companies"
        emitAll(
            db.collection("companies")
                .whereEqualTo("ownerUserId", uid)
                .snapshots()
                .map { it.toObjects(CompanyDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logAndRethrow(uid, OperationType.LIST, path)
        )
    }

    fun observeAllCompaniesForAdmin(uid: String): Flow<List<CompanyDoc>> = flow {
        val path = "companies"
        emitAll(
            db.collection("companies")
                .snapshots()
                .map { it.toObjects(CompanyDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logAndRethrow(uid, OperationType.LIST, path)
        )
    }

    suspend fun submitCompanyVerification(
        companyNameEn: String,
        companyNameBn: String,
        industry: String,
        companySize: String,
        division: String,
        district: String,
        thanaArea: String,
        streetAddress: String,
        contactPersonName: String,
        tradeLicenseNumber: String,
        etinNumber: String,
        licenseDocName: String
    ): Result<String> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        if (companyNameEn.trim().length < 2) {
            return Result.failure(IllegalArgumentException("Company name must be at least 2 characters."))
        }
        if (streetAddress.trim().length < 5) {
            return Result.failure(IllegalArgumentException("Full office street address (min 5 characters) is required."))
        }
        if (contactPersonName.trim().length < 2) {
            return Result.failure(IllegalArgumentException("Authorized HR contact person name is required."))
        }
        val tlCheck = BangladeshValidators.validateTradeLicenseOrEtin(tradeLicenseNumber, etinNumber)
        if (!tlCheck.isValid) {
            return Result.failure(IllegalArgumentException(tlCheck.errorEn ?: "Valid Trade License or e-TIN required"))
        }
        val effectiveTradeLicense = tradeLicenseNumber.trim().ifBlank { "ETIN-${etinNumber.trim()}" }.take(80)
        val companyId = "comp_" + UUID.randomUUID().toString().replace("-", "").take(12)
        val path = "companies/$companyId"
        return try {
            val payload = mapOf(
                "ownerUserId" to uid,
                "companyNameEn" to companyNameEn.trim().take(160),
                "companyNameBn" to companyNameBn.trim().ifBlank { companyNameEn.trim() }.take(160),
                "slug" to BangladeshValidators.toSeoSlug(companyNameEn, companyId).take(120),
                "industry" to industry.trim().ifBlank { "General Business" }.take(80),
                "companySize" to companySize.trim().ifBlank { "11-50" }.take(40),
                "division" to division.trim().take(60),
                "district" to district.trim().take(60),
                "thanaArea" to thanaArea.trim().take(80),
                "streetAddress" to streetAddress.trim().take(300),
                "contactPersonName" to contactPersonName.trim().take(120),
                "tradeLicenseNumber" to effectiveTradeLicense,
                "etinNumber" to etinNumber.trim().take(20),
                "licenseDocName" to licenseDocName.trim().ifBlank { "trade_license.pdf" }.take(160),
                "verificationStatus" to CompanyVerificationStatus.PENDING_REVIEW.name,
                "hrResponseRatePercent" to 100,
                "hrLastActiveEpochMs" to System.currentTimeMillis(),
                "proPlanActive" to false,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("companies").document(companyId).set(payload).await()
            appendAuditLog("COMPANY_SUBMITTED", companyId, "Submitted Trade License verification for $companyNameEn", "EMPLOYER")
            Result.success(companyId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminVerifyCompany(
        companyId: String,
        newStatus: CompanyVerificationStatus,
        reason: String = ""
    ): Result<Unit> {
        val path = "companies/$companyId"
        return try {
            requireUserId()
            db.collection("companies").document(companyId).update(
                mapOf(
                    "verificationStatus" to newStatus.name,
                    "rejectionReason" to reason.trim().take(400),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            appendAuditLog("COMPANY_${newStatus.name}", companyId, "Admin updated company status to ${newStatus.name}", "SUPER_ADMIN")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- Jobs (Law 1: Numeric Salary, Law 2: Verified Employer, Law 5: 14-Day Ghost-Job Protection) ---

    fun observePublishedJobs(uid: String): Flow<List<JobDoc>> = flow {
        val path = "jobs"
        emitAll(
            db.collection("jobs")
                .whereEqualTo("status", JobStatus.PUBLISHED.name)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(JobDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedWith(
                            compareByDescending<JobDoc> { it.featuredBoosted }
                                .thenByDescending { it.createdAt?.seconds ?: 0L }
                        )
                }
                .logAndRethrow(uid, OperationType.LIST, path)
        )
    }

    fun observeMyEmployerJobs(uid: String): Flow<List<JobDoc>> = flow {
        val path = "jobs"
        emitAll(
            db.collection("jobs")
                .whereEqualTo("ownerUserId", uid)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(JobDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .logAndRethrow(uid, OperationType.LIST, path)
        )
    }

    fun observeAllJobsForAdmin(uid: String): Flow<List<JobDoc>> = flow {
        val path = "jobs"
        emitAll(
            db.collection("jobs")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(JobDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .logAndRethrow(uid, OperationType.LIST, path)
        )
    }

    suspend fun createEmployerJob(
        company: CompanyDoc,
        titleEn: String,
        titleBn: String,
        category: String,
        workplaceType: String,
        employmentType: String,
        division: String,
        district: String,
        thanaArea: String,
        salaryMinBdt: Int,
        salaryMaxBdt: Int,
        currency: String,
        salaryPeriod: String,
        minExperienceMonths: Int,
        fresherFriendly: Boolean,
        vacancies: Int,
        descriptionEn: String,
        descriptionBn: String,
        requiredSkills: List<String>,
        screeningQuestions: List<String>,
        deadlineDays: Int
    ): Result<String> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        if (titleEn.trim().length < 3) {
            return Result.failure(IllegalArgumentException("Job title must be at least 3 characters."))
        }
        if (descriptionEn.trim().length < 10) {
            return Result.failure(IllegalArgumentException("Job description must be at least 10 characters."))
        }
        // Enforce Law 1: Mandatory Numeric Salary
        val salaryCheck = BangladeshValidators.validateMandatorySalary(salaryMinBdt, salaryMaxBdt, titleEn)
        if (!salaryCheck.isValid) {
            return Result.failure(IllegalArgumentException(salaryCheck.errorEn ?: "Numeric salary required"))
        }
        val isVerified = company.verificationStatus == CompanyVerificationStatus.VERIFIED_BADGE.name
        val status = if (isVerified) JobStatus.PUBLISHED.name else JobStatus.PENDING_APPROVAL.name
        val jobId = "job_" + UUID.randomUUID().toString().replace("-", "").take(12)
        val path = "jobs/$jobId"
        val deadlineMs = System.currentTimeMillis() + deadlineDays.coerceIn(1, 45).toLong() * 86_400_000L

        return try {
            val payload = mapOf(
                "ownerUserId" to uid,
                "companyId" to company.id,
                "companyNameEn" to company.companyNameEn.take(160),
                "companyNameBn" to company.companyNameBn.take(160),
                "companyVerified" to isVerified,
                "hrResponseRatePercent" to company.hrResponseRatePercent.coerceIn(0, 100),
                "sourceType" to JobSourceType.DIRECT_EMPLOYER.name,
                "titleEn" to titleEn.trim().take(180),
                "titleBn" to titleBn.trim().ifBlank { titleEn.trim() }.take(180),
                "slug" to BangladeshValidators.toSeoSlug(titleEn, jobId).take(160),
                "category" to category.take(60),
                "workplaceType" to workplaceType,
                "employmentType" to employmentType,
                "division" to division.take(60),
                "district" to district.take(60),
                "thanaArea" to thanaArea.take(80),
                "salaryMinBdt" to salaryMinBdt,
                "salaryMaxBdt" to salaryMaxBdt,
                "currency" to currency,
                "salaryPeriod" to salaryPeriod,
                "minExperienceMonths" to minExperienceMonths.coerceIn(0, 360),
                "fresherFriendly" to fresherFriendly,
                "vacancies" to vacancies.coerceIn(1, 5000),
                "descriptionEn" to descriptionEn.trim().take(6000),
                "descriptionBn" to descriptionBn.trim().ifBlank { descriptionEn.trim() }.take(6000),
                "requiredSkills" to requiredSkills.map { it.trim() }.filter { it.isNotBlank() }.take(20),
                "screeningQuestions" to screeningQuestions.map { it.trim() }.filter { it.isNotBlank() }.take(3),
                "featuredBoosted" to false,
                "status" to status,
                "deadlineEpochMs" to deadlineMs,
                "unreadAppliedAgeDays" to 0,
                "scamReportCount" to 0,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("jobs").document(jobId).set(payload).await()
            appendAuditLog("JOB_CREATED", jobId, "Created job '$titleEn' ($status)", "EMPLOYER")
            Result.success(jobId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun publishGovtBankCircular(
        titleEn: String,
        titleBn: String,
        organizationEn: String,
        organizationBn: String,
        division: String,
        district: String,
        thanaArea: String,
        salaryMinBdt: Int,
        salaryMaxBdt: Int,
        vacancies: Int,
        circularRefNo: String,
        officialPortalUrl: String,
        ageLimit: String,
        applicationFeeBdt: Int,
        descriptionEn: String,
        descriptionBn: String,
        deadlineDays: Int
    ): Result<String> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        if (titleEn.trim().length < 3) {
            return Result.failure(IllegalArgumentException("Circular title must be at least 3 characters."))
        }
        if (organizationEn.trim().length < 2) {
            return Result.failure(IllegalArgumentException("Organization / Ministry name is required."))
        }
        if (descriptionEn.trim().length < 10) {
            return Result.failure(IllegalArgumentException("Circular summary must be at least 10 characters."))
        }
        val jobId = "govt_" + UUID.randomUUID().toString().replace("-", "").take(12)
        val path = "jobs/$jobId"
        val deadlineMs = System.currentTimeMillis() + deadlineDays.coerceIn(1, 90).toLong() * 86_400_000L
        return try {
            val payload = mapOf(
                "ownerUserId" to uid,
                "companyId" to "govt_bd_official",
                "companyNameEn" to organizationEn.trim().take(160),
                "companyNameBn" to organizationBn.trim().ifBlank { organizationEn.trim() }.take(160),
                "companyVerified" to true,
                "hrResponseRatePercent" to 100,
                "sourceType" to JobSourceType.GOVT_BANK_CIRCULAR.name,
                "titleEn" to titleEn.trim().take(180),
                "titleBn" to titleBn.trim().ifBlank { titleEn.trim() }.take(180),
                "slug" to BangladeshValidators.toSeoSlug(titleEn, jobId).take(160),
                "category" to "GOVT_BANK",
                "workplaceType" to "ON_SITE",
                "employmentType" to "FULL_TIME",
                "division" to division.take(60),
                "district" to district.take(60),
                "thanaArea" to thanaArea.take(80),
                "salaryMinBdt" to salaryMinBdt.coerceAtLeast(0),
                "salaryMaxBdt" to salaryMaxBdt.coerceAtLeast(salaryMinBdt),
                "currency" to "BDT",
                "salaryPeriod" to "MONTHLY",
                "minExperienceMonths" to 0,
                "fresherFriendly" to true,
                "vacancies" to vacancies.coerceIn(1, 5000),
                "descriptionEn" to descriptionEn.trim().take(6000),
                "descriptionBn" to descriptionBn.trim().ifBlank { descriptionEn.trim() }.take(6000),
                "requiredSkills" to listOf("Bangladesh Civil Exam", "Bangla", "English", "Analytical Aptitude"),
                "screeningQuestions" to emptyList<String>(),
                "circularReferenceNo" to circularRefNo.trim().take(120),
                "officialPortalUrl" to officialPortalUrl.trim().take(300),
                "ageLimit" to ageLimit.trim().take(80),
                "applicationFeeBdt" to applicationFeeBdt.coerceIn(0, 50000),
                "featuredBoosted" to false,
                "status" to JobStatus.PUBLISHED.name,
                "deadlineEpochMs" to deadlineMs,
                "unreadAppliedAgeDays" to 0,
                "scamReportCount" to 0,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("jobs").document(jobId).set(payload).await()
            appendAuditLog("GOVT_CIRCULAR_PUBLISHED", jobId, "Published Govt/Bank circular: $titleEn", "SUPER_ADMIN")
            Result.success(jobId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    /**
     * Law 5 (14-Day Ghost-Job Protection):
     * Audits employer/admin jobs with unread APPLIED submissions older than 14 days and pauses them.
     */
    suspend fun runGhostJobAuditOnJob(job: JobDoc, simulatedUnreadAgeDays: Int): Result<Unit> {
        val path = "jobs/${job.id}"
        return try {
            requireUserId()
            val shouldPause = simulatedUnreadAgeDays > 14 && job.status == JobStatus.PUBLISHED.name
            val nextStatus = if (shouldPause) JobStatus.PAUSED_GHOST_RULE.name else job.status
            val nextRate = if (shouldPause) (job.hrResponseRatePercent - 20).coerceAtLeast(10) else job.hrResponseRatePercent
            db.collection("jobs").document(job.id).update(
                mapOf(
                    "status" to nextStatus,
                    "unreadAppliedAgeDays" to simulatedUnreadAgeDays.coerceIn(0, 365),
                    "hrResponseRatePercent" to nextRate,
                    "featuredBoosted" to if (shouldPause) false else job.featuredBoosted,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            if (shouldPause) {
                appendAuditLog("GHOST_JOB_PAUSED", job.id, "14-day unread ghost rule paused ${job.titleEn}", "SUPER_ADMIN")
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminUpdateJobStatus(jobId: String, status: JobStatus, companyVerified: Boolean? = null): Result<Unit> {
        val path = "jobs/$jobId"
        return try {
            requireUserId()
            val map = mutableMapOf<String, Any>(
                "status" to status.name,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (companyVerified != null) map["companyVerified"] = companyVerified
            db.collection("jobs").document(jobId).update(map).await()
            appendAuditLog("JOB_STATUS_${status.name}", jobId, "Admin changed job status to ${status.name}", "SUPER_ADMIN")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- Applications (Law 3: 6-Stage Tracker & Law 4: Contact Privacy Shield) ---

    fun observeSeekerApplications(uid: String): Flow<List<ApplicationDoc>> = flow {
        val path = "applications"
        emitAll(
            db.collection("applications")
                .whereEqualTo("seekerUserId", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(ApplicationDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.updatedAt?.seconds ?: 0L }
                }
                .logAndRethrow(uid, OperationType.LIST, path)
        )
    }

    fun observeEmployerApplications(uid: String): Flow<List<ApplicationDoc>> = flow {
        val path = "applications"
        emitAll(
            db.collection("applications")
                .whereEqualTo("employerUserId", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(ApplicationDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.matchScore }
                }
                .logAndRethrow(uid, OperationType.LIST, path)
        )
    }

    suspend fun submitApplication(
        job: JobDoc,
        profile: SeekerProfileDoc,
        privateInfo: UserPrivateInfoDoc?,
        earnedBadges: List<SkillBadgeDoc>,
        matchScore: Int,
        screeningAnswers: List<String>,
        myPublicKeyBase64: String
    ): Result<String> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val appId = "${job.id}_${uid}".replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(128)
        val path = "applications/$appId"
        return try {
            val appRef = db.collection("applications").document(appId)
            if (appRef.get().await().exists()) {
                return Result.failure(IllegalStateException("You have already applied to this job."))
            }

            // Law 4: Mask phone & email strictly at APPLIED stage; unlocked fields stay empty!
            val maskedPhone = PlatformLawEngine.maskPhone(privateInfo?.phoneNumber, ApplicationStage.APPLIED)
            val maskedEmail = PlatformLawEngine.maskEmail(privateInfo?.email ?: auth.currentUser?.email, ApplicationStage.APPLIED)
            val passedBadgeTitles = earnedBadges.filter { it.passed }.map { it.badgeTitleEn }.take(10)

            val payload = mapOf(
                "jobId" to job.id,
                "jobTitleEn" to job.titleEn.take(180),
                "jobTitleBn" to job.titleBn.take(180),
                "companyId" to job.companyId.take(128),
                "companyNameEn" to job.companyNameEn.take(160),
                "companyNameBn" to job.companyNameBn.take(160),
                "companyVerified" to job.companyVerified,
                "employerUserId" to job.ownerUserId,
                "seekerUserId" to uid,
                "candidateNameEn" to profile.fullNameEn.ifBlank { auth.currentUser?.displayName ?: "Candidate" }.take(120),
                "candidateNameBn" to profile.fullNameBn.take(120),
                "candidateDistrict" to profile.district.ifBlank { "Dhaka" }.take(60),
                "candidateThana" to profile.thanaArea.ifBlank { "Mirpur" }.take(80),
                "candidateEducation" to profile.highestEducation.take(40),
                "candidateExperienceMonths" to profile.totalExperienceMonths.coerceIn(0, 600),
                "candidateSkills" to profile.skills.take(25),
                "candidateBadgeTitles" to passedBadgeTitles,
                "candidateCvSummary" to profile.cvSummaryText.ifBlank { "Verified KajKhuji Profile (${profile.highestEducation})" }.take(4000),
                "candidatePhoneMasked" to maskedPhone.take(40),
                "candidateEmailMasked" to maskedEmail.take(120),
                "candidatePhoneUnlocked" to "",
                "candidateEmailUnlocked" to "",
                "candidatePublicKey" to myPublicKeyBase64.take(512),
                "screeningAnswers" to screeningAnswers.map { it.trim().take(200) }.take(3),
                "matchScore" to matchScore.coerceIn(0, 100),
                "currentStage" to ApplicationStage.APPLIED.name,
                "contactUnlocked" to false,
                "candidateConfirmed" to false,
                "hrStarRating" to 0,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            appRef.set(payload).await()
            appendTimelineEntry(
                applicationId = appId,
                seekerUserId = uid,
                employerUserId = job.ownerUserId,
                oldStage = null,
                newStage = ApplicationStage.APPLIED,
                actorRole = UserRole.SEEKER,
                noteEn = "Application submitted with $matchScore% match score",
                noteBn = "$matchScore% ম্যাচ স্কোরসহ আবেদন জমা হয়েছে"
            )
            Result.success(appId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    /**
     * Law 3 (Zero Black Hole): Automatically moves APPLIED -> CV_VIEWED the exact instant HR previews a CV.
     */
    suspend fun markApplicationCvViewed(application: ApplicationDoc): Result<Unit> {
        if (application.currentStage != ApplicationStage.APPLIED.name) return Result.success(Unit)
        val path = "applications/${application.id}"
        return try {
            requireUserId()
            db.collection("applications").document(application.id).update(
                mapOf(
                    "currentStage" to ApplicationStage.CV_VIEWED.name,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            appendTimelineEntry(
                applicationId = application.id,
                seekerUserId = application.seekerUserId,
                employerUserId = application.employerUserId,
                oldStage = ApplicationStage.APPLIED,
                newStage = ApplicationStage.CV_VIEWED,
                actorRole = UserRole.EMPLOYER,
                noteEn = "HR opened and reviewed your CV",
                noteBn = "এইচআর আপনার সিভি দেখেছেন"
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateApplicationStageByEmployer(
        application: ApplicationDoc,
        targetStage: ApplicationStage,
        employerPublicKeyBase64: String,
        politeRejectionReason: String = "",
        interviewType: String = "",
        interviewScheduledAtIso: String = "",
        interviewLocation: String = "",
        hrInternalNote: String? = null,
        hrStarRating: Int? = null
    ): Result<Unit> {
        val path = "applications/${application.id}"
        return try {
            requireUserId()
            val unlockContact = targetStage.isPrivacyShieldUnlocked
            val updates = mutableMapOf<String, Any>(
                "currentStage" to targetStage.name,
                "contactUnlocked" to unlockContact,
                "employerPublicKey" to employerPublicKeyBase64.take(512),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (politeRejectionReason.isNotBlank()) updates["politeRejectionReason"] = politeRejectionReason.take(300)
            if (interviewType.isNotBlank()) updates["interviewType"] = interviewType.take(40)
            if (interviewScheduledAtIso.isNotBlank()) updates["interviewScheduledAtIso"] = interviewScheduledAtIso.take(80)
            if (interviewLocation.isNotBlank()) updates["interviewLocation"] = interviewLocation.take(300)
            if (hrInternalNote != null) updates["hrInternalNote"] = hrInternalNote.take(1000)
            if (hrStarRating != null) updates["hrStarRating"] = hrStarRating.coerceIn(0, 5)

            db.collection("applications").document(application.id).update(updates).await()

            val oldStage = ApplicationStage.entries.firstOrNull { it.name == application.currentStage }
            val (noteEn, noteBn) = when (targetStage) {
                ApplicationStage.SHORTLISTED -> "Shortlisted by HR — Contact & E2EE Chat unlocked" to "শর্টলিস্টেড — যোগাযোগ ও এনক্রিপ্টেড চ্যাট চালু হয়েছে"
                ApplicationStage.INTERVIEW_SCHEDULED -> "Interview scheduled: $interviewScheduledAtIso ($interviewType)" to "ইন্টারভিউ নির্ধারিত: $interviewScheduledAtIso"
                ApplicationStage.OFFERED -> "Congratulations! Job Offer extended" to "অভিনন্দন! চাকরির অফার প্রদান করা হয়েছে"
                ApplicationStage.REJECTED -> "Application closed: ${politeRejectionReason.ifBlank { "Role Filled" }}" to "আবেদন সমাপ্ত: ${politeRejectionReason.ifBlank { "পদটি পূরণ হয়েছে" }}"
                else -> "Stage updated to ${targetStage.name}" to "ধাপ হালনাগাদ হয়েছে"
            }
            appendTimelineEntry(
                applicationId = application.id,
                seekerUserId = application.seekerUserId,
                employerUserId = application.employerUserId,
                oldStage = oldStage,
                newStage = targetStage,
                actorRole = UserRole.EMPLOYER,
                noteEn = noteEn,
                noteBn = noteBn
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun saveEmployerHrNotes(applicationId: String, note: String, starRating: Int): Result<Unit> {
        val path = "applications/$applicationId"
        return try {
            requireUserId()
            db.collection("applications").document(applicationId).update(
                mapOf(
                    "hrInternalNote" to note.take(1000),
                    "hrStarRating" to starRating.coerceIn(0, 5),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun confirmInterviewAndShareContact(
        application: ApplicationDoc,
        phone: String,
        email: String,
        myPublicKeyBase64: String
    ): Result<Unit> {
        val path = "applications/${application.id}"
        return try {
            requireUserId()
            db.collection("applications").document(application.id).update(
                mapOf(
                    "candidateConfirmed" to true,
                    "candidatePhoneUnlocked" to phone.take(40),
                    "candidateEmailUnlocked" to email.take(160),
                    "candidatePublicKey" to myPublicKeyBase64.take(512),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            val activeStage = ApplicationStage.entries.firstOrNull { it.name == application.currentStage }
                ?: ApplicationStage.SHORTLISTED
            val isInterviewStage = activeStage == ApplicationStage.INTERVIEW_SCHEDULED
            appendTimelineEntry(
                applicationId = application.id,
                seekerUserId = application.seekerUserId,
                employerUserId = application.employerUserId,
                oldStage = activeStage,
                newStage = activeStage,
                actorRole = UserRole.SEEKER,
                noteEn = if (isInterviewStage) {
                    "Candidate confirmed interview attendance & released contact"
                } else {
                    "Candidate released verified phone & email to shortlisted HR"
                },
                noteBn = if (isInterviewStage) {
                    "প্রার্থী ইন্টারভিউ উপস্থিতি নিশ্চিত ও যোগাযোগ শেয়ার করেছেন"
                } else {
                    "প্রার্থী শর্টলিস্টেড এইচআর-এর সাথে ফোন ও ইমেইল শেয়ার করেছেন"
                }
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    fun observeTimelineForParticipant(application: ApplicationDoc, uid: String): Flow<List<TimelineLogDoc>> = flow {
        val path = "applications/${application.id}/timeline"
        val filterField = if (application.seekerUserId == uid) "seekerUserId" else "employerUserId"
        emitAll(
            db.collection("applications").document(application.id).collection("timeline")
                .whereEqualTo(filterField, uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(TimelineLogDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.createdAt?.seconds ?: 0L }
                }
                .logAndRethrow(uid, OperationType.LIST, path)
        )
    }

    private suspend fun appendTimelineEntry(
        applicationId: String,
        seekerUserId: String,
        employerUserId: String,
        oldStage: ApplicationStage?,
        newStage: ApplicationStage,
        actorRole: UserRole,
        noteEn: String,
        noteBn: String
    ) {
        val logId = "tl_" + UUID.randomUUID().toString().replace("-", "").take(12)
        val payload = mutableMapOf<String, Any>(
            "seekerUserId" to seekerUserId,
            "employerUserId" to employerUserId,
            "newStage" to newStage.name,
            "actorRole" to actorRole.name,
            "noteEn" to noteEn.take(300),
            "noteBn" to noteBn.take(300),
            "createdAt" to FieldValue.serverTimestamp()
        )
        if (oldStage != null) payload["oldStage"] = oldStage.name
        db.collection("applications").document(applicationId).collection("timeline").document(logId)
            .set(payload).await()
    }

    // --- True E2EE Post-Shortlist Messaging ---

    fun observeEncryptedMessages(application: ApplicationDoc, uid: String): Flow<List<EncryptedMessageDoc>> = flow {
        val path = "applications/${application.id}/messages"
        val filterField = if (application.seekerUserId == uid) "seekerUserId" else "employerUserId"
        emitAll(
            db.collection("applications").document(application.id).collection("messages")
                .whereEqualTo(filterField, uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(EncryptedMessageDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.createdAt?.seconds ?: 0L }
                }
                .logAndRethrow(uid, OperationType.LIST, path)
        )
    }

    suspend fun sendEncryptedMessage(
        application: ApplicationDoc,
        cipherPayload: E2eeCipherPayload
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        if (!application.contactUnlocked) {
            return Result.failure(IllegalStateException("Privacy Shield active: chat unlocks only after SHORTLISTED."))
        }
        val msgId = "msg_" + UUID.randomUUID().toString().replace("-", "").take(14)
        val path = "applications/${application.id}/messages/$msgId"
        return try {
            db.collection("applications").document(application.id).collection("messages").document(msgId)
                .set(
                    mapOf(
                        "seekerUserId" to application.seekerUserId,
                        "employerUserId" to application.employerUserId,
                        "senderUserId" to uid,
                        "ciphertextBase64" to cipherPayload.ciphertextBase64,
                        "ivNonceBase64" to cipherPayload.ivNonceBase64,
                        "senderPublicKeyBase64" to cipherPayload.senderPublicKeyBase64,
                        "signatureBase64" to cipherPayload.signatureBase64,
                        "read" to false,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    // --- Scam Reports ---

    fun observeScamReportsForAdmin(uid: String): Flow<List<ScamReportDoc>> = flow {
        val path = "scam_reports"
        emitAll(
            db.collection("scam_reports")
                .snapshots()
                .map { snap ->
                    snap.toObjects(ScamReportDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .logAndRethrow(uid, OperationType.LIST, path)
        )
    }

    suspend fun submitScamReport(
        job: JobDoc,
        reasonCode: String,
        details: String
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val repId = "scam_" + UUID.randomUUID().toString().replace("-", "").take(12)
        val path = "scam_reports/$repId"
        return try {
            val safeDetails = details.trim().let { raw ->
                when {
                    raw.length >= 5 -> raw
                    raw.isBlank() -> "Reported ($reasonCode): Suspicious job activity"
                    else -> "Reported ($reasonCode): $raw"
                }
            }.take(1000)
            db.collection("scam_reports").document(repId).set(
                mapOf(
                    "jobId" to job.id,
                    "jobTitleEn" to job.titleEn.take(180),
                    "companyNameEn" to job.companyNameEn.take(160),
                    "reporterUserId" to uid,
                    "reasonCode" to reasonCode.take(80),
                    "details" to safeDetails,
                    "status" to "OPEN",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            appendAuditLog("SCAM_REPORTED", job.id, "Scam reported ($reasonCode) on ${job.titleEn}", "SEEKER")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminResolveScamReport(report: ScamReportDoc, freezeJob: Boolean): Result<Unit> {
        val path = "scam_reports/${report.id}"
        return try {
            requireUserId()
            val newStatus = if (freezeJob) "JOB_FROZEN" else "DISMISSED"
            db.collection("scam_reports").document(report.id).update(
                mapOf("status" to newStatus, "updatedAt" to FieldValue.serverTimestamp())
            ).await()
            if (freezeJob) {
                db.collection("jobs").document(report.jobId).update(
                    mapOf(
                        "status" to JobStatus.CLOSED.name,
                        "featuredBoosted" to false,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
                appendAuditLog("SCAM_JOB_FROZEN", report.jobId, "Admin froze job ${report.jobTitleEn}", "SUPER_ADMIN")
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- Payments & Invoices ---

    fun observeMyPayments(uid: String): Flow<List<PaymentRecordDoc>> = flow {
        val path = "payments"
        emitAll(
            db.collection("payments")
                .whereEqualTo("userId", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(PaymentRecordDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .logAndRethrow(uid, OperationType.LIST, path)
        )
    }

    fun observeAllPaymentsForAdmin(uid: String): Flow<List<PaymentRecordDoc>> = flow {
        val path = "payments"
        emitAll(
            db.collection("payments")
                .snapshots()
                .map { snap ->
                    snap.toObjects(PaymentRecordDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .logAndRethrow(uid, OperationType.LIST, path)
        )
    }

    suspend fun initiateCatalogPayment(
        companyId: String,
        jobId: String?,
        productType: PaymentProductType,
        gateway: PaymentGateway
    ): Result<PaymentRecordDoc> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val payId = "pay_" + UUID.randomUUID().toString().replace("-", "").take(12)
        val tranId = "KKBD" + System.currentTimeMillis().toString().takeLast(8)
        val invoiceNo = "INV-2026-${tranId.takeLast(5)}"
        val path = "payments/$payId"
        return try {
            // Official BDT price strictly pulled from PaymentProductType catalog — zero client price tampering
            val payload = mutableMapOf<String, Any>(
                "userId" to uid,
                "companyId" to companyId.take(128),
                "productType" to productType.name,
                "gateway" to gateway.name,
                "amountBdt" to productType.priceBdt,
                "status" to "INITIATED",
                "tranId" to tranId,
                "invoiceNumber" to invoiceNo,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (!jobId.isNullOrBlank()) payload["jobId"] = jobId.take(128)
            db.collection("payments").document(payId).set(payload).await()
            appendAuditLog("PAYMENT_INITIATED", payId, "Initiated ${productType.titleEn} (BDT ${productType.priceBdt}) via ${gateway.name}", "EMPLOYER")
            Result.success(
                PaymentRecordDoc(
                    id = payId,
                    userId = uid,
                    companyId = companyId,
                    jobId = jobId.orEmpty(),
                    productType = productType.name,
                    gateway = gateway.name,
                    amountBdt = productType.priceBdt,
                    status = "INITIATED",
                    tranId = tranId,
                    invoiceNumber = invoiceNo
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminSettlePayment(payment: PaymentRecordDoc, newStatus: String): Result<Unit> {
        val path = "payments/${payment.id}"
        return try {
            requireUserId()
            db.collection("payments").document(payment.id).update(
                mapOf("status" to newStatus, "updatedAt" to FieldValue.serverTimestamp())
            ).await()
            if (newStatus == "VALIDATED_SUCCESS") {
                if (payment.productType == PaymentProductType.JOB_BOOST_7_DAYS.name && payment.jobId.isNotBlank()) {
                    db.collection("jobs").document(payment.jobId).update(
                        mapOf("featuredBoosted" to true, "updatedAt" to FieldValue.serverTimestamp())
                    ).await()
                } else if (payment.productType == PaymentProductType.EMPLOYER_PRO_MONTHLY.name && payment.companyId.isNotBlank()) {
                    db.collection("companies").document(payment.companyId).update(
                        mapOf("proPlanActive" to true, "updatedAt" to FieldValue.serverTimestamp())
                    ).await()
                }
            }
            appendAuditLog("PAYMENT_$newStatus", payment.id, "Admin set payment ${payment.tranId} -> $newStatus", "SUPER_ADMIN")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- Immutable Security Audit Logs ---

    fun observeAuditLogsForAdmin(uid: String): Flow<List<AuditLogDoc>> = flow {
        val path = "audit_logs"
        emitAll(
            db.collection("audit_logs")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(50)
                .snapshots()
                .map { snap ->
                    snap.toObjects(AuditLogDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .logAndRethrow(uid, OperationType.LIST, path)
        )
    }

    suspend fun appendAuditLog(action: String, targetId: String, summary: String, actorRole: String) {
        val uid = auth.currentUser?.uid ?: return
        val logId = "aud_" + UUID.randomUUID().toString().replace("-", "").take(14)
        runCatching {
            db.collection("audit_logs").document(logId).set(
                mapOf(
                    "actorUserId" to uid,
                    "actorRole" to actorRole,
                    "action" to action.take(80),
                    "targetId" to targetId.take(128),
                    "summary" to summary.take(500),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }
    }

    /**
     * Admin Utility: Seeds realistic verified Bangladesh employers + jobs + Govt/Bank circulars
     * into Firestore so the admin/evaluator can test end-to-end discovery, matching, ATS, and offline saving.
     */
    suspend fun adminSeedOfficialBangladeshCatalog(): Result<Int> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        if (!isCurrentUserAdmin()) {
            return Result.failure(IllegalStateException("Only Super Admin can seed official verified catalog."))
        }
        return try {
            val compId = "comp_bd_padmatech"
            db.collection("companies").document(compId).set(
                mapOf(
                    "ownerUserId" to uid,
                    "companyNameEn" to "Padma Digital Systems Ltd.",
                    "companyNameBn" to "পদ্মা ডিজিটাল সিস্টেমস লিঃ",
                    "slug" to "padma-digital-systems",
                    "industry" to "Software & FinTech",
                    "companySize" to "51-200",
                    "division" to "Dhaka",
                    "district" to "Dhaka",
                    "thanaArea" to "Banani",
                    "streetAddress" to "House 42, Road 11, Block F, Banani, Dhaka-1213",
                    "contactPersonName" to "Mahmudul Hasan",
                    "tradeLicenseNumber" to "TRAD/DNCC/088412/2026",
                    "etinNumber" to "451289630147",
                    "licenseDocName" to "dncc_trade_license_2026.pdf",
                    "verificationStatus" to CompanyVerificationStatus.VERIFIED_BADGE.name,
                    "hrResponseRatePercent" to 94,
                    "hrLastActiveEpochMs" to System.currentTimeMillis() - 900_000L,
                    "proPlanActive" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            val deadline30 = System.currentTimeMillis() + 30L * 86_400_000L
            val jobs = listOf(
                "job_bd_android" to mapOf(
                    "ownerUserId" to uid,
                    "companyId" to compId,
                    "companyNameEn" to "Padma Digital Systems Ltd.",
                    "companyNameBn" to "পদ্মা ডিজিটাল সিস্টেমস লিঃ",
                    "companyVerified" to true,
                    "hrResponseRatePercent" to 94,
                    "sourceType" to "DIRECT_EMPLOYER",
                    "titleEn" to "Android Kotlin Engineer (Jetpack Compose)",
                    "titleBn" to "অ্যান্ড্রয়েড কোটলিন ইঞ্জিনিয়ার (জেটপ্যাক কম্পোজ)",
                    "slug" to "android-kotlin-engineer-banani",
                    "category" to "IT_ENGINEERING",
                    "workplaceType" to "HYBRID",
                    "employmentType" to "FULL_TIME",
                    "division" to "Dhaka",
                    "district" to "Dhaka",
                    "thanaArea" to "Banani",
                    "salaryMinBdt" to 55000,
                    "salaryMaxBdt" to 90000,
                    "currency" to "BDT",
                    "salaryPeriod" to "MONTHLY",
                    "minExperienceMonths" to 12,
                    "fresherFriendly" to false,
                    "vacancies" to 3,
                    "descriptionEn" to "Build high-trust consumer FinTech Android applications using Kotlin, Jetpack Compose, Room, and clean MVVM architecture. Transparent numeric BDT salary with two festival bonuses and medical coverage.",
                    "descriptionBn" to "কোটলিন, জেটপ্যাক কম্পোজ এবং ক্লিন আর্কিটেকচার ব্যবহার করে আধুনিক ফিনটেক অ্যান্ড্রয়েড অ্যাপ তৈরি করুন। দুটি উৎসব বোনাস ও চিকিৎসা ভাতাসহ স্বচ্ছ বেতন কাঠামো।",
                    "requiredSkills" to listOf("Kotlin", "Jetpack Compose", "Coroutines", "Git", "REST API"),
                    "screeningQuestions" to listOf("Have you published an Android app on Play Store?", "Can you work hybrid in Banani 3 days/week?"),
                    "featuredBoosted" to true,
                    "status" to "PUBLISHED",
                    "deadlineEpochMs" to deadline30,
                    "unreadAppliedAgeDays" to 1,
                    "scamReportCount" to 0,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ),
                "job_bd_cashier" to mapOf(
                    "ownerUserId" to uid,
                    "companyId" to compId,
                    "companyNameEn" to "Shwapno Mart Retail Hub",
                    "companyNameBn" to "স্বপ্ন মার্ট রিটেল হাব",
                    "companyVerified" to true,
                    "hrResponseRatePercent" to 89,
                    "sourceType" to "DIRECT_EMPLOYER",
                    "titleEn" to "Outlet Cashier & Customer Executive (Fresher)",
                    "titleBn" to "আউটলেট ক্যাশিয়ার ও কাস্টমার এক্সিকিউটিভ (অভিজ্ঞতা ছাড়াই)",
                    "slug" to "outlet-cashier-motijheel-sutrapur",
                    "category" to "RETAIL_SHOWROOM",
                    "workplaceType" to "ON_SITE",
                    "employmentType" to "FULL_TIME",
                    "division" to "Dhaka",
                    "district" to "Dhaka",
                    "thanaArea" to "Motijheel",
                    "salaryMinBdt" to 16000,
                    "salaryMaxBdt" to 22000,
                    "currency" to "BDT",
                    "salaryPeriod" to "MONTHLY",
                    "minExperienceMonths" to 0,
                    "fresherFriendly" to true,
                    "vacancies" to 8,
                    "descriptionEn" to "Manage POS billing counter, handle bKash/cash reconciliation accurately, and assist showroom shoppers politely. Full paid training provided for HSC/Bachelor freshers near Sutrapur & Motijheel.",
                    "descriptionBn" to "পিওএস বিলিং কাউন্টার পরিচালনা, বিকাশ ও নগদ হিসাব মিলানো এবং ক্রেতাদের আন্তরিক সেবা প্রদান। সূত্রাপুর ও মতিঝিল এলাকায় নতুনদের জন্য সম্পূর্ণ প্রশিক্ষণের ব্যবস্থা রয়েছে।",
                    "requiredSkills" to listOf("POS Billing", "Cash Handling", "Customer Care", "Basic Excel"),
                    "screeningQuestions" to listOf("Are you comfortable with morning or evening retail shifts?"),
                    "featuredBoosted" to false,
                    "status" to "PUBLISHED",
                    "deadlineEpochMs" to deadline30,
                    "unreadAppliedAgeDays" to 2,
                    "scamReportCount" to 0,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ),
                "job_bd_govt_bank" to mapOf(
                    "ownerUserId" to uid,
                    "companyId" to "govt_bd_official",
                    "companyNameEn" to "Bangladesh Bank (Bankers' Selection Committee)",
                    "companyNameBn" to "বাংলাদেশ ব্যাংক (ব্যাংকার্স সিলেকশন কমিটি)",
                    "companyVerified" to true,
                    "hrResponseRatePercent" to 100,
                    "sourceType" to "GOVT_BANK_CIRCULAR",
                    "titleEn" to "Combined 9 Banks — Officer (General) Grade-10 Circular",
                    "titleBn" to "সমন্বিত ৯ ব্যাংক — অফিসার (জেনারেল) গ্রেড-১০ নিয়োগ বিজ্ঞপ্তি",
                    "slug" to "combined-9-banks-officer-general-2026",
                    "category" to "GOVT_BANK",
                    "workplaceType" to "ON_SITE",
                    "employmentType" to "FULL_TIME",
                    "division" to "Dhaka",
                    "district" to "Dhaka",
                    "thanaArea" to "Motijheel",
                    "salaryMinBdt" to 16000,
                    "salaryMaxBdt" to 38640,
                    "currency" to "BDT",
                    "salaryPeriod" to "MONTHLY",
                    "minExperienceMonths" to 0,
                    "fresherFriendly" to true,
                    "vacancies" to 1597,
                    "descriptionEn" to "Official National Pay Scale 2015 Grade-10 recruitment circular for Combined 9 State-Owned Commercial & Specialized Banks. Bachelor's/Master's degree from any recognized university required. Save offline for commute exam prep.",
                    "descriptionBn" to "জাতীয় বেতন স্কেল ২০১৫ অনুযায়ী গ্রেড-১০ (১৬,০০০ - ৩৮,৬৪০ টাকা) সমন্বিত ৯টি রাষ্ট্রায়ত্ত ও বিশেষায়িত ব্যাংকে অফিসার (জেনারেল) পদে নিয়োগ বিজ্ঞপ্তি। যেকোনো স্বীকৃত বিশ্ববিদ্যালয় থেকে স্নাতক/স্নাতকোত্তর ডিগ্রি।",
                    "requiredSkills" to listOf("Banking Math", "Workplace English", "Bangla Grammar", "General Knowledge"),
                    "screeningQuestions" to emptyList<String>(),
                    "circularReferenceNo" to "BSC-JOB-ID-10248/2026",
                    "officialPortalUrl" to "https://erecruitment.bb.org.bd",
                    "ageLimit" to "Max 32 Years (Standard BD Public Service)",
                    "applicationFeeBdt" to 200,
                    "featuredBoosted" to false,
                    "status" to "PUBLISHED",
                    "deadlineEpochMs" to deadline30,
                    "unreadAppliedAgeDays" to 0,
                    "scamReportCount" to 0,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ),
                "job_bd_remote_qa" to mapOf(
                    "ownerUserId" to uid,
                    "companyId" to compId,
                    "companyNameEn" to "Padma Digital Systems Ltd.",
                    "companyNameBn" to "পদ্মা ডিজিটাল সিস্টেমস লিঃ",
                    "companyVerified" to true,
                    "hrResponseRatePercent" to 94,
                    "sourceType" to "DIRECT_EMPLOYER",
                    "titleEn" to "Junior QA & Automation Intern (Remote BD)",
                    "titleBn" to "জুনিয়র কিউএ ও অটোমেশন ইন্টার্ন (রিমোট বাংলাদেশ)",
                    "slug" to "junior-qa-automation-intern-remote",
                    "category" to "IT_ENGINEERING",
                    "workplaceType" to "REMOTE_BD",
                    "employmentType" to "INTERNSHIP",
                    "division" to "Dhaka",
                    "district" to "Dhaka",
                    "thanaArea" to "Uttara",
                    "salaryMinBdt" to 18000,
                    "salaryMaxBdt" to 25000,
                    "currency" to "BDT",
                    "salaryPeriod" to "MONTHLY",
                    "minExperienceMonths" to 0,
                    "fresherFriendly" to true,
                    "vacancies" to 4,
                    "descriptionEn" to "Paid 6-month remote internship across Bangladesh with fixed BDT stipend. Write automated test cases, verify API responses, and transition to full-time QA Engineer.",
                    "descriptionBn" to "বাংলাদেশের যেকোনো স্থান থেকে কাজ করার সুযোগসহ ৬ মাসের বেতনভুক্ত রিমোট ইন্টার্নশিপ। অটোমেটেড টেস্ট কেস তৈরি ও এপিআই যাচাইকরণ।",
                    "requiredSkills" to listOf("QA Testing", "SQL", "API Testing", "Workplace English"),
                    "screeningQuestions" to listOf("Do you have a reliable broadband connection at home?"),
                    "featuredBoosted" to false,
                    "status" to "PUBLISHED",
                    "deadlineEpochMs" to deadline30,
                    "unreadAppliedAgeDays" to 0,
                    "scamReportCount" to 0,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            for ((jobId, data) in jobs) {
                db.collection("jobs").document(jobId).set(data).await()
            }

            // Also publish 2 verified Bangladesh LinkedIn-style Career Community Posts
            val starterPosts = listOf(
                "post_bd_salary_law" to mapOf(
                    "authorUserId" to uid,
                    "authorName" to "Padma Digital Systems Ltd.",
                    "authorHeadline" to "Verified Employer • Banani, Dhaka (94% HR View Rate)",
                    "authorRole" to "EMPLOYER",
                    "authorVerified" to true,
                    "postType" to "HIRING",
                    "bodyEn" to "We are hiring Android Engineers (৳45,000–৳75,000/mo) and Remote QA Interns (৳18,000–৳25,000/mo) in Dhaka! Every application receives guaranteed CV-viewed tracking and transparent salary bounds under KajKhuji's 6 Platform Laws.",
                    "bodyBn" to "ঢাকায় অ্যান্ড্রয়েড ইঞ্জিনিয়ার (৪৫,০০০–৭৫,০০০ টাকা) এবং রিমোট কিউএ ইন্টার্ন (১৮,০০০–২৫,০০০ টাকা) নিয়োগ চলছে! প্রতিটি আবেদনে নিশ্চিত সিভি-ভিউড ট্র্যাকিং ও স্বচ্ছ বেতন কাঠামো।",
                    "tags" to listOf("HiringDhaka", "SalaryTransparency", "KotlinBD"),
                    "linkedJobId" to "job_bd_android",
                    "likedByUserIds" to listOf(uid),
                    "commentCount" to 0,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ),
                "post_bd_bank_prep" to mapOf(
                    "authorUserId" to uid,
                    "authorName" to "KajKhuji Career Editorial",
                    "authorHeadline" to "Bangladesh Official Circulars & Career Intelligence",
                    "authorRole" to "SUPER_ADMIN",
                    "authorVerified" to true,
                    "postType" to "INTERVIEW_PREP",
                    "bodyEn" to "Combined 9 Banks Officer (General) Grade-10 circular is live with 1,597 vacancies (৳16,000–৳38,640 scale). Tip: Complete the 5-Minute Workplace English & Spreadsheet Skill Badges to boost your private-sector match score above 85% while preparing!",
                    "bodyBn" to "সমন্বিত ৯ ব্যাংকের অফিসার (জেনারেল) গ্রেড-১০ সার্কুলারে ১,৫৯৭টি শূন্যপদ প্রকাশিত হয়েছে। টিপস: ৫-মিনিটের ভেরিফাইড স্কিল ব্যাজ অর্জন করলে বেসরকারি চাকরিতে আপনার ম্যাচ স্কোর ৮৫%+ বেড়ে যাবে!",
                    "tags" to listOf("GovtBankBD", "SkillBadges", "CareerTips"),
                    "linkedJobId" to "job_bd_govt_bank",
                    "likedByUserIds" to emptyList<String>(),
                    "commentCount" to 0,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            for ((postId, postData) in starterPosts) {
                db.collection("career_posts").document(postId).set(postData).await()
            }

            appendAuditLog("ADMIN_SEED_CATALOG", compId, "Seeded ${jobs.size} verified Bangladesh circulars & community posts", "SUPER_ADMIN")
            Result.success(jobs.size)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "jobs")
            Result.failure(e)
        }
    }

    // --- LinkedIn-Style Hybrid Professional Network & Career Feed ---

    fun observePublicProfiles(uid: String): Flow<List<PublicProfileDoc>> = flow {
        val path = "public_profiles"
        emitAll(
            db.collection("public_profiles")
                .limit(60)
                .snapshots()
                .map { it.toObjects(PublicProfileDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logAndRethrow(uid, OperationType.LIST, path)
        )
    }

    fun observeVerifiedCompanies(uid: String): Flow<List<CompanyDoc>> = flow {
        val path = "companies"
        emitAll(
            db.collection("companies")
                .whereEqualTo("verificationStatus", CompanyVerificationStatus.VERIFIED_BADGE.name)
                .limit(50)
                .snapshots()
                .map { it.toObjects(CompanyDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logAndRethrow(uid, OperationType.LIST, path)
        )
    }

    fun observeMyConnections(uid: String): Flow<List<NetworkConnectionDoc>> = flow {
        val path = "users/$uid/connections"
        emitAll(
            db.collection("users").document(uid).collection("connections")
                .snapshots()
                .map { it.toObjects(NetworkConnectionDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logAndRethrow(uid, OperationType.LIST, path)
        )
    }

    suspend fun toggleNetworkConnection(
        targetId: String,
        targetType: String, // PERSON or COMPANY
        targetName: String,
        targetSubtitle: String,
        targetLocation: String,
        currentlyConnected: Boolean
    ): Result<Boolean> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val safeTargetId = targetId.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(120)
        val path = "users/$uid/connections/$safeTargetId"
        return try {
            val ref = db.collection("users").document(uid).collection("connections").document(safeTargetId)
            if (currentlyConnected) {
                ref.delete().await()
                Result.success(false)
            } else {
                ref.set(
                    mapOf(
                        "userId" to uid,
                        "targetId" to safeTargetId,
                        "targetType" to targetType,
                        "targetName" to targetName.trim().ifBlank { "Member" }.take(160),
                        "targetSubtitle" to targetSubtitle.trim().take(160),
                        "targetLocation" to targetLocation.trim().take(120),
                        "status" to if (targetType == "COMPANY") "FOLLOWING" else "CONNECTED",
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
                Result.success(true)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun endorsePeerProfile(profileUserId: String, currentCount: Int): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        if (uid == profileUserId) return Result.failure(IllegalArgumentException("You cannot endorse your own profile."))
        val path = "public_profiles/$profileUserId"
        return try {
            db.collection("public_profiles").document(profileUserId)
                .update(
                    mapOf(
                        "endorsementCount" to (currentCount + 1),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    fun observeCareerPosts(uid: String): Flow<List<CareerPostDoc>> = flow {
        val path = "career_posts"
        emitAll(
            db.collection("career_posts")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(50)
                .snapshots()
                .map { it.toObjects(CareerPostDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logAndRethrow(uid, OperationType.LIST, path)
        )
    }

    suspend fun createCareerPost(
        authorName: String,
        authorHeadline: String,
        authorRole: String,
        postType: String,
        bodyEn: String,
        bodyBn: String,
        tags: List<String>
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val postId = "post_" + UUID.randomUUID().toString().replace("-", "").take(14)
        val path = "career_posts/$postId"
        return try {
            val cleanBody = bodyEn.trim()
            if (cleanBody.length < 5) return Result.failure(IllegalArgumentException("Write at least 5 characters to publish."))
            val cleanTags = tags.map { it.trim().removePrefix("#") }.filter { it.isNotBlank() }.distinct().take(6)
            db.collection("career_posts").document(postId)
                .set(
                    mapOf(
                        "authorUserId" to uid,
                        "authorName" to authorName.trim().ifBlank { "KajKhuji Member" }.take(120),
                        "authorHeadline" to authorHeadline.trim().ifBlank { "Bangladesh Career Community" }.take(140),
                        "authorRole" to authorRole,
                        "authorVerified" to true,
                        "postType" to postType,
                        "bodyEn" to cleanBody.take(3000),
                        "bodyBn" to bodyBn.trim().take(3000),
                        "tags" to cleanTags,
                        "linkedJobId" to "",
                        "likedByUserIds" to emptyList<String>(),
                        "commentCount" to 0,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleLikeCareerPost(post: CareerPostDoc): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "career_posts/${post.id}"
        return try {
            val updatedLikes = if (uid in post.likedByUserIds) {
                post.likedByUserIds - uid
            } else {
                (post.likedByUserIds + uid).distinct().take(500)
            }
            db.collection("career_posts").document(post.id)
                .update(
                    mapOf(
                        "likedByUserIds" to updatedLikes,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    fun observePostComments(postId: String, uid: String): Flow<List<PostCommentDoc>> = flow {
        val path = "career_posts/$postId/comments"
        emitAll(
            db.collection("career_posts").document(postId).collection("comments")
                .orderBy("createdAt", Query.Direction.ASCENDING)
                .snapshots()
                .map { it.toObjects(PostCommentDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logAndRethrow(uid, OperationType.LIST, path)
        )
    }

    suspend fun addPostComment(
        post: CareerPostDoc,
        authorName: String,
        authorHeadline: String,
        text: String
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val cleanText = text.trim()
        if (cleanText.isBlank()) return Result.failure(IllegalArgumentException("Comment cannot be empty"))
        val commentId = "cmt_" + UUID.randomUUID().toString().replace("-", "").take(12)
        val path = "career_posts/${post.id}/comments/$commentId"
        return try {
            val postRef = db.collection("career_posts").document(post.id)
            postRef.collection("comments").document(commentId)
                .set(
                    mapOf(
                        "postId" to post.id,
                        "authorUserId" to uid,
                        "authorName" to authorName.trim().ifBlank { "KajKhuji Member" }.take(120),
                        "authorHeadline" to authorHeadline.trim().ifBlank { "KajKhuji Professional" }.take(140),
                        "text" to cleanText.take(1000),
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            postRef.update(
                mapOf(
                    "commentCount" to (post.commentCount + 1),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteCareerPost(postId: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "career_posts/$postId"
        return try {
            db.collection("career_posts").document(postId).delete().await()
            appendAuditLog("CAREER_POST_DELETED", postId, "Removed career feed post $postId", if (isCurrentUserAdmin()) "SUPER_ADMIN" else "SEEKER")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }
}
