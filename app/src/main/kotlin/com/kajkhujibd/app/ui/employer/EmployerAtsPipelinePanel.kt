package com.kajkhujibd.app.ui.employer

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.GppBad
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.unit.dp
import com.kajkhujibd.app.data.remote.ApplicationDoc
import com.kajkhujibd.app.data.remote.JobDoc
import com.kajkhujibd.app.ui.components.ApplicationStageProgressTracker
import com.kajkhujibd.app.ui.components.HorizontalChipBar
import com.kajkhujibd.app.ui.components.KajKhujiEmptyState
import com.kajkhujibd.app.ui.components.PrivacyShieldBanner
import com.kajkhujibd.app.ui.theme.BengalEmerald
import com.kajkhujibd.app.ui.theme.JetBrainsMonoFamily
import com.kajkhujibd.app.ui.theme.ScamCrimson
import com.kajkhujibd.app.ui.theme.TerracottaGold
import com.kajkhujibd.app.ui.theme.VerifiedGreen
import com.kajkhujibd.app.ui.theme.t
import com.kajkhujibd.app.viewmodel.KajKhujiViewModel
import com.kajkhujibd.shared.i18n.AppLanguage
import com.kajkhujibd.shared.model.ApplicationStage
import com.kajkhujibd.shared.model.InterviewType

@Composable
fun EmployerAtsPipelinePanel(
    jobs: List<JobDoc>,
    applications: List<ApplicationDoc>,
    language: AppLanguage,
    viewModel: KajKhujiViewModel,
    onOpenE2eeChat: (ApplicationDoc) -> Unit
) {
    var stageFilter by remember { mutableStateOf("ALL") }
    var selectedAppId by remember { mutableStateOf<String?>(null) }

    val filteredApps = remember(applications, stageFilter) {
        applications.filter { app ->
            when (stageFilter) {
                "TOP_MATCH" -> app.matchScore >= 80
                "BADGES" -> app.candidateBadgeTitles.isNotEmpty()
                "UNVIEWED" -> app.currentStage == ApplicationStage.APPLIED.name
                "SHORTLISTED" -> app.currentStage == ApplicationStage.SHORTLISTED.name
                "INTERVIEW" -> app.currentStage == ApplicationStage.INTERVIEW_SCHEDULED.name
                "REJECTED" -> app.currentStage == ApplicationStage.REJECTED.name
                else -> true
            }
        }
    }

    val selectedApp = applications.firstOrNull { it.id == selectedAppId }

    fun selectCandidate(app: ApplicationDoc) {
        selectedAppId = app.id
        // Law 3: Atomic APPLIED -> CV_VIEWED the exact second HR opens candidate CV!
        viewModel.onEmployerPreviewCandidateCv(app)
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isSplitPane = maxWidth >= 700.dp

        if (!isSplitPane && selectedApp != null) {
            BackHandler { selectedAppId = null }
            CandidateAtsDetailPane(
                application = selectedApp,
                language = language,
                viewModel = viewModel,
                showBackButton = true,
                onBack = { selectedAppId = null },
                onOpenE2eeChat = { onOpenE2eeChat(selectedApp) }
            )
            return@BoxWithConstraints
        }

        Row(modifier = Modifier.fillMaxSize()) {
            // Left / Primary List Pane
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Employer's Jobs & 14-Day Ghost-Job Compliance Section
                if (jobs.isNotEmpty()) {
                    item {
                        Text(
                            text = language.t("My Job Circulars (${jobs.size})", "আমার চাকরির বিজ্ঞাপন (${jobs.size})"),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    items(jobs, key = { "job_${it.id}" }) { job ->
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
                                    Text(
                                        text = language.t(job.titleEn, job.titleBn.ifBlank { job.titleEn }),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "${job.status} • ${job.thanaArea} • HR ${job.hrResponseRatePercent}%",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (job.status == "PAUSED_GHOST_RULE") ScamCrimson else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                if (job.status == "PUBLISHED") {
                                    OutlinedButton(
                                        onClick = { viewModel.triggerGhostJobAudit(job, 15) },
                                        modifier = Modifier.height(48.dp)
                                    ) {
                                        Icon(Icons.Filled.GppBad, null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text(language.t("14d Audit", "১৪-দিন অডিট"), style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                        }
                    }
                }

                // ATS Applicant Filters
                item {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = language.t("Applicant Pipeline (${filteredApps.size})", "আবেদনকারী তালিকা (${filteredApps.size})"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(8.dp))
                    HorizontalChipBar(
                        items = listOf(
                            "ALL" to language.t("All", "সব"),
                            "TOP_MATCH" to language.t("Top (>80%)", "সেরা (>৮০%)"),
                            "BADGES" to language.t("Badges", "ব্যাজধারী"),
                            "UNVIEWED" to language.t("Unviewed", "অদেখা"),
                            "SHORTLISTED" to language.t("Shortlisted", "শর্টলিস্ট"),
                            "INTERVIEW" to language.t("Interview", "ইন্টারভিউ"),
                            "REJECTED" to language.t("Rejected", "প্রত্যাখ্যাত")
                        ),
                        selectedKey = stageFilter,
                        onSelected = { stageFilter = it }
                    )
                }

                if (filteredApps.isEmpty()) {
                    item {
                        KajKhujiEmptyState(
                            title = language.t("No applicants in this filter", "এই ফিল্টারে কোনো প্রার্থী নেই"),
                            subtitle = language.t(
                                "When job seekers apply to your verified jobs, they appear here ranked by 100-point match score.",
                                "চাকরিপ্রার্থীরা আবেদন করলে ম্যাচ স্কোর অনুযায়ী এখানে দেখা যাবে।"
                            )
                        )
                    }
                } else {
                    items(filteredApps, key = { it.id }) { app ->
                        val isSelected = selectedAppId == app.id
                        Surface(
                            color = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f) else MaterialTheme.colorScheme.surface,
                            shape = MaterialTheme.shapes.large,
                            border = BorderStroke(
                                if (isSelected) 1.5.dp else 1.dp,
                                if (isSelected) BengalEmerald else MaterialTheme.colorScheme.outlineVariant
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectCandidate(app) }
                                .testTag("ats_applicant_card_${app.id}")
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
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = language.t(app.candidateNameEn, app.candidateNameBn.ifBlank { app.candidateNameEn }),
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "${app.jobTitleEn} • ${app.candidateThana}, ${app.candidateDistrict}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Surface(
                                        color = if (app.matchScore >= 80) VerifiedGreen else TerracottaGold,
                                        shape = RoundedCornerShape(999.dp)
                                    ) {
                                        Text(
                                            text = "${app.matchScore}%",
                                            fontFamily = JetBrainsMonoFamily,
                                            color = Color.White,
                                            style = MaterialTheme.typography.labelSmall,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = app.currentStage.replace("_", " "),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = BengalEmerald,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = when {
                                            app.contactUnlocked && app.candidatePhoneUnlocked.isNotBlank() -> app.candidatePhoneUnlocked
                                            app.contactUnlocked -> language.t("E2EE Unlocked • Pending Release", "চ্যাট চালু • নম্বর অপেক্ষমাণ")
                                            else -> app.candidatePhoneMasked
                                        },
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

            // Right Detail Pane on Medium/Expanded Tablets & Foldables
            if (isSplitPane) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f),
                    modifier = Modifier
                        .weight(1.1f)
                        .fillMaxHeight()
                ) {
                    if (selectedApp != null) {
                        CandidateAtsDetailPane(
                            application = selectedApp,
                            language = language,
                            viewModel = viewModel,
                            showBackButton = false,
                            onBack = { selectedAppId = null },
                            onOpenE2eeChat = { onOpenE2eeChat(selectedApp) }
                        )
                    } else {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(24.dp),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = language.t(
                                    "Select a candidate to preview CV (auto-triggers CV_VIEWED)",
                                    "সিভি দেখতে একজন প্রার্থী নির্বাচন করুন (স্বয়ংক্রিয় CV_VIEWED আপডেট)"
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CandidateAtsDetailPane(
    application: ApplicationDoc,
    language: AppLanguage,
    viewModel: KajKhujiViewModel,
    showBackButton: Boolean,
    onBack: () -> Unit,
    onOpenE2eeChat: () -> Unit
) {
    var hrNote by remember(application.id) { mutableStateOf(application.hrInternalNote) }
    var hrStars by remember(application.id) { mutableIntStateOf(application.hrStarRating) }
    var showInterviewDialog by remember { mutableStateOf(false) }
    var showRejectDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (showBackButton) {
            OutlinedButton(
                onClick = onBack,
                modifier = Modifier.height(48.dp)
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, null)
                Spacer(Modifier.width(6.dp))
                Text(language.t("Back to Pipeline", "তালিকায় ফিরে যান"))
            }
        }

        // Candidate Summary Card
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shape = MaterialTheme.shapes.large,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = language.t(application.candidateNameEn, application.candidateNameBn.ifBlank { application.candidateNameEn }),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${application.candidateEducation} • ${application.candidateExperienceMonths} mo • ${application.candidateThana}, ${application.candidateDistrict}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                ApplicationStageProgressTracker(
                    currentStage = application.currentStage,
                    language = language
                )

                PrivacyShieldBanner(contactUnlocked = application.contactUnlocked, language = language)

                // Contact Information (Masked vs Unlocked vs Pending Candidate Release)
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = when {
                                application.contactUnlocked &&
                                    (application.candidatePhoneUnlocked.isNotBlank() || application.candidateEmailUnlocked.isNotBlank()) -> {
                                    "Phone: ${application.candidatePhoneUnlocked.ifBlank { application.candidatePhoneMasked }}\nEmail: ${application.candidateEmailUnlocked.ifBlank { application.candidateEmailMasked }}"
                                }
                                application.contactUnlocked -> {
                                    language.t(
                                        "Shortlisted ✓ — E2EE Chat is live now.\nDirect Phone/Email will appear once candidate taps Confirm/Release.",
                                        "শর্টলিস্টেড ✓ — এনক্রিপ্টেড চ্যাট চালু হয়েছে।\nপ্রার্থী কনফার্ম করলেই সরাসরি ফোন ও ইমেইল দেখা যাবে।"
                                    )
                                }
                                else -> {
                                    "Phone: ${application.candidatePhoneMasked} (Masked)\nEmail: ${application.candidateEmailMasked} (Masked)"
                                }
                            },
                            fontFamily = JetBrainsMonoFamily,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }

                if (application.candidateSkills.isNotEmpty()) {
                    Text(
                        text = language.t("Skills: ", "দক্ষতা: ") + application.candidateSkills.joinToString(", "),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                if (application.candidateBadgeTitles.isNotEmpty()) {
                    Text(
                        text = language.t("Verified Badges: ", "ভেরিফাইড ব্যাজ: ") + application.candidateBadgeTitles.joinToString(", "),
                        style = MaterialTheme.typography.labelLarge,
                        color = VerifiedGreen
                    )
                }
                if (application.candidateCvSummary.isNotBlank()) {
                    HorizontalDivider()
                    Text(application.candidateCvSummary, style = MaterialTheme.typography.bodyMedium)
                }
                if (application.screeningAnswers.isNotEmpty()) {
                    HorizontalDivider()
                    Text(language.t("Screening Answers:", "স্ক্রিনিং উত্তর:"), style = MaterialTheme.typography.labelLarge)
                    application.screeningAnswers.forEachIndexed { idx, ans ->
                        Text("${idx + 1}. $ans", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }

        // 1-Click ATS Stage Actions (Respects immutable terminal stages OFFERED / REJECTED)
        val isTerminalStage = application.currentStage == ApplicationStage.OFFERED.name ||
            application.currentStage == ApplicationStage.REJECTED.name

        if (isTerminalStage) {
            Surface(
                color = if (application.currentStage == ApplicationStage.OFFERED.name) {
                    VerifiedGreen.copy(alpha = 0.14f)
                } else {
                    ScamCrimson.copy(alpha = 0.12f)
                },
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = if (application.currentStage == ApplicationStage.OFFERED.name) {
                        language.t(
                            "Offer Extended — Final stage locked for audit integrity.",
                            "অফার প্রদান সম্পন্ন — অডিট সুরক্ষার জন্য ধাপটি চূড়ান্ত হয়েছে।"
                        )
                    } else {
                        language.t(
                            "Application Closed (${application.politeRejectionReason.ifBlank { "Declined" }}) — Final stage locked.",
                            "আবেদন সমাপ্ত (${application.politeRejectionReason.ifBlank { "প্রত্যাখ্যাত" }}) — ধাপটি চূড়ান্ত।"
                        )
                    },
                    style = MaterialTheme.typography.labelLarge,
                    color = if (application.currentStage == ApplicationStage.OFFERED.name) VerifiedGreen else ScamCrimson,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(12.dp)
                )
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { viewModel.updateApplicantStage(application, ApplicationStage.SHORTLISTED) },
                    enabled = application.currentStage != ApplicationStage.SHORTLISTED.name,
                    colors = ButtonDefaults.buttonColors(containerColor = BengalEmerald),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("ats_shortlist_button")
                ) {
                    Icon(Icons.Filled.CheckCircle, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(language.t("Shortlist", "শর্টলিস্ট"))
                }
                OutlinedButton(
                    onClick = { showInterviewDialog = true },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("ats_interview_button")
                ) {
                    Icon(Icons.Filled.CalendarMonth, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(language.t("Interview", "ইন্টারভিউ"))
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { viewModel.updateApplicantStage(application, ApplicationStage.OFFERED) },
                    colors = ButtonDefaults.buttonColors(containerColor = VerifiedGreen),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Text(language.t("Extend Offer", "অফার পাঠান"))
                }
                OutlinedButton(
                    onClick = { showRejectDialog = true },
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = ScamCrimson),
                    border = BorderStroke(1.dp, ScamCrimson.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("ats_reject_button")
                ) {
                    Icon(Icons.Filled.Close, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(language.t("Polite Decline", "বিনীত প্রত্যাখ্যান"))
                }
            }
        }

        if (application.contactUnlocked) {
            Button(
                onClick = onOpenE2eeChat,
                colors = ButtonDefaults.buttonColors(containerColor = BengalEmerald),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("ats_open_e2ee_chat")
            ) {
                Icon(Icons.AutoMirrored.Filled.Chat, null)
                Spacer(Modifier.width(8.dp))
                Text(language.t("Open E2EE Encrypted Chat with Candidate", "প্রার্থীর সাথে এনক্রিপ্টেড চ্যাট খুলুন"))
            }
        }

        // Private HR Notes & 1-5 Star Rating
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shape = MaterialTheme.shapes.medium,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = language.t("Internal HR Rating & Private Notes", "অভ্যন্তরীণ এইচআর নোট ও রেটিং"),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    (1..5).forEach { star ->
                        IconButton(onClick = { hrStars = star }) {
                            Icon(
                                imageVector = if (star <= hrStars) Icons.Filled.Star else Icons.Filled.StarBorder,
                                contentDescription = "$star stars",
                                tint = TerracottaGold
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = hrNote,
                    onValueChange = { hrNote = it },
                    label = { Text(language.t("Private interview notes (never shown to candidate)", "গোপন নোট")) },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedButton(
                    onClick = { viewModel.saveHrNotes(application.id, hrNote.trim(), hrStars) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text(language.t("Save HR Evaluation", "মূল্যায়ন সংরক্ষণ করুন"))
                }
            }
        }
    }

    // Schedule Interview Dialog
    if (showInterviewDialog) {
        var interviewType by remember { mutableStateOf(InterviewType.IN_PERSON.name) }
        var dateTime by remember { mutableStateOf("2026-12-10 11:00 AM") }
        var venue by remember { mutableStateOf("Banani HQ / Google Meet Link") }
        AlertDialog(
            onDismissRequest = { showInterviewDialog = false },
            title = { Text(language.t("Schedule Interview", "ইন্টারভিউ নির্ধারণ করুন")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    HorizontalChipBar(
                        items = InterviewType.entries.map { it.name to if (language == AppLanguage.BN) it.labelBn else it.labelEn },
                        selectedKey = interviewType,
                        onSelected = { interviewType = it }
                    )
                    OutlinedTextField(
                        value = dateTime,
                        onValueChange = { dateTime = it },
                        label = { Text(language.t("Date & Time", "তারিখ ও সময়")) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = venue,
                        onValueChange = { venue = it },
                        label = { Text(language.t("Office Address / Video Link", "অফিস ঠিকানা বা ভিডিও লিংক")) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    showInterviewDialog = false
                    viewModel.updateApplicantStage(
                        application = application,
                        stage = ApplicationStage.INTERVIEW_SCHEDULED,
                        interviewType = interviewType,
                        interviewDateIso = dateTime.trim(),
                        interviewLocation = venue.trim()
                    )
                }) {
                    Text(language.t("Send Invite", "আমন্ত্রণ পাঠান"))
                }
            },
            dismissButton = {
                TextButton(onClick = { showInterviewDialog = false }) {
                    Text(language.t("Cancel", "বাতিল"))
                }
            }
        )
    }

    // Polite Standardized Rejection Dialog (Law 3)
    if (showRejectDialog) {
        val presets = listOf(
            "Role Filled",
            "Experience Mismatch",
            "Commute Distance",
            "Skill Requirements Not Matched"
        )
        var selectedReason by remember { mutableStateOf(presets.first()) }
        AlertDialog(
            onDismissRequest = { showRejectDialog = false },
            title = { Text(language.t("Select Polite Closure Reason", "বিনীত প্রত্যাখ্যানের কারণ নির্বাচন করুন")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    presets.forEach { reason ->
                        FilterChip(
                            selected = selectedReason == reason,
                            onClick = { selectedReason = reason },
                            label = { Text(reason) }
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showRejectDialog = false
                        viewModel.updateApplicantStage(
                            application = application,
                            stage = ApplicationStage.REJECTED,
                            rejectionReason = selectedReason
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ScamCrimson)
                ) {
                    Text(language.t("Send Polite Closure", "নিশ্চিত করুন"))
                }
            },
            dismissButton = {
                TextButton(onClick = { showRejectDialog = false }) {
                    Text(language.t("Cancel", "বাতিল"))
                }
            }
        )
    }
}
