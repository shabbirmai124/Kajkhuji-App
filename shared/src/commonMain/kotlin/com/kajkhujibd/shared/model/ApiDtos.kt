package com.kajkhujibd.shared.model

import com.kajkhujibd.shared.i18n.AppLanguage
import kotlinx.serialization.Serializable

@Serializable
data class UserSummaryDto(
    val id: String,
    val phoneNumber: String? = null,
    val email: String? = null,
    val role: UserRole,
    val preferredLanguage: AppLanguage = AppLanguage.BN,
    val publicIdentityKeyX25519: String? = null,
    val publicSigningKeyEd25519: String? = null,
    val encryptedPrivateKeyBackupBlob: String? = null,
    val keyBackupSalt: String? = null,
    val hasCompanyVerifiedBadge: Boolean = false
)

@Serializable
data class AuthSessionDto(
    val accessToken: String,
    val refreshToken: String,
    val tokenFamilyId: String,
    val expiresInSeconds: Long,
    val user: UserSummaryDto
)

@Serializable
data class PhoneOtpSendRequest(
    val phoneNumber: String,
    val playIntegrityToken: String,
    val deviceFingerprint: String
)

@Serializable
data class PhoneOtpSendResponse(
    val maskedPhone: String,
    val resendAfterSeconds: Int,
    val devPreviewOtp: String? = null
)

@Serializable
data class PhoneOtpVerifyRequest(
    val phoneNumber: String,
    val otpCode: String,
    val role: UserRole,
    val playIntegrityToken: String,
    val deviceFingerprint: String,
    val preferredLanguage: AppLanguage = AppLanguage.BN
)

@Serializable
data class GoogleSignInRequest(
    val idToken: String,
    val role: UserRole,
    val playIntegrityToken: String,
    val deviceFingerprint: String,
    val preferredLanguage: AppLanguage = AppLanguage.BN
)

@Serializable
data class RefreshTokenRequest(
    val refreshToken: String,
    val deviceFingerprint: String
)

@Serializable
data class E2eeKeyRegistrationRequest(
    val publicIdentityKeyX25519: String,
    val publicSigningKeyEd25519: String,
    val encryptedPrivateKeyBackupBlob: String,
    val keyBackupSalt: String
)

@Serializable
data class SeekerProfileDto(
    val userId: String,
    val fullNameEn: String,
    val fullNameBn: String = "",
    val profileMode: ProfileMode = ProfileMode.MASS_MARKET,
    val division: String = "Dhaka",
    val district: String = "Dhaka",
    val thanaArea: String = "Mirpur",
    val dateOfBirth: String? = null,
    val gender: String? = null,
    val highestEducation: EducationLevel = EducationLevel.BACHELORS,
    val institutionName: String = "",
    val cgpaOrGrade: String = "",
    val totalExperienceMonths: Int = 0,
    val expectedSalaryMinBdt: Int? = null,
    val skills: List<String> = emptyList(),
    val portfolioUrl: String = "",
    val cvObjectKey: String? = null,
    val cvFileName: String? = null,
    val profileCompletenessPercent: Int = 0,
    val earnedBadges: List<EarnedSkillBadgeDto> = emptyList(),
    val updatedAtUtc: String = ""
)

@Serializable
data class AiParsedCvDto(
    val fullNameEn: String,
    val institutionName: String,
    val highestEducation: EducationLevel,
    val cgpaOrGrade: String,
    val totalExperienceMonths: Int,
    val extractedSkills: List<String>,
    val portfolioUrl: String,
    val suggestedJobCategory: JobCategory,
    val cvObjectKey: String
)

@Serializable
data class CompanyDto(
    val id: String,
    val ownerUserId: String,
    val companyNameEn: String,
    val companyNameBn: String,
    val slug: String,
    val industry: String,
    val companySize: String,
    val division: String,
    val district: String,
    val thanaArea: String,
    val streetAddress: String,
    val googleMapsUrl: String? = null,
    val verificationStatus: CompanyVerificationStatus,
    val hrResponseRatePercent: Int,
    val hrLastActiveLabelEn: String,
    val hrLastActiveLabelBn: String
)

@Serializable
data class EmployerVerificationRequest(
    val companyNameEn: String,
    val companyNameBn: String,
    val industry: String,
    val companySize: String,
    val division: String,
    val district: String,
    val thanaArea: String,
    val streetAddress: String,
    val tradeLicenseNumber: String,
    val etinNumber: String = "",
    val tradeLicenseDocumentName: String
)

@Serializable
data class ScreeningQuestionDto(
    val id: String,
    val questionEn: String,
    val questionBn: String,
    val isRequired: Boolean = true
)

@Serializable
data class ScreeningAnswerDto(
    val questionId: String,
    val answer: String
)

@Serializable
data class JobPostingDto(
    val id: String,
    val companyId: String?,
    val companyNameEn: String,
    val companyNameBn: String,
    val companyVerified: Boolean,
    val hrResponseRatePercent: Int,
    val hrActiveStatusEn: String,
    val hrActiveStatusBn: String,
    val sourceType: JobSourceType,
    val titleEn: String,
    val titleBn: String,
    val slug: String,
    val category: JobCategory,
    val workplaceType: WorkplaceType,
    val employmentType: EmploymentType,
    val division: String,
    val district: String,
    val thanaArea: String,
    val salaryMinBdt: Int,
    val salaryMaxBdt: Int,
    val currency: SalaryCurrency = SalaryCurrency.BDT,
    val salaryPeriod: SalaryPeriod = SalaryPeriod.MONTHLY,
    val minExperienceMonths: Int = 0,
    val isFresherFriendly: Boolean = false,
    val vacancies: Int = 1,
    val descriptionEn: String,
    val descriptionBn: String,
    val requiredSkills: List<String>,
    val screeningQuestions: List<ScreeningQuestionDto> = emptyList(),
    val circularPdfObjectKey: String? = null,
    val circularReferenceNo: String? = null,
    val isFeaturedBoosted: Boolean = false,
    val status: JobStatus = JobStatus.PUBLISHED,
    val deadlineAtUtc: String,
    val publishedAtUtc: String,
    val unreadAppliedAgeDays: Int = 0
)

@Serializable
data class CreateJobRequest(
    val titleEn: String,
    val titleBn: String,
    val category: JobCategory,
    val workplaceType: WorkplaceType,
    val employmentType: EmploymentType,
    val division: String,
    val district: String,
    val thanaArea: String,
    val salaryMinBdt: Int,
    val salaryMaxBdt: Int,
    val salaryPeriod: SalaryPeriod = SalaryPeriod.MONTHLY,
    val minExperienceMonths: Int = 0,
    val isFresherFriendly: Boolean = false,
    val vacancies: Int = 1,
    val descriptionEn: String,
    val descriptionBn: String,
    val requiredSkills: List<String>,
    val screeningQuestions: List<ScreeningQuestionDto> = emptyList(),
    val deadlineAtUtc: String
)

@Serializable
data class JobSearchFilter(
    val query: String = "",
    val division: String? = null,
    val district: String? = null,
    val thanaArea: String? = null,
    val category: JobCategory = JobCategory.ALL,
    val fresherOnly: Boolean = false,
    val remoteOnly: Boolean = false,
    val nearMeOnly: Boolean = false,
    val minSalaryBdt: Int? = null,
    val dataSaverMode: Boolean = false
)

@Serializable
data class ApplyJobRequest(
    val jobId: String,
    val screeningAnswers: List<ScreeningAnswerDto> = emptyList(),
    val playIntegrityToken: String
)

@Serializable
data class ApplicationTimelineLogDto(
    val id: String,
    val oldStage: ApplicationStage?,
    val newStage: ApplicationStage,
    val actorRole: UserRole,
    val noteEn: String,
    val noteBn: String,
    val createdAtUtc: String
)

@Serializable
data class ApplicationDto(
    val id: String,
    val jobId: String,
    val jobTitleEn: String,
    val jobTitleBn: String,
    val companyNameEn: String,
    val companyNameBn: String,
    val companyVerified: Boolean,
    val seekerUserId: String,
    val matchScore: Int,
    val currentStage: ApplicationStage,
    val politeRejectionReason: String? = null,
    val appliedAtUtc: String,
    val viewedByHrAtUtc: String? = null,
    val shortlistedAtUtc: String? = null,
    val updatedAtUtc: String,
    val timeline: List<ApplicationTimelineLogDto> = emptyList(),
    val conversation: E2eeConversationDto? = null
)

@Serializable
data class EmployerApplicantDto(
    val applicationId: String,
    val jobId: String,
    val seekerUserId: String,
    val candidateNameEn: String,
    val candidateNameBn: String,
    val district: String,
    val thanaArea: String,
    val highestEducation: EducationLevel,
    val experienceMonths: Int,
    val skills: List<String>,
    val earnedBadges: List<EarnedSkillBadgeDto>,
    val matchScore: Int,
    val currentStage: ApplicationStage,
    val isContactUnlocked: Boolean,
    val phoneNumberDisplay: String,
    val emailDisplay: String,
    val candidatePublicKeyX25519: String?,
    val candidateSigningKeyEd25519: String?,
    val cvObjectKey: String?,
    val screeningAnswers: List<ScreeningAnswerDto> = emptyList(),
    val appliedAtUtc: String,
    val viewedByHrAtUtc: String? = null
)

@Serializable
data class UpdateApplicationStageRequest(
    val targetStage: ApplicationStage,
    val politeRejectionReason: String? = null,
    val interviewType: InterviewType? = null,
    val interviewScheduledAtUtc: String? = null,
    val interviewLocationCiphertext: String? = null
)

@Serializable
data class E2eeConversationDto(
    val id: String,
    val applicationId: String,
    val isUnlocked: Boolean,
    val peerUserId: String,
    val peerDisplayName: String,
    val peerPublicKeyX25519: String?,
    val peerSigningKeyEd25519: String?,
    val interviewType: InterviewType? = null,
    val interviewScheduledAtUtc: String? = null,
    val interviewLocationPlainOrCipher: String? = null,
    val candidateConfirmed: Boolean = false
)

@Serializable
data class E2eeEncryptedMessageDto(
    val id: String,
    val conversationId: String,
    val senderUserId: String,
    val ciphertextBase64: String,
    val ivNonceBase64: String,
    val authTagBase64: String,
    val senderEphemeralPubKey: String,
    val signatureBase64: String,
    val isRead: Boolean,
    val sentAtUtc: String
)

@Serializable
data class SendEncryptedMessageRequest(
    val conversationId: String,
    val ciphertextBase64: String,
    val ivNonceBase64: String,
    val authTagBase64: String,
    val senderEphemeralPubKey: String,
    val signatureBase64: String
)

@Serializable
data class SkillQuizQuestionDto(
    val id: String,
    val questionEn: String,
    val questionBn: String,
    val optionsEn: List<String>,
    val optionsBn: List<String>,
    val correctOptionIndex: Int
)

@Serializable
data class SkillQuizDto(
    val slug: String,
    val titleEn: String,
    val titleBn: String,
    val descriptionEn: String,
    val descriptionBn: String,
    val durationSeconds: Int = 300,
    val passingScorePercent: Int = 70,
    val questions: List<SkillQuizQuestionDto>
)

@Serializable
data class EarnedSkillBadgeDto(
    val skillSlug: String,
    val badgeTitleEn: String,
    val badgeTitleBn: String,
    val scorePercent: Int,
    val verifiedAtUtc: String
)

@Serializable
data class PaymentInitiateRequest(
    val productType: PaymentProductType,
    val gateway: PaymentGateway,
    val jobId: String? = null,
    val playIntegrityToken: String
)

@Serializable
data class PaymentInitiateResponse(
    val tranId: String,
    val gateway: PaymentGateway,
    val gatewayCheckoutUrl: String,
    val amountBdt: Int,
    val status: PaymentStatus
)

@Serializable
data class PaymentStatusVerificationDto(
    val tranId: String,
    val gateway: PaymentGateway,
    val productType: PaymentProductType,
    val amountBdt: Int,
    val status: PaymentStatus,
    val invoiceNumber: String? = null,
    val paidAtUtc: String? = null,
    val messageEn: String,
    val messageBn: String
)

@Serializable
data class FcmPushPayload(
    val eventType: FcmEventType,
    val applicationId: String? = null,
    val conversationId: String? = null,
    val jobTitleEn: String? = null,
    val jobTitleBn: String? = null,
    val encryptedPayloadBase64: String? = null,
    val ivNonceBase64: String? = null,
    val senderPublicKeyX25519: String? = null
)
