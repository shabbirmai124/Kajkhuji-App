package com.kajkhujibd.shared.domain

import com.kajkhujibd.shared.model.ApplicationDto
import com.kajkhujibd.shared.model.ApplicationStage
import com.kajkhujibd.shared.model.ApplicationTimelineLogDto
import com.kajkhujibd.shared.model.CompanyVerificationStatus
import com.kajkhujibd.shared.model.JobPostingDto
import com.kajkhujibd.shared.model.JobStatus
import com.kajkhujibd.shared.model.UserRole

/**
 * Enforces the 6 Non-Negotiable Platform Laws on client & contract layers:
 * - Privacy Shield Law (phone/email masked until SHORTLISTED/INTERVIEW_SCHEDULED/OFFERED)
 * - Zero Black-Hole Tracker Law (atomic APPLIED -> CV_VIEWED on HR CV open)
 * - Verified Employer Law (only VERIFIED_BADGE can publish)
 * - 14-Day Ghost-Job Law (auto-pause + rank demotion + response rate penalty)
 */
object PlatformLawEngine {

    fun maskPhone(phone: String?, stage: ApplicationStage): String {
        if (stage.isPrivacyShieldUnlocked && !phone.isNullOrBlank()) return phone
        val raw = phone ?: "+8801700000000"
        return if (raw.length >= 10) {
            raw.take(6) + "****" + raw.takeLast(3)
        } else {
            "+8801*****"
        }
    }

    fun maskEmail(email: String?, stage: ApplicationStage): String {
        if (stage.isPrivacyShieldUnlocked && !email.isNullOrBlank()) return email
        val raw = email ?: "candidate@kajkhujibd.com"
        val parts = raw.split("@")
        if (parts.size != 2) return "***@hidden"
        val userPart = parts[0].take(2) + "***"
        return "$userPart@${parts[1]}"
    }

    fun canEmployerPublishJob(verificationStatus: CompanyVerificationStatus): Boolean =
        verificationStatus == CompanyVerificationStatus.VERIFIED_BADGE

    fun isValidTransition(from: ApplicationStage, to: ApplicationStage): Boolean = when (from) {
        ApplicationStage.APPLIED -> to in setOf(
            ApplicationStage.CV_VIEWED,
            ApplicationStage.SHORTLISTED,
            ApplicationStage.REJECTED
        )
        ApplicationStage.CV_VIEWED -> to in setOf(
            ApplicationStage.SHORTLISTED,
            ApplicationStage.INTERVIEW_SCHEDULED,
            ApplicationStage.REJECTED
        )
        ApplicationStage.SHORTLISTED -> to in setOf(
            ApplicationStage.INTERVIEW_SCHEDULED,
            ApplicationStage.OFFERED,
            ApplicationStage.REJECTED
        )
        ApplicationStage.INTERVIEW_SCHEDULED -> to in setOf(
            ApplicationStage.OFFERED,
            ApplicationStage.REJECTED
        )
        ApplicationStage.OFFERED, ApplicationStage.REJECTED -> false
    }

    /**
     * Zero Black-Hole Tracker Law:
     * The exact instant an Employer opens a candidate's CV, if stage == APPLIED,
     * atomically move APPLIED -> CV_VIEWED and append an immutable timeline log.
     */
    fun recordEmployerCvOpen(
        application: ApplicationDto,
        timestampUtc: String
    ): ApplicationDto {
        if (application.currentStage != ApplicationStage.APPLIED) return application
        val log = ApplicationTimelineLogDto(
            id = "tl-cv-${application.id}-${timestampUtc.takeLast(8)}",
            oldStage = ApplicationStage.APPLIED,
            newStage = ApplicationStage.CV_VIEWED,
            actorRole = UserRole.EMPLOYER,
            noteEn = "Employer opened your CV document",
            noteBn = "নিয়োগকর্তা আপনার সিভি দেখেছেন",
            createdAtUtc = timestampUtc
        )
        val unlockedConv = application.conversation
        return application.copy(
            currentStage = ApplicationStage.CV_VIEWED,
            viewedByHrAtUtc = timestampUtc,
            updatedAtUtc = timestampUtc,
            timeline = application.timeline + log,
            conversation = unlockedConv
        )
    }

    /**
     * 14-Day Ghost-Job Law:
     * Jobs with unread APPLIED submissions older than 14 days are paused & penalized.
     */
    fun applyGhostJobLaw(job: JobPostingDto): JobPostingDto {
        if (job.status == JobStatus.PUBLISHED && job.unreadAppliedAgeDays > 14) {
            return job.copy(
                status = JobStatus.PAUSED_GHOST_RULE,
                isFeaturedBoosted = false,
                hrResponseRatePercent = (job.hrResponseRatePercent - 20).coerceAtLeast(10)
            )
        }
        return job
    }
}
