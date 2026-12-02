package com.kajkhujibd.shared.validation

import com.kajkhujibd.shared.geo.BangladeshLocations

data class ValidationResult(
    val isValid: Boolean,
    val errorEn: String? = null,
    val errorBn: String? = null,
    val normalizedValue: String? = null
) {
    companion object {
        fun valid(normalized: String? = null) = ValidationResult(true, null, null, normalized)
        fun invalid(errorEn: String, errorBn: String) = ValidationResult(false, errorEn, errorBn, null)
    }
}

object BangladeshValidators {
    private val bdPhoneStrictRegex = Regex("^\\+8801[3-9][0-9]{8}$")
    private val emailRegex = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    private val pinRegex = Regex("^[0-9]{6}$")
    private val etinRegex = Regex("^[0-9]{12}$")

    private val weakPins = setOf(
        "000000", "111111", "222222", "333333", "444444",
        "555555", "666666", "777777", "888888", "999999",
        "123456", "654321", "112233", "121212"
    )

    fun normalizeAndValidateBdPhone(rawPhone: String): ValidationResult {
        val cleaned = rawPhone.trim().replace(" ", "").replace("-", "")
        val normalized = when {
            cleaned.startsWith("+880") -> cleaned
            cleaned.startsWith("880") -> "+$cleaned"
            cleaned.startsWith("01") && cleaned.length == 11 -> "+88$cleaned"
            else -> cleaned
        }
        return if (bdPhoneStrictRegex.matches(normalized)) {
            ValidationResult.valid(normalized)
        } else {
            ValidationResult.invalid(
                errorEn = "Invalid Bangladesh phone number. Use +8801[3-9]XXXXXXXX format.",
                errorBn = "সঠিক বাংলাদেশি মোবাইল নম্বর দিন (+8801[3-9]XXXXXXXX)।"
            )
        }
    }

    /**
     * Mandatory Numeric Salary Law:
     * Rejects any job missing positive numeric minimum and maximum bounds.
     * "Negotiable" without numeric bounds is strictly forbidden.
     */
    fun validateMandatorySalary(
        salaryMinBdt: Int?,
        salaryMaxBdt: Int?,
        titleEn: String = ""
    ): ValidationResult {
        if (titleEn.contains("negotiable", ignoreCase = true) && (salaryMinBdt == null || salaryMinBdt <= 0)) {
            return ValidationResult.invalid(
                errorEn = "'Negotiable' without numeric salary bounds is prohibited by KajKhuji transparency law.",
                errorBn = "নির্দিষ্ট সংখ্যা ছাড়া 'আলোচনা সাপেক্ষে' বেতন দেওয়া অনুমোদিত নয়।"
            )
        }
        if (salaryMinBdt == null || salaryMinBdt <= 0) {
            return ValidationResult.invalid(
                errorEn = "Minimum salary must be a positive numeric amount (> 0).",
                errorBn = "সর্বনিম্ন বেতন অবশ্যই ০-এর বেশি একটি সংখ্যা হতে হবে।"
            )
        }
        if (salaryMaxBdt == null || salaryMaxBdt < salaryMinBdt) {
            return ValidationResult.invalid(
                errorEn = "Maximum salary must be greater than or equal to minimum salary.",
                errorBn = "সর্বোচ্চ বেতন অবশ্যই সর্বনিম্ন বেতনের সমান বা বেশি হতে হবে।"
            )
        }
        if (salaryMaxBdt > 5_000_000) {
            return ValidationResult.invalid(
                errorEn = "Salary exceeds reasonable monthly/daily cap.",
                errorBn = "বেতনের পরিমাণ নির্ধারিত সীমার চেয়ে বেশি।"
            )
        }
        return ValidationResult.valid("$salaryMinBdt-$salaryMaxBdt")
    }

    fun validateEmail(email: String): ValidationResult {
        val trimmed = email.trim()
        return if (emailRegex.matches(trimmed)) {
            ValidationResult.valid(trimmed.lowercase())
        } else {
            ValidationResult.invalid(
                errorEn = "Enter a valid email address.",
                errorBn = "সঠিক ইমেইল ঠিকানা দিন।"
            )
        }
    }

    fun validateSecurityPin(pin: String): ValidationResult {
        val trimmed = pin.trim()
        if (!pinRegex.matches(trimmed) || trimmed in weakPins) {
            return ValidationResult.invalid(
                errorEn = "Security PIN must be 6 non-trivial digits.",
                errorBn = "নিরাপত্তা পিন ৬ সংখ্যার হতে হবে এবং সহজ পিন ব্যবহার করা যাবে না।"
            )
        }
        return ValidationResult.valid(trimmed)
    }

    fun validateTradeLicenseOrEtin(tradeLicense: String?, etin: String?): ValidationResult {
        val tl = tradeLicense?.trim().orEmpty()
        val tin = etin?.trim().orEmpty()
        if (tl.length < 5 && !etinRegex.matches(tin)) {
            return ValidationResult.invalid(
                errorEn = "Provide a valid Trade License number or 12-digit NBR e-TIN.",
                errorBn = "সঠিক ট্রেড লাইসেন্স নম্বর অথবা ১২-সংখ্যার ই-টিন দিন।"
            )
        }
        return ValidationResult.valid()
    }

    fun validateDistrictAndDivision(division: String, district: String): ValidationResult {
        val divMatch = BangladeshLocations.divisions.any {
            it.slug.equals(division, ignoreCase = true) || it.nameEn.equals(division, ignoreCase = true)
        }
        val distMatch = BangladeshLocations.findDistrict(district) != null
        return if (divMatch && distMatch) {
            ValidationResult.valid()
        } else {
            ValidationResult.invalid(
                errorEn = "Select a valid Bangladesh Division and District.",
                errorBn = "বাংলাদেশের সঠিক বিভাগ এবং জেলা নির্বাচন করুন।"
            )
        }
    }

    fun toSeoSlug(input: String, suffixId: String = ""): String {
        val base = input.lowercase()
            .replace(Regex("[^a-z0-9\\s-]"), " ")
            .trim()
            .replace(Regex("\\s+"), "-")
            .take(70)
            .ifBlank { "job-circular" }
        return if (suffixId.isNotBlank()) "$base-${suffixId.take(8).lowercase()}" else base
    }
}
