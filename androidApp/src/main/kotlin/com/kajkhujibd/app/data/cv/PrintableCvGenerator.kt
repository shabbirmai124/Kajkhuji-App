package com.kajkhujibd.app.data.cv

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import com.kajkhujibd.app.data.remote.SeekerProfileDoc
import com.kajkhujibd.app.data.remote.SkillBadgeDoc
import java.io.File
import java.io.FileOutputStream
import java.security.MessageDigest

/**
 * Generates a clean, professionally formatted 1-Page Printable A4 PDF CV directly on-device
 * using Android PdfDocument, complete with a verification QR matrix for earned KajKhuji skill badges.
 */
object PrintableCvGenerator {

    fun generateAndSharePdfCv(
        context: Context,
        profile: SeekerProfileDoc,
        email: String,
        phone: String,
        badges: List<SkillBadgeDoc>
    ): Result<File> {
        return runCatching {
            val document = PdfDocument()
            // Standard A4 in PostScript points (72 dpi): 595 x 842
            val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
            val page = document.startPage(pageInfo)
            val canvas = page.canvas

            val emeraldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#006B4E") }
            val goldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#D96B27") }
            val lightSagePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#ECF2EF") }
            val dividerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#D3DFDA")
                strokeWidth = 1f
            }

            // Header Banner
            canvas.drawRect(0f, 0f, 595f, 136f, emeraldPaint)
            canvas.drawRect(0f, 132f, 595f, 136f, goldPaint)

            val namePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                textSize = 24f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            }
            val subHeaderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#D2F7E8")
                textSize = 11.5f
            }

            canvas.drawText(profile.fullNameEn.ifBlank { "KajKhuji Candidate" }, 36f, 52f, namePaint)
            if (profile.fullNameBn.isNotBlank()) {
                canvas.drawText(profile.fullNameBn, 36f, 74f, subHeaderPaint)
            }
            val contactLine = listOfNotNull(
                "${profile.thanaArea}, ${profile.district}, ${profile.division}",
                phone.takeIf { it.isNotBlank() },
                email.takeIf { it.isNotBlank() }
            ).joinToString("  •  ")
            canvas.drawText(contactLine, 36f, 102f, subHeaderPaint)
            if (profile.portfolioUrl.isNotBlank()) {
                canvas.drawText("Portfolio: ${profile.portfolioUrl}", 36f, 120f, subHeaderPaint)
            }

            // Draw verification QR matrix in top-right header
            val qrPayload = "https://kajkhujibd.com/verify/${profile.userId}/${badges.count { it.passed }}"
            drawVerificationQrMatrix(canvas, qrPayload, 488f, 22f, 76f)

            val sectionPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#006B4E")
                textSize = 13f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            }
            val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#18221F")
                textSize = 11f
            }
            val mutedPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#4B5C56")
                textSize = 10f
            }

            var y = 172f

            // Career Summary
            canvas.drawText("CAREER SUMMARY", 36f, y, sectionPaint)
            y += 8f
            canvas.drawLine(36f, y, 559f, y, dividerPaint)
            y += 18f
            val summaryText = profile.cvSummaryText.ifBlank {
                "Verified KajKhuji candidate based in ${profile.thanaArea}, ${profile.district} with ${profile.totalExperienceMonths} months of experience, seeking roles aligned with ${profile.skills.take(5).joinToString(", ")}."
            }
            for (line in wrapText(summaryText, bodyPaint, 520f).take(5)) {
                canvas.drawText(line, 36f, y, bodyPaint)
                y += 16f
            }

            y += 14f
            // Education & Experience Grid
            canvas.drawText("EDUCATION & EXPERIENCE", 36f, y, sectionPaint)
            y += 8f
            canvas.drawLine(36f, y, 559f, y, dividerPaint)
            y += 20f

            val expLabel = if (profile.totalExperienceMonths == 0) {
                "Fresher (0 Months)"
            } else {
                val yrs = profile.totalExperienceMonths / 12
                val mos = profile.totalExperienceMonths % 12
                buildString {
                    if (yrs > 0) append("$yrs yr${if (yrs > 1) "s" else ""} ")
                    if (mos > 0) append("$mos mo${if (mos > 1) "s" else ""}")
                }.trim()
            }
            canvas.drawText("Highest Education: ${profile.highestEducation.replace('_', ' ')}", 36f, y, bodyPaint)
            canvas.drawText("Total Experience: $expLabel", 320f, y, bodyPaint)
            y += 18f
            if (profile.institutionName.isNotBlank()) {
                canvas.drawText("Institution: ${profile.institutionName}", 36f, y, bodyPaint)
            }
            if (profile.cgpaOrGrade.isNotBlank()) {
                canvas.drawText("CGPA / Grade: ${profile.cgpaOrGrade}", 320f, y, bodyPaint)
            }
            y += 18f
            if (profile.expectedSalaryMinBdt > 0) {
                canvas.drawText("Minimum Expected Salary: BDT ${profile.expectedSalaryMinBdt}/month", 36f, y, mutedPaint)
                y += 16f
            }

            y += 14f
            // Skills Section
            canvas.drawText("CORE SKILLS", 36f, y, sectionPaint)
            y += 8f
            canvas.drawLine(36f, y, 559f, y, dividerPaint)
            y += 18f

            var chipX = 36f
            var chipY = y
            val chipTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#004D38")
                textSize = 10.5f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            }
            for (skill in profile.skills.take(18)) {
                val tw = chipTextPaint.measureText(skill) + 18f
                if (chipX + tw > 555f) {
                    chipX = 36f
                    chipY += 26f
                }
                canvas.drawRoundRect(RectF(chipX, chipY - 14f, chipX + tw, chipY + 6f), 6f, 6f, lightSagePaint)
                canvas.drawText(skill, chipX + 9f, chipY, chipTextPaint)
                chipX += tw + 8f
            }
            y = chipY + 34f

            // Verified KajKhuji Skill Badges
            val passedBadges = badges.filter { it.passed }
            canvas.drawText("VERIFIED KAJKHUJI SKILL BADGES", 36f, y, sectionPaint)
            y += 8f
            canvas.drawLine(36f, y, 559f, y, dividerPaint)
            y += 20f
            if (passedBadges.isEmpty()) {
                canvas.drawText("Complete 5-minute Skill Assessments in KajKhuji to earn verified badges.", 36f, y, mutedPaint)
            } else {
                for (badge in passedBadges.take(6)) {
                    canvas.drawRoundRect(RectF(36f, y - 13f, 559f, y + 11f), 6f, 6f, lightSagePaint)
                    canvas.drawText(
                        "✓  ${badge.badgeTitleEn} (${badge.scorePercent}% Verified Score)",
                        46f,
                        y + 2f,
                        chipTextPaint
                    )
                    y += 30f
                }
            }

            // Footer Verification Stamp
            canvas.drawLine(36f, 792f, 559f, 792f, dividerPaint)
            canvas.drawText(
                "Generated via KajKhuji (কাজখুঁজি) Free Printable CV Builder • Verify ID: ${profile.userId.take(12).uppercase()}",
                36f,
                812f,
                mutedPaint
            )

            document.finishPage(page)

            val cvDir = File(context.cacheDir, "cvs").apply { mkdirs() }
            val safeName = profile.fullNameEn.lowercase().replace(Regex("[^a-z0-9]+"), "_").ifBlank { "candidate" }
            val outFile = File(cvDir, "KajKhuji_CV_${safeName}.pdf")
            FileOutputStream(outFile).use { fos ->
                document.writeTo(fos)
            }
            document.close()

            // Launch Android share/view chooser safely via FileProvider
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", outFile)
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "CV - ${profile.fullNameEn} (KajKhuji)")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = Intent.createChooser(shareIntent, "Share or Print PDF CV").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)

            outFile
        }
    }

    private fun wrapText(text: String, paint: Paint, maxWidth: Float): List<String> {
        val words = text.split(Regex("\\s+"))
        val lines = mutableListOf<String>()
        var current = StringBuilder()
        for (word in words) {
            val test = if (current.isEmpty()) word else "$current $word"
            if (paint.measureText(test) <= maxWidth) {
                current = StringBuilder(test)
            } else {
                if (current.isNotEmpty()) lines.add(current.toString())
                current = StringBuilder(word)
            }
        }
        if (current.isNotEmpty()) lines.add(current.toString())
        return lines
    }

    /**
     * Draws a crisp deterministic verification QR-style matrix encoding the candidate's badge verification hash.
     */
    private fun drawVerificationQrMatrix(
        canvas: Canvas,
        payload: String,
        left: Float,
        top: Float,
        size: Float
    ) {
        val bg = Paint().apply { color = Color.WHITE }
        val fg = Paint().apply { color = Color.parseColor("#004D38") }
        canvas.drawRoundRect(RectF(left - 4f, top - 4f, left + size + 4f, top + size + 4f), 6f, 6f, bg)

        val grid = 15
        val cell = size / grid
        val hash = MessageDigest.getInstance("SHA-256").digest(payload.toByteArray())

        fun drawFinder(startR: Int, startC: Int) {
            for (r in 0 until 5) {
                for (c in 0 until 5) {
                    val border = r == 0 || r == 4 || c == 0 || c == 4
                    val center = r == 2 && c == 2
                    if (border || center) {
                        canvas.drawRect(
                            left + (startC + c) * cell,
                            top + (startR + r) * cell,
                            left + (startC + c + 1) * cell,
                            top + (startR + r + 1) * cell,
                            fg
                        )
                    }
                }
            }
        }

        drawFinder(0, 0)
        drawFinder(0, grid - 5)
        drawFinder(grid - 5, 0)

        var bitIdx = 0
        for (r in 0 until grid) {
            for (c in 0 until grid) {
                val inTopLeft = r < 6 && c < 6
                val inTopRight = r < 6 && c >= grid - 6
                val inBotLeft = r >= grid - 6 && c < 6
                if (inTopLeft || inTopRight || inBotLeft) continue
                val byteVal = hash[(bitIdx / 8) % hash.size].toInt()
                val bit = (byteVal shr (bitIdx % 8)) and 1
                bitIdx++
                if (bit == 1) {
                    canvas.drawRect(
                        left + c * cell,
                        top + r * cell,
                        left + (c + 1) * cell,
                        top + (r + 1) * cell,
                        fg
                    )
                }
            }
        }
    }
}
