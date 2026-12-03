package com.kajkhujibd.app.ui.admin

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.GppBad
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kajkhujibd.app.ui.components.BangladeshLocationPicker
import com.kajkhujibd.app.ui.components.formatBdtAmount
import com.kajkhujibd.app.ui.theme.BengalEmerald
import com.kajkhujibd.app.ui.theme.JetBrainsMonoFamily
import com.kajkhujibd.app.ui.theme.ScamCrimson
import com.kajkhujibd.app.ui.theme.TerracottaGold
import com.kajkhujibd.app.ui.theme.VerifiedGreen
import com.kajkhujibd.app.ui.theme.t
import com.kajkhujibd.app.viewmodel.KajKhujiViewModel
import com.kajkhujibd.app.viewmodel.UiState
import com.kajkhujibd.shared.i18n.AppLanguage
import com.kajkhujibd.shared.model.CompanyVerificationStatus
import com.kajkhujibd.shared.model.JobStatus

@Composable
fun SuperAdminScreen(
    language: AppLanguage,
    viewModel: KajKhujiViewModel
) {
    if (!viewModel.isAdmin) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(Icons.Filled.AdminPanelSettings, null, tint = ScamCrimson)
            Spacer(Modifier.height(8.dp))
            Text(
                text = language.t(
                    "Restricted Super Admin Control Room",
                    "সংরক্ষিত সুপার অ্যাডমিন কন্ট্রোল রুম"
                ),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
        return
    }

    val companiesState by viewModel.adminCompanies.collectAsStateWithLifecycle()
    val jobsState by viewModel.adminJobs.collectAsStateWithLifecycle()
    val scamsState by viewModel.adminScamReports.collectAsStateWithLifecycle()
    val paymentsState by viewModel.adminPayments.collectAsStateWithLifecycle()
    val auditState by viewModel.adminAuditLogs.collectAsStateWithLifecycle()

    val companies = (companiesState as? UiState.Success)?.data ?: emptyList()
    val jobs = (jobsState as? UiState.Success)?.data ?: emptyList()
    val scams = (scamsState as? UiState.Success)?.data ?: emptyList()
    val payments = (paymentsState as? UiState.Success)?.data ?: emptyList()
    val auditLogs = (auditState as? UiState.Success)?.data ?: emptyList()

    var subTab by remember { mutableIntStateOf(0) } // 0=KYC & KPIs, 1=Govt CMS, 2=Scams & Billing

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
                modifier = Modifier.testTag("admin_tab_kyc")
            ) {
                Text(language.t("KPI & KYC", "কেওয়াইসি"), maxLines = 1)
            }
            SegmentedButton(
                selected = subTab == 1,
                onClick = { subTab = 1 },
                shape = SegmentedButtonDefaults.itemShape(1, 3),
                modifier = Modifier.testTag("admin_tab_govt")
            ) {
                Text(language.t("Govt CMS", "সরকারি"), maxLines = 1)
            }
            SegmentedButton(
                selected = subTab == 2,
                onClick = { subTab = 2 },
                shape = SegmentedButtonDefaults.itemShape(2, 3),
                modifier = Modifier.testTag("admin_tab_safety")
            ) {
                Text(language.t("Trust/Pay", "নিরাপত্তা"), maxLines = 1)
            }
        }

        when (subTab) {
            0 -> {
                val verifiedCount = companies.count { it.verificationStatus == CompanyVerificationStatus.VERIFIED_BADGE.name }
                val pendingCount = companies.count { it.verificationStatus == CompanyVerificationStatus.PENDING_REVIEW.name }
                val liveJobs = jobs.count { it.status == "PUBLISHED" }
                val openScams = scams.count { it.status == "OPEN" }
                val revenue = payments.filter { it.status == "VALIDATED_SUCCESS" }.sumOf { it.amountBdt }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // KPI Dashboard Row
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            AdminKpiCard(
                                label = language.t("Verified Cos", "ভেরিফাইড"),
                                value = verifiedCount.toString(),
                                accent = VerifiedGreen,
                                modifier = Modifier.weight(1f)
                            )
                            AdminKpiCard(
                                label = language.t("Pending KYC", "অপেক্ষমাণ"),
                                value = pendingCount.toString(),
                                accent = TerracottaGold,
                                modifier = Modifier.weight(1f)
                            )
                            AdminKpiCard(
                                label = language.t("Live Jobs", "সক্রিয় চাকরি"),
                                value = liveJobs.toString(),
                                accent = BengalEmerald,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            AdminKpiCard(
                                label = language.t("Open Scams", "রিপোর্ট"),
                                value = openScams.toString(),
                                accent = ScamCrimson,
                                modifier = Modifier.weight(1f)
                            )
                            AdminKpiCard(
                                label = language.t("Revenue", "আয় (টাকা)"),
                                value = formatBdtAmount(revenue),
                                accent = BengalEmerald,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    // 1-Tap Official Starter Catalog Utility
                    item {
                        Button(
                            onClick = { viewModel.adminSeedVerifiedCatalog() },
                            colors = ButtonDefaults.buttonColors(containerColor = BengalEmerald),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("admin_publish_starter_catalog")
                        ) {
                            Icon(Icons.Filled.AccountBalance, null)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                language.t(
                                    "Publish Official Bangladesh Starter Circulars",
                                    "বাংলাদেশের অফিশিয়াল স্টার্টার সার্কুলার প্রকাশ করুন"
                                )
                            )
                        }
                    }

                    item {
                        Text(
                            text = language.t("Employer Verification Queue (${companies.size})", "কোম্পানি ভেরিফিকেশন কিউ (${companies.size})"),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    items(companies, key = { it.id }) { company ->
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
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(company.companyNameEn, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text(
                                        text = company.verificationStatus,
                                        fontFamily = JetBrainsMonoFamily,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (company.verificationStatus == "VERIFIED_BADGE") VerifiedGreen else TerracottaGold
                                    )
                                }
                                Text(
                                    text = "${company.streetAddress}, ${company.thanaArea}, ${company.district}",
                                    style = MaterialTheme.typography.bodySmall
                                )
                                Text(
                                    text = "Contact: ${company.contactPersonName} • Trade: ${company.tradeLicenseNumber} • e-TIN: ${company.etinNumber}",
                                    fontFamily = JetBrainsMonoFamily,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = {
                                            viewModel.adminVerifyCompany(company.id, CompanyVerificationStatus.VERIFIED_BADGE)
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = VerifiedGreen),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("admin_approve_${company.id}")
                                    ) {
                                        Icon(Icons.Filled.VerifiedUser, null)
                                        Spacer(Modifier.width(4.dp))
                                        Text(language.t("Approve", "অনুমোদন"))
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            viewModel.adminVerifyCompany(
                                                company.id,
                                                CompanyVerificationStatus.REJECTED,
                                                "Incomplete Trade License / e-TIN proof"
                                            )
                                        },
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = ScamCrimson),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                    ) {
                                        Text(language.t("Reject", "বাতিল"))
                                    }
                                }
                            }
                        }
                    }

                    // Job Circular Moderation & 14-Day Ghost-Job Enforcement Queue
                    item {
                        HorizontalDivider()
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = language.t(
                                "Job Circular Moderation & Ghost Audit (${jobs.size})",
                                "চাকরির বিজ্ঞাপন মডারেশন ও অডিট (${jobs.size})"
                            ),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    items(jobs, key = { "admin_job_${it.id}" }) { job ->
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
                                    Text(
                                        text = language.t(job.titleEn, job.titleBn.ifBlank { job.titleEn }),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = job.status,
                                        fontFamily = JetBrainsMonoFamily,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = when (job.status) {
                                            JobStatus.PUBLISHED.name -> VerifiedGreen
                                            JobStatus.PENDING_APPROVAL.name -> TerracottaGold
                                            else -> ScamCrimson
                                        }
                                    )
                                }
                                Text(
                                    text = "${job.companyNameEn} • ${job.thanaArea}, ${job.district} • ${formatBdtAmount(job.salaryMinBdt)}–${formatBdtAmount(job.salaryMaxBdt)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    if (job.status != JobStatus.PUBLISHED.name) {
                                        Button(
                                            onClick = { viewModel.adminUpdateJobStatus(job.id, JobStatus.PUBLISHED) },
                                            colors = ButtonDefaults.buttonColors(containerColor = VerifiedGreen),
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(48.dp)
                                                .testTag("admin_publish_job_${job.id}")
                                        ) {
                                            Text(language.t("Publish", "প্রকাশ করুন"))
                                        }
                                    } else {
                                        OutlinedButton(
                                            onClick = { viewModel.triggerGhostJobAudit(job, 15) },
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(48.dp)
                                        ) {
                                            Text(language.t("14d Ghost Pause", "১৪-দিন পজ"))
                                        }
                                    }
                                    if (job.status != JobStatus.CLOSED.name) {
                                        OutlinedButton(
                                            onClick = { viewModel.adminUpdateJobStatus(job.id, JobStatus.CLOSED) },
                                            colors = ButtonDefaults.outlinedButtonColors(contentColor = ScamCrimson),
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(48.dp)
                                                .testTag("admin_close_job_${job.id}")
                                        ) {
                                            Text(language.t("Close Job", "বন্ধ করুন"))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            1 -> GovtCircularCmsForm(language = language, viewModel = viewModel)

            2 -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Text(
                            text = language.t("Scam & Abuse Moderation Queue (${scams.size})", "প্রতারণা রিপোর্ট মডারেশন (${scams.size})"),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    items(scams, key = { it.id }) { report ->
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            shape = MaterialTheme.shapes.medium,
                            border = BorderStroke(1.dp, ScamCrimson.copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("${report.jobTitleEn} (${report.companyNameEn})", fontWeight = FontWeight.Bold)
                                Text("Reason: ${report.reasonCode} • Status: ${report.status}", style = MaterialTheme.typography.labelSmall, color = ScamCrimson)
                                if (report.details.isNotBlank()) {
                                    Text(report.details, style = MaterialTheme.typography.bodySmall)
                                }
                                if (report.status == "OPEN") {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Button(
                                            onClick = { viewModel.adminResolveScam(report, freezeJob = true) },
                                            colors = ButtonDefaults.buttonColors(containerColor = ScamCrimson),
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(48.dp)
                                        ) {
                                            Icon(Icons.Filled.GppBad, null)
                                            Spacer(Modifier.width(4.dp))
                                            Text(language.t("Freeze Job", "বিজ্ঞাপন স্থগিত"))
                                        }
                                        OutlinedButton(
                                            onClick = { viewModel.adminResolveScam(report, freezeJob = false) },
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(48.dp)
                                        ) {
                                            Text(language.t("Dismiss", "খারিজ"))
                                        }
                                    }
                                }
                            }
                        }
                    }

                    item {
                        HorizontalDivider()
                        Text(
                            text = language.t("Financial & Risk Hold Console (${payments.size})", "আর্থিক ও রিস্ক-হোল্ড কনসোল (${payments.size})"),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    items(payments, key = { it.id }) { pay ->
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            shape = MaterialTheme.shapes.medium,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(pay.tranId, fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.Bold)
                                    Text("${formatBdtAmount(pay.amountBdt)} • ${pay.status}", fontFamily = JetBrainsMonoFamily, style = MaterialTheme.typography.labelSmall)
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = { viewModel.adminSettlePayment(pay, "VALIDATED_SUCCESS") },
                                        colors = ButtonDefaults.buttonColors(containerColor = VerifiedGreen),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                    ) {
                                        Icon(Icons.Filled.CheckCircle, null)
                                        Spacer(Modifier.width(4.dp))
                                        Text(language.t("Validate", "নিশ্চিত"))
                                    }
                                    OutlinedButton(
                                        onClick = { viewModel.adminSettlePayment(pay, "RISK_HOLD") },
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                    ) {
                                        Text(language.t("Risk Hold", "হোল্ড"))
                                    }
                                }
                            }
                        }
                    }

                    item {
                        HorizontalDivider()
                        Text(
                            text = language.t("Immutable Security Audit Log (${auditLogs.size})", "নিরাপত্তা অডিট লগ (${auditLogs.size})"),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    items(auditLogs.take(25), key = { it.id }) { log ->
                        Text(
                            text = "[${log.actorRole}] ${log.action}: ${log.summary}",
                            fontFamily = JetBrainsMonoFamily,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminKpiCard(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(4.dp))
            Text(
                text = value,
                fontFamily = JetBrainsMonoFamily,
                style = MaterialTheme.typography.titleLarge,
                color = accent,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun GovtCircularCmsForm(
    language: AppLanguage,
    viewModel: KajKhujiViewModel
) {
    var titleEn by remember { mutableStateOf("") }
    var titleBn by remember { mutableStateOf("") }
    var orgEn by remember { mutableStateOf("") }
    var orgBn by remember { mutableStateOf("") }
    var division by remember { mutableStateOf("Dhaka") }
    var district by remember { mutableStateOf("Dhaka") }
    var thana by remember { mutableStateOf("Motijheel") }
    var salaryMin by remember { mutableStateOf("22000") }
    var salaryMax by remember { mutableStateOf("53060") }
    var vacancies by remember { mutableStateOf("50") }
    var refNo by remember { mutableStateOf("") }
    var portalUrl by remember { mutableStateOf("https://erecruitment.bb.org.bd") }
    var ageLimit by remember { mutableStateOf("18-32 years") }
    var feeBdt by remember { mutableStateOf("200") }
    var descEn by remember { mutableStateOf("") }
    var descBn by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = language.t(
                "Official Govt, Bank & NGO Circular Publisher",
                "সরকারি, ব্যাংক ও এনজিও সার্কুলার প্রকাশনা"
            ),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        OutlinedTextField(value = titleEn, onValueChange = { titleEn = it }, label = { Text("Circular Title (EN)*") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = titleBn, onValueChange = { titleBn = it }, label = { Text("Circular Title (বাংলা)*") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = orgEn, onValueChange = { orgEn = it }, label = { Text("Ministry / Bank Name (EN)*") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = orgBn, onValueChange = { orgBn = it }, label = { Text("Ministry / Bank Name (বাংলা)") }, modifier = Modifier.fillMaxWidth())

        BangladeshLocationPicker(
            selectedDivision = division,
            selectedDistrict = district,
            selectedThana = thana,
            language = language,
            onLocationChanged = { d, dist, t ->
                division = d; district = dist; thana = t
            }
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = salaryMin,
                onValueChange = { salaryMin = it.filter { c -> c.isDigit() } },
                label = { Text("Pay Scale Min ৳") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = salaryMax,
                onValueChange = { salaryMax = it.filter { c -> c.isDigit() } },
                label = { Text("Pay Scale Max ৳") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f)
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = vacancies,
                onValueChange = { vacancies = it.filter { c -> c.isDigit() } },
                label = { Text("Vacancies") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = feeBdt,
                onValueChange = { feeBdt = it.filter { c -> c.isDigit() } },
                label = { Text("Govt Fee ৳") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f)
            )
        }
        OutlinedTextField(value = refNo, onValueChange = { refNo = it }, label = { Text("Official Memo / Reference No.") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = portalUrl, onValueChange = { portalUrl = it }, label = { Text("Official Portal URL (Teletalk / BB)") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = ageLimit, onValueChange = { ageLimit = it }, label = { Text("Age Limit") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = descEn, onValueChange = { descEn = it }, label = { Text("Details (EN)") }, minLines = 3, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = descBn, onValueChange = { descBn = it }, label = { Text("Details (বাংলা)") }, minLines = 3, modifier = Modifier.fillMaxWidth())

        Button(
            onClick = {
                when {
                    titleEn.trim().length < 3 -> {
                        viewModel.showToast(
                            language.t(
                                "Enter a circular title (min 3 characters).",
                                "কমপক্ষে ৩ অক্ষরের সার্কুলার শিরোনাম লিখুন।"
                            )
                        )
                        return@Button
                    }
                    orgEn.trim().length < 2 -> {
                        viewModel.showToast(
                            language.t(
                                "Enter Ministry / Bank / Organization name.",
                                "মন্ত্রণালয় বা ব্যাংকের নাম লিখুন।"
                            )
                        )
                        return@Button
                    }
                    descEn.trim().length < 10 -> {
                        viewModel.showToast(
                            language.t(
                                "Enter circular details (min 10 characters).",
                                "কমপক্ষে ১০ অক্ষরের সার্কুলারের বিবরণ লিখুন।"
                            )
                        )
                        return@Button
                    }
                }
                viewModel.adminPublishGovtCircular(
                    titleEn = titleEn.trim(),
                    titleBn = titleBn.trim().ifBlank { titleEn.trim() },
                    orgEn = orgEn.trim(),
                    orgBn = orgBn.trim().ifBlank { orgEn.trim() },
                    division = division,
                    district = district,
                    thanaArea = thana,
                    salaryMin = salaryMin.toIntOrNull() ?: 16000,
                    salaryMax = salaryMax.toIntOrNull() ?: 38640,
                    vacancies = vacancies.toIntOrNull() ?: 10,
                    refNo = refNo.trim(),
                    portalUrl = portalUrl.trim(),
                    ageLimit = ageLimit.trim(),
                    feeBdt = feeBdt.toIntOrNull() ?: 200,
                    descEn = descEn.trim(),
                    descBn = descBn.trim().ifBlank { descEn.trim() },
                    deadlineDays = 30,
                    onSuccess = {
                        titleEn = ""; titleBn = ""; orgEn = ""; orgBn = ""; refNo = ""; descEn = ""; descBn = ""
                    }
                )
            },
            colors = ButtonDefaults.buttonColors(containerColor = BengalEmerald),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("publish_govt_circular_button")
        ) {
            Text(language.t("Publish Official Circular Live", "অফিশিয়াল সার্কুলার প্রকাশ করুন"), fontWeight = FontWeight.Bold)
        }
    }
}
