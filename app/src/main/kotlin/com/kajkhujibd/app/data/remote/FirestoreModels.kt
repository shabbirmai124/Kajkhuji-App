package com.kajkhujibd.app.data.remote

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class UserAccountDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val role: String = "SEEKER",
    val displayNameEn: String = "",
    val displayNameBn: String = "",
    val preferredLanguage: String = "EN",
    val publicIdentityKey: String = "",
    val publicSigningKey: String = "",
    val encryptedKeyBackupBlob: String = "",
    val keyBackupSalt: String = "",
    val banned: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class UserPrivateInfoDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val phoneNumber: String = "",
    val email: String = "",
    val securityPinConfigured: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class UserDeviceSessionDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val deviceName: String = "",
    val platform: String = "Android",
    val revoked: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SeekerProfileDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val fullNameEn: String = "",
    val fullNameBn: String = "",
    val headlineEn: String = "",
    val headlineBn: String = "",
    val currentCompany: String = "",
    val openToWork: Boolean = true,
    val profileMode: String = "MASS_MARKET",
    val division: String = "Dhaka",
    val district: String = "Dhaka",
    val thanaArea: String = "Mirpur",
    val highestEducation: String = "BACHELORS",
    val institutionName: String = "",
    val cgpaOrGrade: String = "",
    val totalExperienceMonths: Int = 0,
    val expectedSalaryMinBdt: Int = 25000,
    val skills: List<String> = emptyList(),
    val portfolioUrl: String = "",
    val cvSummaryText: String = "",
    val cvFileName: String = "",
    val completenessPercent: Int = 0,
    val discoverable: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SkillBadgeDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val skillSlug: String = "",
    val badgeTitleEn: String = "",
    val badgeTitleBn: String = "",
    val scorePercent: Int = 0,
    val passed: Boolean = false,
    val cooldownUntilEpochMs: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SavedAlertDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val label: String = "",
    val keyword: String = "",
    val district: String = "",
    val thanaArea: String = "",
    val category: String = "ALL",
    val minSalaryBdt: Int = 0,
    val fresherOnly: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CompanyDoc(
    @DocumentId val id: String = "",
    val ownerUserId: String = "",
    val companyNameEn: String = "",
    val companyNameBn: String = "",
    val slug: String = "",
    val industry: String = "",
    val companySize: String = "",
    val division: String = "Dhaka",
    val district: String = "Dhaka",
    val thanaArea: String = "Banani",
    val streetAddress: String = "",
    val contactPersonName: String = "",
    val tradeLicenseNumber: String = "",
    val etinNumber: String = "",
    val licenseDocName: String = "",
    val verificationStatus: String = "PENDING_REVIEW",
    val rejectionReason: String = "",
    val hrResponseRatePercent: Int = 90,
    val hrLastActiveEpochMs: Long = 0L,
    val proPlanActive: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class JobDoc(
    @DocumentId val id: String = "",
    val ownerUserId: String = "",
    val companyId: String = "",
    val companyNameEn: String = "",
    val companyNameBn: String = "",
    val companyVerified: Boolean = false,
    val hrResponseRatePercent: Int = 90,
    val sourceType: String = "DIRECT_EMPLOYER",
    val titleEn: String = "",
    val titleBn: String = "",
    val slug: String = "",
    val category: String = "IT_ENGINEERING",
    val workplaceType: String = "ON_SITE",
    val employmentType: String = "FULL_TIME",
    val division: String = "Dhaka",
    val district: String = "Dhaka",
    val thanaArea: String = "Motijheel",
    val salaryMinBdt: Int = 0,
    val salaryMaxBdt: Int = 0,
    val currency: String = "BDT",
    val salaryPeriod: String = "MONTHLY",
    val minExperienceMonths: Int = 0,
    val fresherFriendly: Boolean = false,
    val vacancies: Int = 1,
    val descriptionEn: String = "",
    val descriptionBn: String = "",
    val requiredSkills: List<String> = emptyList(),
    val screeningQuestions: List<String> = emptyList(),
    val circularReferenceNo: String = "",
    val officialPortalUrl: String = "",
    val ageLimit: String = "",
    val applicationFeeBdt: Int = 0,
    val featuredBoosted: Boolean = false,
    val status: String = "PUBLISHED",
    val deadlineEpochMs: Long = 0L,
    val unreadAppliedAgeDays: Int = 0,
    val scamReportCount: Int = 0,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ApplicationDoc(
    @DocumentId val id: String = "",
    val jobId: String = "",
    val jobTitleEn: String = "",
    val jobTitleBn: String = "",
    val companyId: String = "",
    val companyNameEn: String = "",
    val companyNameBn: String = "",
    val companyVerified: Boolean = false,
    val employerUserId: String = "",
    val seekerUserId: String = "",
    val candidateNameEn: String = "",
    val candidateNameBn: String = "",
    val candidateDistrict: String = "",
    val candidateThana: String = "",
    val candidateEducation: String = "BACHELORS",
    val candidateExperienceMonths: Int = 0,
    val candidateSkills: List<String> = emptyList(),
    val candidateBadgeTitles: List<String> = emptyList(),
    val candidateCvSummary: String = "",
    val candidatePhoneMasked: String = "",
    val candidateEmailMasked: String = "",
    val candidatePhoneUnlocked: String = "",
    val candidateEmailUnlocked: String = "",
    val candidatePublicKey: String = "",
    val employerPublicKey: String = "",
    val screeningAnswers: List<String> = emptyList(),
    val matchScore: Int = 0,
    val currentStage: String = "APPLIED",
    val politeRejectionReason: String = "",
    val contactUnlocked: Boolean = false,
    val interviewType: String = "",
    val interviewScheduledAtIso: String = "",
    val interviewLocation: String = "",
    val candidateConfirmed: Boolean = false,
    val hrInternalNote: String = "",
    val hrStarRating: Int = 0,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class TimelineLogDoc(
    @DocumentId val id: String = "",
    val seekerUserId: String = "",
    val employerUserId: String = "",
    val oldStage: String = "",
    val newStage: String = "APPLIED",
    val actorRole: String = "SEEKER",
    val noteEn: String = "",
    val noteBn: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class EncryptedMessageDoc(
    @DocumentId val id: String = "",
    val seekerUserId: String = "",
    val employerUserId: String = "",
    val senderUserId: String = "",
    val ciphertextBase64: String = "",
    val ivNonceBase64: String = "",
    val senderPublicKeyBase64: String = "",
    val signatureBase64: String = "",
    val read: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ScamReportDoc(
    @DocumentId val id: String = "",
    val jobId: String = "",
    val jobTitleEn: String = "",
    val companyNameEn: String = "",
    val reporterUserId: String = "",
    val reasonCode: String = "",
    val details: String = "",
    val status: String = "OPEN",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PaymentRecordDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val companyId: String = "",
    val jobId: String = "",
    val productType: String = "JOB_BOOST_7_DAYS",
    val gateway: String = "BKASH_TOKENIZED",
    val amountBdt: Int = 499,
    val status: String = "INITIATED",
    val tranId: String = "",
    val invoiceNumber: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AuditLogDoc(
    @DocumentId val id: String = "",
    val actorUserId: String = "",
    val actorRole: String = "SEEKER",
    val action: String = "",
    val targetId: String = "",
    val summary: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PublicProfileDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val fullNameEn: String = "",
    val fullNameBn: String = "",
    val headlineEn: String = "",
    val headlineBn: String = "",
    val currentCompany: String = "",
    val division: String = "Dhaka",
    val district: String = "Dhaka",
    val thanaArea: String = "Mirpur",
    val highestEducation: String = "BACHELORS",
    val totalExperienceMonths: Int = 0,
    val skills: List<String> = emptyList(),
    val badgeTitles: List<String> = emptyList(),
    val openToWork: Boolean = true,
    val endorsementCount: Int = 0,
    val verifiedMember: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CareerPostDoc(
    @DocumentId val id: String = "",
    val authorUserId: String = "",
    val authorName: String = "",
    val authorHeadline: String = "",
    val authorRole: String = "SEEKER",
    val authorVerified: Boolean = true,
    val postType: String = "CAREER_TIP",
    val bodyEn: String = "",
    val bodyBn: String = "",
    val tags: List<String> = emptyList(),
    val linkedJobId: String = "",
    val likedByUserIds: List<String> = emptyList(),
    val commentCount: Int = 0,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PostCommentDoc(
    @DocumentId val id: String = "",
    val postId: String = "",
    val authorUserId: String = "",
    val authorName: String = "",
    val authorHeadline: String = "",
    val text: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class NetworkConnectionDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val targetId: String = "",
    val targetType: String = "PERSON",
    val targetName: String = "",
    val targetSubtitle: String = "",
    val targetLocation: String = "",
    val status: String = "CONNECTED",
    @ServerTimestamp val createdAt: Timestamp? = null
)
