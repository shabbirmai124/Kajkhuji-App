package com.kajkhujibd.app.ui.employer

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.PostAdd
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kajkhujibd.app.data.remote.ApplicationDoc
import com.kajkhujibd.app.data.remote.CompanyDoc
import com.kajkhujibd.app.security.PdfSanitizer
import com.kajkhujibd.app.ui.components.BangladeshLocationPicker
import com.kajkhujibd.app.ui.components.HorizontalChipBar
import com.kajkhujibd.app.ui.components.VerifiedEmployerShield
import com.kajkhujibd.app.ui.components.formatBdtAmount
import com.kajkhujibd.app.ui.theme.BengalEmerald
import com.kajkhujibd.app.ui.theme.JetBrainsMonoFamily
import com.kajkhujibd.app.ui.theme.ScamCrimson
import com.kajkhujibd.app.ui.theme.TerracottaGold
import com.kajkhujibd.app.ui.theme.VerifiedGreen
import com.kajkhujibd.app.ui.theme.t
import com.kajkhujibd.app.viewmodel.AiTaskState
import com.kajkhujibd.app.viewmodel.KajKhujiViewModel
import com.kajkhujibd.app.viewmodel.UiState
import com.kajkhujibd.shared.i18n.AppLanguage
import com.kajkhujibd.shared.model.CompanyVerificationStatus
import com.kajkhujibd.shared.model.EmploymentType
import com.kajkhujibd.shared.model.JobCategory
import com.kajkhujibd.shared.model.PaymentGateway
import com.kajkhujibd.shared.model.PaymentProductType
import com.kajkhujibd.shared.model.SalaryPeriod
import com.kajkhujibd.shared.model.WorkplaceType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun EmployerWorkspaceScreen(
    language: AppLanguage,
    viewModel: KajKhujiViewModel,
    onOpenE2eeChat: (ApplicationDoc) -> Unit
) {
    val companiesState by viewModel.myCompanies.collectAsStateWithLifecycle()
    val jobsState by viewModel.myEmployerJobs.collectAsStateWithLifecycle()
    val appsState by viewModel.employerApplications.collectAsStateWithLifecycle()
    val paymentsState by viewModel.myPayments.collectAsStateWithLifecycle()

    val companies = (companiesState as? UiState.Success)?.data ?: emptyList()
    val jobs = (jobsState as? UiState.Success)?.data ?: emptyList()
    val apps = (appsState as? UiState.Success)?.data ?: emptyList()
    val payments = (paymentsState as? UiState.Success)?.data ?: emptyList()

    var subTab by remember { mutableIntStateOf(0) } // 0 = ATS Pipeline, 1 = Post Job, 2 = Company & Billing

    Column(modifier = Modifier.fillMaxSize()) {
        SingleChoiceSegmentedButtonRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            SegmentedButton(
                selected = subTab == 0,
                onClick = { subTab = 0 },
                shape = SegmentedButtonDefaults.itemShape(0, 3),
                modifier = Modifier.testTag("employer_tab_ats")
            ) {
                Text(language.t("ATS (${apps.size})", "এটিএস (${apps.size})"), maxLines = 1)
            }
            SegmentedButton(
                selected = subTab == 1,
                onClick = { subTab = 1 },
                shape = SegmentedButtonDefaults.itemShape(1, 3),
                modifier = Modifier.testTag("employer_tab_post_job")
            ) {
                Text(language.t("Post Job", "চাকরি পোস্ট"), maxLines = 1)
            }
            SegmentedButton(
                selected = subTab == 2,
                onClick = { subTab = 2 },
                shape = SegmentedButtonDefaults.itemShape(2, 3),
                modifier = Modifier.testTag("employer_tab_company")
            ) {
                Text(language.t("Company", "কোম্পানি"), maxLines = 1)
            }
        }

        when (subTab) {
            0 -> EmployerAtsPipelinePanel(
                jobs = jobs,
                applications = apps,
                language = language,
                viewModel = viewModel,
                onOpenE2eeChat = onOpenE2eeChat
            )
            1 -> EmployerPostJobWizard(
                companies = companies,
                language = language,
                viewModel = viewModel,
                onGoToCompanyTab = { subTab = 2 }
            )
            2 -> CompanyVerificationAndBillingPanel(
                companies = companies,
                jobs = jobs,
                payments = payments,
                language = language,
                viewModel = viewModel
            )
        }
    }
}

@Composable
private fun EmployerPostJobWizard(
    companies: List<CompanyDoc>,
    language: AppLanguage,
    viewModel: KajKhujiViewModel,
    onGoToCompanyTab: () -> Unit
) {
    val jdDraftState by viewModel.jdDraftState.collectAsStateWithLifecycle()

    if (companies.isEmpty()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(Icons.Filled.Business, null, tint = BengalEmerald, modifier = Modifier.size(48.dp))
            Text(
                text = language.t(
                    "Law 2: Zero Anonymous Employers",
                    "নীতিমালা ২: বেনামী নিয়োগকর্তা নিষিদ্ধ"
                ),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = language.t(
                    "Register your verified company profile with Trade License or NBR e-TIN before posting job circulars.",
                    "চাকরির বিজ্ঞাপন পোস্ট করার আগে ট্রেড লাইসেন্স বা ই-টিন দিয়ে আপনার কোম্পানি নিবন্ধন করুন।"
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Button(
                onClick = onGoToCompanyTab,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text(language.t("Register Company Now", "এখনই কোম্পানি নিবন্ধন করুন"))
            }
        }
        return
    }

    val defaultCompany = companies.firstOrNull {
        it.verificationStatus == CompanyVerificationStatus.VERIFIED_BADGE.name
    } ?: companies.first()
    var selectedCompanyId by remember(companies) { mutableStateOf(defaultCompany.id) }
    val selectedCompany = companies.firstOrNull { it.id == selectedCompanyId } ?: defaultCompany

    var titleEn by remember { mutableStateOf("") }
    var titleBn by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(JobCategory.IT_ENGINEERING.name) }
    var workplace by remember { mutableStateOf(WorkplaceType.ON_SITE.name) }
    var employment by remember { mutableStateOf(EmploymentType.FULL_TIME.name) }
    var division by remember(selectedCompany.id) { mutableStateOf(selectedCompany.division.ifBlank { "Dhaka" }) }
    var district by remember(selectedCompany.id) { mutableStateOf(selectedCompany.district.ifBlank { "Dhaka" }) }
    var thana by remember(selectedCompany.id) { mutableStateOf(selectedCompany.thanaArea.ifBlank { "Banani" }) }
    var salaryMin by remember { mutableStateOf("25000") }
    var salaryMax by remember { mutableStateOf("40000") }
    var currency by remember { mutableStateOf("BDT") }
    var period by remember { mutableStateOf(SalaryPeriod.MONTHLY.name) }
    var minExpMonths by remember { mutableStateOf("0") }
    var fresherFriendly by remember { mutableStateOf(true) }
    var vacancies by remember { mutableStateOf("2") }
    var deadlineDays by remember { mutableStateOf("30") }
    var descEn by remember { mutableStateOf("") }
    var descBn by remember { mutableStateOf("") }
    var skillsCsv by remember { mutableStateOf("") }
    var q1 by remember { mutableStateOf("") }
    var q2 by remember { mutableStateOf("") }
    var q3 by remember { mutableStateOf("") }
    var aiPromptNotes by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (companies.size > 1) {
            Text(
                text = language.t("Posting As Company", "কোন কোম্পানির অধীনে পোস্ট করবেন"),
                style = MaterialTheme.typography.labelLarge
            )
            HorizontalChipBar(
                items = companies.map { it.id to it.companyNameEn },
                selectedKey = selectedCompany.id,
                onSelected = { selectedCompanyId = it }
            )
        }

        // Active Company Banner
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shape = MaterialTheme.shapes.medium,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(selectedCompany.companyNameEn, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text(
                        text = "${selectedCompany.thanaArea}, ${selectedCompany.district}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                VerifiedEmployerShield(
                    verified = selectedCompany.verificationStatus == CompanyVerificationStatus.VERIFIED_BADGE.name,
                    language = language
                )
            }
        }

        // Intelligent Bilingual AI JD Drafting Assistant
        Surface(
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.42f),
            shape = MaterialTheme.shapes.large,
            border = BorderStroke(1.dp, BengalEmerald.copy(alpha = 0.35f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.AutoAwesome, null, tint = BengalEmerald)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = language.t(
                            "AI Bilingual JD Drafting Assistant (EN + বাংলা)",
                            "এআই দ্বিভাষিক চাকরির বিবরণ সহকারী (ইংরেজি + বাংলা)"
                        ),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
                OutlinedTextField(
                    value = aiPromptNotes,
                    onValueChange = { aiPromptNotes = it },
                    label = {
                        Text(
                            language.t(
                                "Enter brief role bullets (e.g., Retail Showroom Cashier, Uttara, POS + bKash, 22k-28k)",
                                "পদের সংক্ষিপ্ত তথ্য লিখুন (যেমন: শোরুম ক্যাশিয়ার, উত্তরা, পিওএস ও বিকাশ)"
                            )
                        )
                    },
                    minLines = 2,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("ai_jd_notes_input")
                )
                Button(
                    onClick = { viewModel.draftBilingualJdWithAi(aiPromptNotes, category) },
                    enabled = jdDraftState !is AiTaskState.Loading,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("ai_jd_generate_button")
                ) {
                    if (jdDraftState is AiTaskState.Loading) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = Color.White)
                        Spacer(Modifier.width(8.dp))
                    }
                    Text(language.t("Generate Clean EN + বাংলা Circular", "ইংরেজি ও বাংলা বিজ্ঞাপন তৈরি করুন"))
                }

                when (val s = jdDraftState) {
                    is AiTaskState.Error -> Text(s.message, color = ScamCrimson, style = MaterialTheme.typography.bodySmall)
                    is AiTaskState.Success -> {
                        val draft = s.data
                        OutlinedButton(
                            onClick = {
                                titleEn = draft.titleEn
                                titleBn = draft.titleBn
                                descEn = draft.descriptionEn
                                descBn = draft.descriptionBn
                                skillsCsv = draft.suggestedSkills.joinToString(", ")
                                viewModel.resetJdDraftState()
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                        ) {
                            Text(language.t("Apply AI Draft (${draft.titleEn} / ${draft.titleBn})", "এআই ড্রাফট প্রয়োগ করুন"))
                        }
                    }
                    else -> Unit
                }
            }
        }

        // Core Bilingual Job Fields
        OutlinedTextField(
            value = titleEn,
            onValueChange = { titleEn = it },
            label = { Text(language.t("Job Title (English)*", "পদের নাম (ইংরেজি)*")) },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("job_title_en_input")
        )
        OutlinedTextField(
            value = titleBn,
            onValueChange = { titleBn = it },
            label = { Text(language.t("Job Title (বাংলা)*", "পদের নাম (বাংলা)*")) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Text(language.t("Category", "ক্যাটাগরি"), style = MaterialTheme.typography.labelLarge)
        HorizontalChipBar(
            items = JobCategory.entries.filter { it != JobCategory.ALL && it != JobCategory.GOVT_BANK }.map {
                it.name to if (language == AppLanguage.BN) it.labelBn else it.labelEn
            },
            selectedKey = category,
            onSelected = { category = it }
        )

        Text(language.t("Workplace & Employment Type", "কর্মস্থল ও ধরন"), style = MaterialTheme.typography.labelLarge)
        HorizontalChipBar(
            items = WorkplaceType.entries.map { it.name to if (language == AppLanguage.BN) it.labelBn else it.labelEn },
            selectedKey = workplace,
            onSelected = { workplace = it }
        )
        HorizontalChipBar(
            items = EmploymentType.entries.map { it.name to if (language == AppLanguage.BN) it.labelBn else it.labelEn },
            selectedKey = employment,
            onSelected = { employment = it }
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

        // Law 1: Mandatory Numeric Salary Bounds
        Surface(
            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.35f),
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = language.t(
                        "Law 1: Mandatory Numeric Salary (No 'Negotiable')",
                        "নীতিমালা ১: নির্দিষ্ট বেতন বাধ্যতামূলক"
                    ),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = salaryMin,
                        onValueChange = { salaryMin = it.filter { c -> c.isDigit() } },
                        label = { Text(language.t("Min Salary*", "সর্বনিম্ন বেতন*")) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("job_salary_min_input")
                    )
                    OutlinedTextField(
                        value = salaryMax,
                        onValueChange = { salaryMax = it.filter { c -> c.isDigit() } },
                        label = { Text(language.t("Max Salary*", "সর্বোচ্চ বেতন*")) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("job_salary_max_input")
                    )
                }
                HorizontalChipBar(
                    items = listOf("BDT" to "BDT (৳)", "USD" to "USD ($) [Global Remote]"),
                    selectedKey = currency,
                    onSelected = { currency = it }
                )
                HorizontalChipBar(
                    items = SalaryPeriod.entries.map { it.name to it.name },
                    selectedKey = period,
                    onSelected = { period = it }
                )
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = vacancies,
                onValueChange = { vacancies = it.filter { c -> c.isDigit() } },
                label = { Text(language.t("Vacancies", "পদসংখ্যা")) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = minExpMonths,
                onValueChange = { minExpMonths = it.filter { c -> c.isDigit() } },
                label = { Text(language.t("Min Exp (Mo)", "অভিজ্ঞতা (মাস)")) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = deadlineDays,
                onValueChange = { deadlineDays = it.filter { c -> c.isDigit() } },
                label = { Text(language.t("Days (<=45)", "মেয়াদ (<=৪৫)")) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(language.t("Fresher Friendly", "ফ্রেশাররা আবেদন করতে পারবেন"))
            Switch(checked = fresherFriendly, onCheckedChange = { fresherFriendly = it })
        }

        OutlinedTextField(
            value = skillsCsv,
            onValueChange = { skillsCsv = it },
            label = { Text(language.t("Required Skills (comma-separated)", "প্রয়োজনীয় দক্ষতা (কমা দিয়ে)")) },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = descEn,
            onValueChange = { descEn = it },
            label = { Text(language.t("Job Description (English)*", "কাজের বিবরণ (ইংরেজি)*")) },
            minLines = 3,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("job_desc_en_input")
        )
        OutlinedTextField(
            value = descBn,
            onValueChange = { descBn = it },
            label = { Text(language.t("Job Description (বাংলা)", "কাজের বিবরণ (বাংলা)")) },
            minLines = 3,
            modifier = Modifier.fillMaxWidth()
        )

        Text(
            text = language.t("Optional Screening Questions (Max 3)", "ঐচ্ছিক স্ক্রিনিং প্রশ্ন (সর্বোচ্চ ৩টি)"),
            style = MaterialTheme.typography.labelLarge
        )
        OutlinedTextField(
            value = q1,
            onValueChange = { q1 = it },
            label = { Text(language.t("Question 1", "প্রশ্ন ১")) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = q2,
            onValueChange = { q2 = it },
            label = { Text(language.t("Question 2", "প্রশ্ন ২")) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = q3,
            onValueChange = { q3 = it },
            label = { Text(language.t("Question 3", "প্রশ্ন ৩")) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = {
                val cleanTitle = titleEn.trim()
                val cleanDesc = descEn.trim()
                val minVal = salaryMin.toIntOrNull() ?: 0
                val maxVal = salaryMax.toIntOrNull() ?: 0
                when {
                    cleanTitle.length < 3 -> {
                        viewModel.showToast(
                            language.t(
                                "Enter a job title (at least 3 characters).",
                                "কমপক্ষে ৩ অক্ষরের পদের নাম লিখুন।"
                            )
                        )
                        return@Button
                    }
                    cleanDesc.length < 10 -> {
                        viewModel.showToast(
                            language.t(
                                "Enter a job description (at least 10 characters).",
                                "কমপক্ষে ১০ অক্ষরের কাজের বিবরণ লিখুন।"
                            )
                        )
                        return@Button
                    }
                    minVal <= 0 || maxVal < minVal -> {
                        viewModel.showToast(
                            language.t(
                                "Law 1: Enter valid numeric min & max salary bounds.",
                                "নীতিমালা ১: সঠিক সর্বনিম্ন ও সর্বোচ্চ বেতন সংখ্যা লিখুন।"
                            )
                        )
                        return@Button
                    }
                }
                val skillsList = skillsCsv.split(",").map { it.trim() }.filter { it.isNotBlank() }
                val questions = listOf(q1, q2, q3).map { it.trim() }.filter { it.isNotBlank() }
                viewModel.createJob(
                    company = selectedCompany,
                    titleEn = cleanTitle,
                    titleBn = titleBn.trim().ifBlank { cleanTitle },
                    category = category,
                    workplaceType = workplace,
                    employmentType = employment,
                    division = division,
                    district = district,
                    thanaArea = thana,
                    salaryMinBdt = minVal,
                    salaryMaxBdt = maxVal,
                    currency = currency,
                    salaryPeriod = period,
                    minExperienceMonths = minExpMonths.toIntOrNull() ?: 0,
                    fresherFriendly = fresherFriendly,
                    vacancies = vacancies.toIntOrNull() ?: 1,
                    descriptionEn = cleanDesc,
                    descriptionBn = descBn.trim().ifBlank { cleanDesc },
                    requiredSkills = skillsList,
                    screeningQuestions = questions,
                    deadlineDays = (deadlineDays.toIntOrNull() ?: 30).coerceIn(1, 45),
                    onSuccess = {
                        titleEn = ""
                        titleBn = ""
                        descEn = ""
                        descBn = ""
                        skillsCsv = ""
                        q1 = ""; q2 = ""; q3 = ""
                    }
                )
            },
            colors = ButtonDefaults.buttonColors(containerColor = BengalEmerald),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .testTag("publish_job_button")
        ) {
            Icon(Icons.Filled.PostAdd, null)
            Spacer(Modifier.width(8.dp))
            Text(
                language.t("Submit Job Circular", "চাকরির বিজ্ঞাপন জমা দিন"),
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun CompanyVerificationAndBillingPanel(
    companies: List<CompanyDoc>,
    jobs: List<com.kajkhujibd.app.data.remote.JobDoc>,
    payments: List<com.kajkhujibd.app.data.remote.PaymentRecordDoc>,
    language: AppLanguage,
    viewModel: KajKhujiViewModel
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var nameEn by remember { mutableStateOf("") }
    var nameBn by remember { mutableStateOf("") }
    var industry by remember { mutableStateOf("Retail & Technology") }
    var size by remember { mutableStateOf("11-50 Employees") }
    var division by remember { mutableStateOf("Dhaka") }
    var district by remember { mutableStateOf("Dhaka") }
    var thana by remember { mutableStateOf("Banani") }
    var street by remember { mutableStateOf("") }
    var contactPerson by remember { mutableStateOf("") }
    var tradeLicense by remember { mutableStateOf("") }
    var etin by remember { mutableStateOf("") }
    var docName by remember { mutableStateOf("") }
    var selectedGateway by remember { mutableStateOf(PaymentGateway.BKASH_TOKENIZED) }

    val docPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            scope.launch {
                val res = withContext(Dispatchers.IO) {
                    PdfSanitizer.validateAndExtractPdf(context, uri, maxSizeBytes = 5L * 1024L * 1024L)
                }
                if (res.isValid) {
                    docName = "verified_license_${res.sizeBytes / 1024}kb.pdf"
                    viewModel.showToast("PDF verified via magic-byte header (${res.sizeBytes / 1024} KB).")
                } else {
                    viewModel.showToast(res.errorEn ?: "Invalid PDF document")
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Registered Companies
        if (companies.isNotEmpty()) {
            Text(
                text = language.t("My Registered Companies", "আমার নিবন্ধিত কোম্পানিসমূহ"),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            companies.forEach { company ->
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = MaterialTheme.shapes.large,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(company.companyNameEn, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            VerifiedEmployerShield(
                                verified = company.verificationStatus == CompanyVerificationStatus.VERIFIED_BADGE.name,
                                language = language
                            )
                        }
                        Text(
                            text = "${company.streetAddress}, ${company.thanaArea}, ${company.district}",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Text(
                            text = "Trade License: ${company.tradeLicenseNumber.ifBlank { "-" }} • e-TIN: ${company.etinNumber.ifBlank { "-" }} • HR Score: ${company.hrResponseRatePercent}%",
                            fontFamily = JetBrainsMonoFamily,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (company.rejectionReason.isNotBlank()) {
                            Text(
                                text = "Admin note: ${company.rejectionReason}",
                                color = ScamCrimson,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }

            // Self-Serve Urgent Boost & Employer Pro Billing (Zero Card/PIN Entry)
            var billingCompanyId by remember(companies) { mutableStateOf(companies.first().id) }
            val activeCompany = companies.firstOrNull { it.id == billingCompanyId } ?: companies.first()
            var boostJobId by remember(jobs) { mutableStateOf(jobs.firstOrNull()?.id.orEmpty()) }
            val selectedBoostJob = jobs.firstOrNull { it.id == boostJobId } ?: jobs.firstOrNull()

            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = MaterialTheme.shapes.large,
                border = BorderStroke(1.dp, TerracottaGold.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Payments, null, tint = TerracottaGold)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = language.t(
                                "Urgent Job Boosts & Pro Plans (Server-Catalog BDT)",
                                "আর্জেন্ট জব বুস্ট ও প্রো প্যাকেজ"
                            ),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = language.t(
                            "Zero card/PIN data stored in app. Orders generate verified server-catalog checkout tokens & itemized VAT receipts.",
                            "অ্যাপে কোনো কার্ড বা পিন সংরক্ষণ করা হয় না। প্রতিটি অর্ডারের সাথে ভ্যাট ইনভয়েস তৈরি হয়।"
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (companies.size > 1) {
                        Text(
                            text = language.t("Company for Billing", "বিলিং কোম্পানি"),
                            style = MaterialTheme.typography.labelMedium
                        )
                        HorizontalChipBar(
                            items = companies.map { it.id to it.companyNameEn },
                            selectedKey = activeCompany.id,
                            onSelected = { billingCompanyId = it }
                        )
                    }
                    if (jobs.isNotEmpty()) {
                        Text(
                            text = language.t("Select Job Circular to Boost", "বুস্ট করার জন্য চাকরি নির্বাচন করুন"),
                            style = MaterialTheme.typography.labelMedium
                        )
                        HorizontalChipBar(
                            items = jobs.map { it.id to it.titleEn.take(26) },
                            selectedKey = selectedBoostJob?.id.orEmpty(),
                            onSelected = { boostJobId = it }
                        )
                    }
                    HorizontalChipBar(
                        items = PaymentGateway.entries.map {
                            it.name to if (language == AppLanguage.BN) it.labelBn else it.labelEn
                        },
                        selectedKey = selectedGateway.name,
                        onSelected = { name -> selectedGateway = PaymentGateway.valueOf(name) }
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                if (selectedBoostJob == null) {
                                    viewModel.showToast(
                                        language.t(
                                            "Post a job circular first before boosting.",
                                            "বুস্ট করার আগে একটি চাকরির বিজ্ঞাপন পোস্ট করুন।"
                                        )
                                    )
                                } else {
                                    viewModel.initiatePayment(
                                        companyId = activeCompany.id,
                                        jobId = selectedBoostJob.id,
                                        productType = PaymentProductType.JOB_BOOST_7_DAYS,
                                        gateway = selectedGateway
                                    )
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = TerracottaGold),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("buy_boost_button")
                        ) {
                            Text(language.t("7-Day Boost ৳499", "৭-দিন বুস্ট ৳৪৯৯"), maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = {
                                viewModel.initiatePayment(
                                    companyId = activeCompany.id,
                                    jobId = null,
                                    productType = PaymentProductType.EMPLOYER_PRO_MONTHLY,
                                    gateway = selectedGateway
                                )
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("buy_pro_button")
                        ) {
                            Text(language.t("Pro ৳2,499/mo", "প্রো ৳২,৪৯৯/মাস"), maxLines = 1)
                        }
                    }

                    if (payments.isNotEmpty()) {
                        HorizontalDivider()
                        Text(
                            text = language.t("VAT Invoices & Payment Ledger", "ভ্যাট ইনভয়েস ও পেমেন্ট তালিকা"),
                            style = MaterialTheme.typography.labelLarge
                        )
                        payments.take(5).forEach { pay ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Filled.ReceiptLong, null, modifier = Modifier.size(15.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text(pay.invoiceNumber, fontFamily = JetBrainsMonoFamily, style = MaterialTheme.typography.labelMedium)
                                    }
                                    Text(
                                        text = "${pay.productType} • ${pay.gateway}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(formatBdtAmount(pay.amountBdt), fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.Bold)
                                    Text(
                                        text = pay.status,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (pay.status == "VALIDATED_SUCCESS") VerifiedGreen else TerracottaGold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Submit New Company Verification Form (Law 2)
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
                Text(
                    text = language.t("Law 2: Submit Verified Employer KYC", "নীতিমালা ২: কোম্পানি ভেরিফিকেশন ফর্ম"),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                OutlinedTextField(
                    value = nameEn,
                    onValueChange = { nameEn = it },
                    label = { Text(language.t("Registered Legal Business Name (EN)*", "নিবন্ধিত কোম্পানির নাম (ইংরেজি)*")) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("company_name_en_input")
                )
                OutlinedTextField(
                    value = nameBn,
                    onValueChange = { nameBn = it },
                    label = { Text(language.t("Business Name (বাংলা)", "কোম্পানির নাম (বাংলা)")) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = industry,
                        onValueChange = { industry = it },
                        label = { Text(language.t("Industry", "শিল্পখাত")) },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = size,
                        onValueChange = { size = it },
                        label = { Text(language.t("Team Size", "কর্মী সংখ্যা")) },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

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

                OutlinedTextField(
                    value = street,
                    onValueChange = { street = it },
                    label = { Text(language.t("Exact Physical Street Address*", "অফিসের পূর্ণ ঠিকানা*")) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("company_street_input")
                )
                OutlinedTextField(
                    value = contactPerson,
                    onValueChange = { contactPerson = it },
                    label = { Text(language.t("Official HR Contact Person*", "দায়িত্বপ্রাপ্ত এইচআর কর্মকর্তার নাম*")) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("company_contact_input")
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = tradeLicense,
                        onValueChange = { tradeLicense = it },
                        label = { Text(language.t("Trade License No.", "ট্রেড লাইসেন্স")) },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("company_trade_license_input")
                    )
                    OutlinedTextField(
                        value = etin,
                        onValueChange = { etin = it.filter { c -> c.isDigit() }.take(12) },
                        label = { Text(language.t("12-Digit NBR e-TIN", "১২-ডিজিট ই-টিন")) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedButton(
                    onClick = { docPicker.launch(arrayOf("application/pdf")) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Icon(Icons.Filled.UploadFile, null)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        if (docName.isBlank()) language.t("Upload Trade License / e-TIN PDF (<=5 MB)", "ট্রেড লাইসেন্স / ই-টিন পিডিএফ আপলোড")
                        else "Attached: $docName ✓"
                    )
                }
                Button(
                    onClick = {
                        when {
                            nameEn.trim().length < 2 -> {
                                viewModel.showToast(
                                    language.t(
                                        "Enter legal business name (at least 2 characters).",
                                        "কমপক্ষে ২ অক্ষরের কোম্পানির নাম লিখুন।"
                                    )
                                )
                                return@Button
                            }
                            street.trim().length < 5 -> {
                                viewModel.showToast(
                                    language.t(
                                        "Enter physical office street address (at least 5 characters).",
                                        "অফিসের পূর্ণ ঠিকানা (কমপক্ষে ৫ অক্ষর) লিখুন।"
                                    )
                                )
                                return@Button
                            }
                            contactPerson.trim().length < 2 -> {
                                viewModel.showToast(
                                    language.t(
                                        "Enter official HR contact person name.",
                                        "দায়িত্বপ্রাপ্ত এইচআর কর্মকর্তার নাম লিখুন।"
                                    )
                                )
                                return@Button
                            }
                            tradeLicense.trim().length < 5 && etin.trim().length != 12 -> {
                                viewModel.showToast(
                                    language.t(
                                        "Enter a valid Trade License number or 12-digit NBR e-TIN.",
                                        "সঠিক ট্রেড লাইসেন্স নম্বর অথবা ১২-ডিজিটের ই-টিন লিখুন।"
                                    )
                                )
                                return@Button
                            }
                        }
                        viewModel.registerCompany(
                            nameEn = nameEn.trim(),
                            nameBn = nameBn.trim().ifBlank { nameEn.trim() },
                            industry = industry.trim(),
                            size = size.trim(),
                            division = division,
                            district = district,
                            thanaArea = thana,
                            streetAddress = street.trim(),
                            contactPerson = contactPerson.trim(),
                            tradeLicense = tradeLicense.trim(),
                            etin = etin.trim(),
                            docName = docName,
                            onSuccess = {
                                nameEn = ""; nameBn = ""; street = ""; contactPerson = ""; tradeLicense = ""; etin = ""; docName = ""
                            }
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BengalEmerald),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("submit_company_kyc_button")
                ) {
                    Text(
                        language.t("Submit for Admin Verified Shield", "ভেরিফাইড শিল্ডের জন্য জমা দিন"),
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(Modifier.height(16.dp))
    }
}
