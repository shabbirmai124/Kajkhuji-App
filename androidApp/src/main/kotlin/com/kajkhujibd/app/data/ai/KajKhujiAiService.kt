package com.kajkhujibd.app.data.ai

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "KajKhujiAiService"
private const val MODEL_NAME = "gemini-3.8-flash"

data class ParsedCvResult(
    val fullNameEn: String,
    val fullNameBn: String,
    val institutionName: String,
    val highestEducation: String,
    val cgpaOrGrade: String,
    val totalExperienceMonths: Int,
    val skills: List<String>,
    val portfolioUrl: String,
    val summary: String
)

data class BilingualJdDraft(
    val titleEn: String,
    val titleBn: String,
    val descriptionEn: String,
    val descriptionBn: String,
    val suggestedSkills: List<String>
)

/**
 * Firebase AI Logic (Gemini 3.8 Flash) service powering:
 * 1. Automated CV Parser (Mode 1 Corporate/Graduate profile import)
 * 2. Intelligent Bilingual Job Description Drafting Assistant (Bangla & English side-by-side)
 */
class KajKhujiAiService {

    private val cvParserSchema = Schema.obj(
        properties = mapOf(
            "fullNameEn" to Schema.string(description = "Candidate full name in English"),
            "fullNameBn" to Schema.string(description = "Candidate full name transliterated to Bangla"),
            "institutionName" to Schema.string(description = "University, college, or school name"),
            "highestEducation" to Schema.enumeration(
                values = listOf("BELOW_SSC", "SSC", "HSC", "DIPLOMA", "BACHELORS", "MASTERS"),
                description = "Highest education enum"
            ),
            "cgpaOrGrade" to Schema.string(description = "CGPA or GPA grade string, e.g. 3.65/4.00"),
            "totalExperienceMonths" to Schema.integer(description = "Total work experience in months (0 if fresher)"),
            "skills" to Schema.array(
                items = Schema.string(),
                description = "Up to 12 normalized professional skill tags"
            ),
            "portfolioUrl" to Schema.string(description = "LinkedIn, GitHub, or portfolio URL if found, else empty"),
            "summary" to Schema.string(description = "Clean 2-3 sentence professional CV summary")
        )
    )

    private val bilingualJdSchema = Schema.obj(
        properties = mapOf(
            "titleEn" to Schema.string(description = "Clear job title in English"),
            "titleBn" to Schema.string(description = "Natural job title in Bangla"),
            "descriptionEn" to Schema.string(description = "Structured, inclusive, non-discriminatory job description in English with responsibilities and requirements"),
            "descriptionBn" to Schema.string(description = "Natural, clear Bangla translation of the structured job description"),
            "suggestedSkills" to Schema.array(
                items = Schema.string(),
                description = "5 to 10 normalized required skill tags"
            )
        )
    )

    private val cvParserModel by lazy {
        Firebase.ai.generativeModel(
            modelName = MODEL_NAME,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = cvParserSchema
            }
        )
    }

    private val jdDraftModel by lazy {
        Firebase.ai.generativeModel(
            modelName = MODEL_NAME,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = bilingualJdSchema
            }
        )
    }

    suspend fun parseCvText(rawCvText: String): Result<ParsedCvResult> {
        return try {
            val prompt = """
                You are KajKhuji's Bangladesh career CV parser.
                Extract structured candidate profile fields from the CV text below.
                Normalize Bangladesh degrees (SSC, HSC, Diploma, BSc/BBA/BA -> BACHELORS, MSc/MBA/MA -> MASTERS).
                Return clean normalized skill tags suitable for Bangladesh job matching.
                CV TEXT:
                ${rawCvText.take(3500)}
            """.trimIndent()

            val response = withTimeout(60_000L) {
                cvParserModel.generateContent(prompt)
            }
            val jsonText = response.text?.takeIf { it.isNotBlank() }
                ?: return Result.failure(IllegalStateException("AI parser returned an empty response."))

            val obj = JSONObject(jsonText)
            val skillsArray = obj.optJSONArray("skills")
            val skills = buildList {
                if (skillsArray != null) {
                    for (i in 0 until skillsArray.length().coerceAtMost(12)) {
                        val s = skillsArray.optString(i).trim()
                        if (s.isNotEmpty()) add(s)
                    }
                }
            }

            Result.success(
                ParsedCvResult(
                    fullNameEn = obj.optString("fullNameEn", "").trim(),
                    fullNameBn = obj.optString("fullNameBn", "").trim(),
                    institutionName = obj.optString("institutionName", "").trim(),
                    highestEducation = obj.optString("highestEducation", "BACHELORS"),
                    cgpaOrGrade = obj.optString("cgpaOrGrade", "").trim(),
                    totalExperienceMonths = obj.optInt("totalExperienceMonths", 0).coerceIn(0, 600),
                    skills = skills,
                    portfolioUrl = obj.optString("portfolioUrl", "").trim(),
                    summary = obj.optString("summary", "").trim()
                )
            )
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "CV parsing timed out", e)
            Result.failure(Exception("CV parsing timed out after 60 seconds. Please try again."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "CV parsing failed", e)
            Result.failure(e)
        }
    }

    suspend fun draftBilingualJobDescription(
        bulletPoints: String,
        categoryHint: String
    ): Result<BilingualJdDraft> {
        return try {
            val prompt = """
                You are KajKhuji's Bilingual HR Recruitment Assistant for Bangladesh.
                Based on the employer's brief notes below (which may be in Bangla or English), generate a clean, structured, non-discriminatory job circular in BOTH English and natural Bangla side-by-side.
                Do not include gender/age discrimination or unlawful fees.
                Category: $categoryHint
                Employer Notes:
                ${bulletPoints.take(2000)}
            """.trimIndent()

            val response = withTimeout(60_000L) {
                jdDraftModel.generateContent(prompt)
            }
            val jsonText = response.text?.takeIf { it.isNotBlank() }
                ?: return Result.failure(IllegalStateException("AI assistant returned an empty response."))

            val obj = JSONObject(jsonText)
            val skillsArray = obj.optJSONArray("suggestedSkills")
            val skills = buildList {
                if (skillsArray != null) {
                    for (i in 0 until skillsArray.length().coerceAtMost(10)) {
                        val s = skillsArray.optString(i).trim()
                        if (s.isNotEmpty()) add(s)
                    }
                }
            }

            Result.success(
                BilingualJdDraft(
                    titleEn = obj.optString("titleEn", "").trim(),
                    titleBn = obj.optString("titleBn", "").trim(),
                    descriptionEn = obj.optString("descriptionEn", "").trim(),
                    descriptionBn = obj.optString("descriptionBn", "").trim(),
                    suggestedSkills = skills
                )
            )
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "JD drafting timed out", e)
            Result.failure(Exception("AI drafting timed out after 60 seconds. Please try again."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "JD drafting failed", e)
            Result.failure(e)
        }
    }
}
