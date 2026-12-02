package com.kajkhujibd.app.ui.seeker

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kajkhujibd.app.data.remote.SeekerProfileDoc
import com.kajkhujibd.app.security.SecureScreenEffect
import com.kajkhujibd.app.ui.components.BangladeshLocationPicker
import com.kajkhujibd.app.ui.theme.BengalEmerald
import com.kajkhujibd.app.ui.theme.JetBrainsMonoFamily
import com.kajkhujibd.app.ui.theme.ScamCrimson
import com.kajkhujibd.app.ui.theme.VerifiedGreen
import com.kajkhujibd.app.ui.theme.t
import com.kajkhujibd.app.viewmodel.AiTaskState
import com.kajkhujibd.app.viewmodel.KajKhujiViewModel
import com.kajkhujibd.app.viewmodel.UiState
import com.kajkhujibd.shared.i18n.AppLanguage
import com.kajkhujibd.shared.model.EducationLevel
import com.kajkhujibd.shared.model.ProfileMode

private val VISUAL_SKILL_SUGGESTIONS = listOf(
    "Cashier & POS", "Showroom Sales", "Delivery Rider", "bKash / Nagad Billing",
    "Excel & Office", "Accounting & VAT", "Garments Merchandising", "Electrician",
    "Customer Support", "Kotlin & Android", "SQL & Backend", "Digital Marketing",
    "English Communication", "Supply Chain", "Graphic Design"
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SeekerProfileScreen(
    language: AppLanguage,
    viewModel: KajKhujiViewModel
) {
    val context = LocalContext.current
    val profileState by viewModel.seekerProfile.collectAsStateWithLifecycle()
    val piiState by viewModel.privateInfo.collectAsStateWithLifecycle()
    val sessionsState by viewModel.deviceSessions.collectAsStateWithLifecycle()
    val cvParseState by viewModel.cvParseState.collectAsStateWithLifecycle()

    val savedProfile = (profileState as? UiState.Success)?.data
    val savedPii = (piiState as? UiState.Success)?.data
    val sessions = (sessionsState as? UiState.Success)?.data ?: emptyList()

    var builderMode by remember { mutableStateOf(0) } // 0 = Guided Visual Cards, 1 = Automated CV Import
    var fullNameEn by remember { mutableStateOf("") }
    var fullNameBn by remember { mutableStateOf("") }
    var division by remember { mutableStateOf("Dhaka") }
    var district by remember { mutableStateOf("Dhaka") }
    var thana by remember { mutableStateOf("Mirpur") }
    var education by remember { mutableStateOf(EducationLevel.BACHELORS.name) }
    var institution by remember { mutableStateOf("") }
    var cgpa by remember { mutableStateOf("") }
    var expMonths by remember { mutableStateOf("0") }
    var expectedSalary by remember { mutableStateOf("25000") }
    var cvSummary by remember { mutableStateOf("") }
    var customSkillInput by remember { mutableStateOf("") }
    val skills = remember { mutableStateListOf<String>() }

    var phoneNumber by remember { mutableStateOf("") }
    var securityPin by remember { mutableStateOf("") }
    var pasteCvText by remember { mutableStateOf("") }
    var initialized by remember { mutableStateOf(false) }

    // Protect screen when typing sensitive 6-digit E2EE Security PIN
    SecureScreenEffect(enabled = securityPin.isNotEmpty())

    LaunchedEffect(savedProfile, savedPii) {
        if (!initialized && savedProfile != null) {
            fullNameEn = savedProfile.fullNameEn
            fullNameBn = savedProfile.fullNameBn
            division = savedProfile.division.ifBlank { "Dhaka" }
            district = savedProfile.district.ifBlank { "Dhaka" }
            thana = savedProfile.thanaArea.ifBlank { "Mirpur" }
            education = savedProfile.highestEducation.ifBlank { EducationLevel.BACHELORS.name }
            institution = savedProfile.institutionName
            cgpa = savedProfile.cgpaOrGrade
            expMonths = savedProfile.totalExperienceMonths.toString()
            expectedSalary = savedProfile.expectedSalaryMinBdt.toString()
            cvSummary = savedProfile.cvSummaryText
            skills.clear()
            skills.addAll(savedProfile.skills)
            initialized = true
        }
        if (savedPii != null && phoneNumber.isBlank()) {
            phoneNumber = savedPii.phoneNumber
        }
    }

    val pdfPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            viewModel.parsePdfCvWithAi(uri)
        }
    }

    val completeness = remember(fullNameEn, skills.size, cvSummary, institution, expectedSalary) {
        var score = 20
        if (fullNameEn.isNotBlank()) score += 20
        if (skills.isNotEmpty()) score += 25
        if (institution.isNotBlank()) score += 15
        if (cvSummary.isNotBlank()) score += 10
        if ((expectedSalary.toIntOrNull() ?: 0) > 0) score += 10
        score.coerceAtMost(100)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Completeness Header & Free Printable PDF CV Download
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shape = MaterialTheme.shapes.large,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = language.t("Career Profile Strength", "ক্যারিয়ার প্রোফাইল সম্পূর্ণতা"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "$completeness%",
                        fontFamily = JetBrainsMonoFamily,
                        style = MaterialTheme.typography.titleMedium,
                        color = BengalEmerald,
                        fontWeight = FontWeight.Bold
                    )
                }
                LinearProgressIndicator(
                    progress = { completeness / 100f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(999.dp))
                )
                OutlinedButton(
                    onClick = { viewModel.generatePrintablePdfCv(context) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("download_pdf_cv_button")
                ) {
                    Icon(Icons.Filled.PictureAsPdf, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        language.t(
                            "Download Free 1-Page Printable PDF CV + QR",
                            "বিনামূল্যে ১-পৃষ্ঠার প্রিন্টেবল পিডিএফ সিভি ডাউনলোড"
                        )
                    )
                }
            }
        }

        // Dual-Mode Builder Switcher
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            SegmentedButton(
                selected = builderMode == 0,
                onClick = { builderMode = 0 },
                shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                modifier = Modifier.testTag("mode_visual_builder")
            ) {
                Text(language.t("Guided Visual Cards", "সহজ ভিজ্যুয়াল কার্ড"), maxLines = 1)
            }
            SegmentedButton(
                selected = builderMode == 1,
                onClick = { builderMode = 1 },
                shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                modifier = Modifier.testTag("mode_ai_cv_import")
            ) {
                Text(language.t("AI CV Import (PDF)", "এআই সিভি ইমপোর্ট"), maxLines = 1)
            }
        }

        // Mode 1: Automated AI CV Import (PDF or Paste Text)
        if (builderMode == 1) {
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
                shape = MaterialTheme.shapes.large,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.AutoAwesome, null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = language.t(
                                "Upload PDF (<=2 MB) or Paste CV to Auto-Fill",
                                "পিডিএফ সিভি আপলোড করুন বা টেক্সট পেস্ট করে অটো-ফিল করুন"
                            ),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Button(
                        onClick = { pdfPickerLauncher.launch(arrayOf("application/pdf")) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("upload_pdf_cv_button")
                    ) {
                        Icon(Icons.Filled.UploadFile, null)
                        Spacer(Modifier.width(8.dp))
                        Text(language.t("Choose PDF CV (Magic-Byte Verified)", "পিডিএফ সিভি নির্বাচন করুন"))
                    }
                    OutlinedTextField(
                        value = pasteCvText,
                        onValueChange = { pasteCvText = it },
                        label = { Text(language.t("Or paste CV text here", "অথবা আপনার সিভির বিবরণ এখানে পেস্ট করুন")) },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedButton(
                        onClick = { viewModel.parseRawCvTextWithAi(pasteCvText) },
                        enabled = cvParseState !is AiTaskState.Loading,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("parse_cv_text_button")
                    ) {
                        Text(language.t("Extract Profile with AI", "এআই দিয়ে প্রোফাইল তৈরি করুন"))
                    }

                    when (val aiState = cvParseState) {
                        is AiTaskState.Loading -> {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                                Text(language.t("Extracting structured career fields...", "সিভি বিশ্লেষণ করা হচ্ছে..."))
                            }
                        }
                        is AiTaskState.Error -> {
                            Text(
                                text = aiState.message,
                                color = ScamCrimson,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        is AiTaskState.Success -> {
                            val parsed = aiState.data
                            Surface(
                                color = MaterialTheme.colorScheme.surface,
                                shape = MaterialTheme.shapes.medium,
                                border = BorderStroke(1.dp, VerifiedGreen),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = language.t(
                                            "AI Extracted Preview — Review & Apply Below:",
                                            "এআই বিশ্লেষিত তথ্য — যাচাই করে যুক্ত করুন:"
                                        ),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = VerifiedGreen,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text("${parsed.fullNameEn} • ${parsed.highestEducation} • ${parsed.totalExperienceMonths} mo")
                                    Text(parsed.skills.joinToString(", "), style = MaterialTheme.typography.bodySmall)
                                    Button(
                                        onClick = {
                                            if (parsed.fullNameEn.isNotBlank()) fullNameEn = parsed.fullNameEn
                                            if (parsed.fullNameBn.isNotBlank()) fullNameBn = parsed.fullNameBn
                                            if (parsed.institutionName.isNotBlank()) institution = parsed.institutionName
                                            if (parsed.cgpaOrGrade.isNotBlank()) cgpa = parsed.cgpaOrGrade
                                            if (parsed.highestEducation.isNotBlank()) education = parsed.highestEducation
                                            expMonths = parsed.totalExperienceMonths.toString()
                                            if (parsed.summary.isNotBlank()) cvSummary = parsed.summary
                                            parsed.skills.forEach { sk ->
                                                if (sk.isNotBlank() && skills.none { it.equals(sk, ignoreCase = true) }) {
                                                    skills.add(sk)
                                                }
                                            }
                                            viewModel.resetCvParseState()
                                            builderMode = 0
                                        },
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(language.t("Apply Extracted Fields to Form", "ফর্মে যুক্ত করুন"))
                                    }
                                }
                            }
                        }
                        is AiTaskState.Idle -> Unit
                    }
                }
            }
        }

        // Core Identity, Commute Location & Guided Visual Skill Cards
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shape = MaterialTheme.shapes.large,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = language.t("Personal & Commute Profile", "ব্যক্তিগত ও লোকেশন তথ্য"),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                OutlinedTextField(
                    value = fullNameEn,
                    onValueChange = { fullNameEn = it },
                    label = { Text(language.t("Full Name (English)", "পূর্ণ নাম (ইংরেজি)")) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("profile_name_en_input")
                )
                OutlinedTextField(
                    value = fullNameBn,
                    onValueChange = { fullNameBn = it },
                    label = { Text(language.t("Full Name (Bangla - Optional)", "পূর্ণ নাম (বাংলা - ঐচ্ছিক)")) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                BangladeshLocationPicker(
                    selectedDivision = division,
                    selectedDistrict = district,
                    selectedThana = thana,
                    language = language,
                    onLocationChanged = { d, dist, t ->
                        division = d
                        district = dist
                        thana = t
                    }
                )

                Text(
                    text = language.t("Highest Education (Tap to Select)", "সর্বোচ্চ শিক্ষাগত যোগ্যতা"),
                    style = MaterialTheme.typography.labelLarge
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    EducationLevel.entries.forEach { level ->
                        FilterChip(
                            selected = education == level.name,
                            onClick = { education = level.name },
                            label = { Text(if (language == AppLanguage.BN) level.labelBn else level.labelEn) }
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = institution,
                        onValueChange = { institution = it },
                        label = { Text(language.t("Institution", "শিক্ষাপ্রতিষ্ঠান")) },
                        singleLine = true,
                        modifier = Modifier.weight(1.4f)
                    )
                    OutlinedTextField(
                        value = cgpa,
                        onValueChange = { cgpa = it },
                        label = { Text(language.t("CGPA/GPA", "সিজিপিএ")) },
                        singleLine = true,
                        modifier = Modifier.weight(0.8f)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = expMonths,
                        onValueChange = { expMonths = it.filter { c -> c.isDigit() } },
                        label = { Text(language.t("Experience (Months)", "অভিজ্ঞতা (মাস)")) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = expectedSalary,
                        onValueChange = { expectedSalary = it.filter { c -> c.isDigit() } },
                        label = { Text(language.t("Expected Min Salary (৳)", "প্রত্যাশিত বেতন (৳)")) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                Text(
                    text = language.t("Tap Your Practical Skills", "আপনার দক্ষতাগুলো নির্বাচন করুন"),
                    style = MaterialTheme.typography.labelLarge
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    (VISUAL_SKILL_SUGGESTIONS + skills).distinct().forEach { skill ->
                        val selected = skills.contains(skill)
                        FilterChip(
                            selected = selected,
                            onClick = {
                                if (selected) skills.remove(skill) else skills.add(skill)
                            },
                            label = { Text(skill) }
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = customSkillInput,
                        onValueChange = { customSkillInput = it },
                        label = { Text(language.t("Add custom skill", "নতুন দক্ষতা যোগ করুন")) },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedButton(
                        onClick = {
                            val trimmed = customSkillInput.trim()
                            if (trimmed.isNotBlank() && !skills.contains(trimmed)) {
                                skills.add(trimmed)
                                customSkillInput = ""
                            }
                        },
                        modifier = Modifier.height(52.dp)
                    ) {
                        Text(language.t("Add", "যোগ"))
                    }
                }

                OutlinedTextField(
                    value = cvSummary,
                    onValueChange = { cvSummary = it },
                    label = { Text(language.t("Short Career Summary", "সংক্ষিপ্ত ক্যারিয়ার সারাংশ")) },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // Security, BD Phone Privacy Shield & 6-Digit E2EE Backup PIN
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shape = MaterialTheme.shapes.large,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Security, null, tint = BengalEmerald)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = language.t("Privacy Shield & E2EE Key Backup", "প্রাইভেসি শিল্ড ও সিকিউরিটি পিন"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                OutlinedTextField(
                    value = phoneNumber,
                    onValueChange = { phoneNumber = it },
                    label = { Text(language.t("BD Mobile (+8801XXXXXXXXX)", "বাংলাদেশি মোবাইল নম্বর (01XXXXXXXXX)")) },
                    supportingText = {
                        Text(
                            language.t(
                                "Stored in private vault — hidden from employers until shortlisted.",
                                "শুধুমাত্র শর্টলিস্ট হলেই নিয়োগকর্তা এই নম্বর দেখতে পাবেন।"
                            )
                        )
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("profile_phone_input")
                )
                OutlinedTextField(
                    value = securityPin,
                    onValueChange = { securityPin = it.filter { c -> c.isDigit() }.take(6) },
                    label = {
                        Text(
                            language.t(
                                "6-Digit E2EE Backup PIN (Avoid 123456/000000)",
                                "৬-সংখ্যার সিকিউরিটি পিন (E2EE ব্যাকআপ)"
                            )
                        )
                    },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("profile_pin_input")
                )

                Button(
                    onClick = {
                        viewModel.saveProfile(
                            profile = SeekerProfileDoc(
                                userId = viewModel.currentUserId,
                                fullNameEn = fullNameEn.trim(),
                                fullNameBn = fullNameBn.trim(),
                                profileMode = if (builderMode == 1) ProfileMode.CORPORATE_TECH.name else ProfileMode.MASS_MARKET.name,
                                division = division,
                                district = district,
                                thanaArea = thana,
                                highestEducation = education,
                                institutionName = institution.trim(),
                                cgpaOrGrade = cgpa.trim(),
                                totalExperienceMonths = expMonths.toIntOrNull() ?: 0,
                                expectedSalaryMinBdt = expectedSalary.toIntOrNull() ?: 25000,
                                skills = skills.toList(),
                                cvSummaryText = cvSummary.trim(),
                                completenessPercent = completeness
                            ),
                            phone = phoneNumber.trim(),
                            securityPin = securityPin.trim()
                        )
                        securityPin = ""
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BengalEmerald),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("save_profile_button")
                ) {
                    Icon(Icons.Filled.Save, null)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        language.t("Save Profile & Security Settings", "প্রোফাইল ও নিরাপত্তা সংরক্ষণ করুন"),
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Active Device Sessions with Remote Revoke
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shape = MaterialTheme.shapes.large,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Devices, null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = language.t("Active Logged-In Devices", "সক্রিয় ডিভাইস সেশনসমূহ"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                if (sessions.isEmpty()) {
                    Text(
                        text = language.t("Current device session active.", "বর্তমান ডিভাইস সেশন সক্রিয় আছে।"),
                        style = MaterialTheme.typography.bodySmall
                    )
                } else {
                    sessions.forEachIndexed { idx, session ->
                        if (idx > 0) HorizontalDivider()
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = session.deviceName.ifBlank { "Android Device" },
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Text(
                                    text = if (session.revoked) {
                                        language.t("Revoked", "বাতিল করা হয়েছে")
                                    } else {
                                        language.t("Active • ${session.platform}", "সক্রিয় • ${session.platform}")
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (session.revoked) ScamCrimson else VerifiedGreen
                                )
                            }
                            if (!session.revoked) {
                                OutlinedButton(
                                    onClick = { viewModel.revokeSession(session.id) },
                                    modifier = Modifier.height(44.dp)
                                ) {
                                    Text(language.t("Revoke", "লগআউট"))
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))
    }
}
