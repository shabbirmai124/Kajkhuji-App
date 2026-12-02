package com.kajkhujibd.shared.model

import kotlinx.serialization.Serializable

@Serializable
enum class UserRole {
    SEEKER,
    EMPLOYER,
    SUPER_ADMIN
}

@Serializable
enum class ProfileMode {
    CORPORATE_TECH,
    MASS_MARKET
}

@Serializable
enum class EducationLevel(val labelEn: String, val labelBn: String) {
    BELOW_SSC("Below SSC", "এসএসসি-র নিচে"),
    SSC("SSC / Equivalent", "এসএসসি / সমমান"),
    HSC("HSC / Equivalent", "এইচএসসি / সমমান"),
    DIPLOMA("Diploma", "ডিপ্লোমা"),
    BACHELORS("Bachelor's / Honours", "স্নাতক / অনার্স"),
    MASTERS("Master's / MBA", "স্নাতকোত্তর / এমবিএ")
}

@Serializable
enum class CompanyVerificationStatus {
    PENDING_REVIEW,
    VERIFIED_BADGE,
    REJECTED,
    SUSPENDED
}

@Serializable
enum class JobSourceType {
    DIRECT_EMPLOYER,
    GOVT_BANK_CIRCULAR
}

@Serializable
enum class WorkplaceType(val labelEn: String, val labelBn: String) {
    ON_SITE("On-Site", "অফিসে"),
    HYBRID("Hybrid", "হাইব্রিড"),
    REMOTE_BD("Remote (BD)", "রিমোট (বাংলাদেশ)"),
    REMOTE_GLOBAL("Remote (Global)", "রিমোট (গ্লোবাল)")
}

@Serializable
enum class EmploymentType(val labelEn: String, val labelBn: String) {
    FULL_TIME("Full Time", "ফুল টাইম"),
    PART_TIME("Part Time", "পার্ট টাইম"),
    INTERNSHIP("Internship", "ইন্টার্নশিপ"),
    CONTRACT("Contract", "চুক্তিভিত্তিক"),
    DAILY_SHIFT("Daily Shift", "দৈনিক শিফট")
}

@Serializable
enum class SalaryCurrency {
    BDT,
    USD
}

@Serializable
enum class SalaryPeriod(val suffixEn: String, val suffixBn: String) {
    MONTHLY("/mo", "/মাস"),
    DAILY("/day", "/দিন"),
    HOURLY("/hr", "/ঘণ্টা")
}

@Serializable
enum class JobStatus {
    DRAFT,
    PENDING_APPROVAL,
    PUBLISHED,
    PAUSED_GHOST_RULE,
    CLOSED,
    EXPIRED
}

@Serializable
enum class ApplicationStage {
    APPLIED,
    CV_VIEWED,
    SHORTLISTED,
    INTERVIEW_SCHEDULED,
    OFFERED,
    REJECTED;

    val isPrivacyShieldUnlocked: Boolean
        get() = this == SHORTLISTED || this == INTERVIEW_SCHEDULED || this == OFFERED
}

@Serializable
enum class InterviewType(val labelEn: String, val labelBn: String) {
    IN_PERSON("In-Person Office", "সরাসরি অফিসে"),
    VIDEO_MEET("Video Call / Meet", "ভিডিও ইন্টারভিউ"),
    PHONE("Phone Call", "ফোন কল")
}

@Serializable
enum class PaymentGateway(val labelEn: String, val labelBn: String) {
    SSLCOMMERZ("SSLCommerz (Cards / MFS / Nagad)", "এসএসএলকমার্জ (কার্ড / নগদ / ব্যাংক)"),
    BKASH_TOKENIZED("bKash Tokenized Checkout", "বিকাশ টোকেনাইজড পেমেন্ট")
}

@Serializable
enum class PaymentProductType(
    val priceBdt: Int,
    val titleEn: String,
    val titleBn: String
) {
    JOB_BOOST_7_DAYS(499, "7-Day Urgent Job Boost", "৭-দিনের আর্জেন্ট জব বুস্ট"),
    EMPLOYER_PRO_MONTHLY(2499, "Employer Pro Monthly Plan", "এমপ্লয়ার প্রো মাসিক প্যাকেজ"),
    CANDIDATE_SKILL_PRO_PASS(149, "Verified Skill Pro Pass", "ভেরিফাইড স্কিল প্রো পাস")
}

@Serializable
enum class PaymentStatus {
    INITIATED,
    VALIDATED_SUCCESS,
    RISK_HOLD,
    FAILED,
    CANCELLED
}

@Serializable
enum class FcmEventType {
    CV_VIEWED,
    SHORTLISTED,
    INTERVIEW_SCHEDULED,
    OFFERED,
    REJECTED,
    NEW_ENCRYPTED_MESSAGE,
    PAYMENT_VALIDATED
}

@Serializable
enum class JobCategory(val slug: String, val labelEn: String, val labelBn: String) {
    ALL("all", "All Jobs", "সব চাকরি"),
    IT_ENGINEERING("it-engineering", "IT & Engineering", "আইটি ও ইঞ্জিনিয়ারিং"),
    RETAIL_SHOWROOM("retail-showroom", "Retail & Showroom", "রিয়েল ও শোরুম"),
    CORPORATE_FINANCE("corporate-finance", "Corporate & Finance", "কর্পোরেট ও ফাইন্যান্স"),
    DELIVERY_LOGISTICS("delivery-logistics", "Delivery & Logistics", "ডেলিভারি ও লজিস্টিকস"),
    GARMENTS_TEXTILE("garments-textile", "Garments & Textile", "গার্মেন্টস ও টেক্সটাইল"),
    GOVT_BANK("govt-bank", "Govt & Bank Circulars", "সরকারি ও ব্যাংক সার্কুলার")
}
