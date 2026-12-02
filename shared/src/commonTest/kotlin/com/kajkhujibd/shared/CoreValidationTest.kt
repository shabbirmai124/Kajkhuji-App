package com.kajkhujibd.shared

import com.kajkhujibd.shared.domain.MatchScoreCalculator
import com.kajkhujibd.shared.geo.BangladeshLocations
import com.kajkhujibd.shared.validation.BangladeshValidators
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class CoreValidationTest {
    @Test
    fun `bangladeshLocations contains all 8 divisions and 64 districts`() {
        assertEquals(8, BangladeshLocations.divisions.size)
        assertEquals(64, BangladeshLocations.districts.size)
        assertTrue(BangladeshLocations.thanasForDistrict("dhaka").any { it.slug == "sutrapur" })
    }

    @Test
    fun `phone validator normalizes 01x and rejects invalid prefixes`() {
        val ok = BangladeshValidators.normalizeAndValidateBdPhone("01712345678")
        assertTrue(ok.isValid)
        assertEquals("+8801712345678", ok.normalizedValue)

        val badPrefix = BangladeshValidators.normalizeAndValidateBdPhone("+8801112345678")
        assertFalse(badPrefix.isValid)
    }

    @Test
    fun `mandatory numeric salary law rejects negotiable and zero salary`() {
        assertFalse(BangladeshValidators.validateMandatorySalary(null, null, "Cashier Negotiable").isValid)
        assertFalse(BangladeshValidators.validateMandatorySalary(0, 20000).isValid)
        assertFalse(BangladeshValidators.validateMandatorySalary(25000, 18000).isValid)
        assertTrue(BangladeshValidators.validateMandatorySalary(18000, 25000).isValid)
    }

    @Test
    fun `match score calculator scores exact match cleanly`() {
        val breakdown = MatchScoreCalculator.calculate(
            seekerSkills = listOf("Kotlin", "Jetpack Compose", "Ktor"),
            requiredSkills = listOf("Kotlin", "Jetpack Compose"),
            seekerExperienceMonths = 24,
            minExperienceMonths = 12,
            seekerExpectedSalaryMinBdt = 45000,
            jobSalaryMaxBdt = 60000,
            seekerDivision = "Dhaka",
            seekerDistrict = "Dhaka",
            seekerThana = "Mirpur",
            jobDivision = "Dhaka",
            jobDistrict = "Dhaka",
            jobThana = "Mirpur",
            isRemote = false
        )
        assertEquals(100, breakdown.totalScore)
    }
}
