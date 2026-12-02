package com.kajkhujibd.shared.domain

import kotlinx.serialization.Serializable
import kotlin.math.roundToInt

@Serializable
data class MatchScoreBreakdown(
    val totalScore: Int,
    val skillScore: Int,
    val experienceScore: Int,
    val salaryScore: Int,
    val locationScore: Int,
    val matchedSkills: List<String>,
    val missingSkills: List<String>
)

/**
 * Deterministic 100-Point Match Score Engine:
 * - 50 pts: Skill overlap
 * - 20 pts: Experience match
 * - 15 pts: Salary expectation vs job max salary
 * - 15 pts: Commute location match (Remote=15, Exact Thana=15, Same District=10, Same Division=6, Other=3)
 */
object MatchScoreCalculator {
    fun calculate(
        seekerSkills: List<String>,
        requiredSkills: List<String>,
        seekerExperienceMonths: Int,
        minExperienceMonths: Int,
        seekerExpectedSalaryMinBdt: Int?,
        jobSalaryMaxBdt: Int,
        seekerDivision: String?,
        seekerDistrict: String?,
        seekerThana: String?,
        jobDivision: String?,
        jobDistrict: String?,
        jobThana: String?,
        isRemote: Boolean
    ): MatchScoreBreakdown {
        val normalizedSeekerSkills = seekerSkills.map { it.trim().lowercase() }.filter { it.isNotBlank() }.toSet()
        val normalizedRequired = requiredSkills.map { it.trim() }.filter { it.isNotBlank() }

        val matched = normalizedRequired.filter { it.lowercase() in normalizedSeekerSkills }
        val missing = normalizedRequired.filter { it.lowercase() !in normalizedSeekerSkills }

        val skillScore = if (normalizedRequired.isEmpty()) {
            40
        } else {
            ((matched.size.toDouble() / normalizedRequired.size.toDouble()) * 50.0).roundToInt().coerceIn(0, 50)
        }

        val experienceScore = when {
            minExperienceMonths <= 0 -> 20
            seekerExperienceMonths >= minExperienceMonths -> 20
            seekerExperienceMonths >= (minExperienceMonths * 0.7) -> 14
            seekerExperienceMonths > 0 -> 8
            else -> 4
        }

        val salaryScore = when {
            seekerExpectedSalaryMinBdt == null || seekerExpectedSalaryMinBdt <= 0 -> 12
            seekerExpectedSalaryMinBdt <= jobSalaryMaxBdt -> 15
            seekerExpectedSalaryMinBdt <= (jobSalaryMaxBdt * 1.15) -> 10
            seekerExpectedSalaryMinBdt <= (jobSalaryMaxBdt * 1.35) -> 5
            else -> 0
        }

        val locationScore = when {
            isRemote -> 15
            !seekerThana.isNullOrBlank() && seekerThana.equals(jobThana, ignoreCase = true) -> 15
            !seekerDistrict.isNullOrBlank() && seekerDistrict.equals(jobDistrict, ignoreCase = true) -> 10
            !seekerDivision.isNullOrBlank() && seekerDivision.equals(jobDivision, ignoreCase = true) -> 6
            else -> 3
        }

        val total = (skillScore + experienceScore + salaryScore + locationScore).coerceIn(0, 100)
        return MatchScoreBreakdown(
            totalScore = total,
            skillScore = skillScore,
            experienceScore = experienceScore,
            salaryScore = salaryScore,
            locationScore = locationScore,
            matchedSkills = matched,
            missingSkills = missing
        )
    }
}
