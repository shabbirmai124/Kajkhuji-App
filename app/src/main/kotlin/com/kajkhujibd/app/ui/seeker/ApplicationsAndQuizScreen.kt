package com.kajkhujibd.app.ui.seeker

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.OfflinePin
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kajkhujibd.app.data.quiz.SkillQuizBank
import com.kajkhujibd.app.data.remote.ApplicationDoc
import com.kajkhujibd.app.data.remote.SavedAlertDoc
import com.kajkhujibd.app.data.remote.SkillBadgeDoc
import com.kajkhujibd.app.ui.components.ApplicationStageProgressTracker
import com.kajkhujibd.app.ui.components.KajKhujiEmptyState
import com.kajkhujibd.app.ui.components.PrivacyShieldBanner
import com.kajkhujibd.app.ui.components.SalaryPill
import com.kajkhujibd.app.ui.theme.BengalEmerald
import com.kajkhujibd.app.ui.theme.JetBrainsMonoFamily
import com.kajkhujibd.app.ui.theme.ScamCrimson
import com.kajkhujibd.app.ui.theme.TerracottaGold
import com.kajkhujibd.app.ui.theme.VerifiedGreen
import com.kajkhujibd.app.ui.theme.t
import com.kajkhujibd.app.viewmodel.KajKhujiViewModel
import com.kajkhujibd.app.viewmodel.UiState
import com.kajkhujibd.shared.i18n.AppLanguage
import com.kajkhujibd.shared.model.ApplicationStage
import com.kajkhujibd.shared.model.SkillQuizDto
import kotlinx.coroutines.delay

@Composable
fun ApplicationsAndQuizScreen(
    language: AppLanguage,
    dataSaver: Boolean,
    viewModel: KajKhujiViewModel,
    onOpenE2eeChat: (ApplicationDoc) -> Unit,
    onApplyAlert: (SavedAlertDoc) -> Unit = {}
) {
    val appsState by viewModel.seekerApplications.collectAsStateWithLifecycle()
    val badgesState by viewModel.skillBadges.collectAsStateWithLifecycle()
    val alertsState by viewModel.savedAlerts.collectAsStateWithLifecycle()
    val offlineCirculars by viewModel.offlineCirculars.collectAsStateWithLifecycle()

    val apps = (appsState as? UiState.Success)?.data ?: emptyList()
    val badges = (badgesState as? UiState.Success)?.data ?: emptyList()
    val alerts = (alertsState as? UiState.Success)?.data ?: emptyList()

    var subTab by remember { mutableIntStateOf(0) } // 0 = Applications, 1 = Skill Quizzes, 2 = Offline & Alerts
    var activeQuiz by remember { mutableStateOf<SkillQuizDto?>(null) }

    if (activeQuiz != null) {
        TimedSkillQuizRunner(
            quiz = activeQuiz!!,
            language = language,
            onComplete = { scorePercent, passed ->
                val q = activeQuiz!!
                viewModel.submitQuizResult(q.slug, q.titleEn, q.titleBn, scorePercent, passed)
                activeQuiz = null
            },
            onCancel = { activeQuiz = null }
        )
        return
    }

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
                modifier = Modifier.testTag("subtab_applications")
            ) {
                Text(language.t("Tracker (${apps.size})", "আবেদন (${apps.size})"), maxLines = 1)
            }
            SegmentedButton(
                selected = subTab == 1,
                onClick = { subTab = 1 },
                shape = SegmentedButtonDefaults.itemShape(1, 3),
                modifier = Modifier.testTag("subtab_quizzes")
            ) {
                Text(language.t("Skill Badges", "স্কিল ব্যাজ"), maxLines = 1)
            }
            SegmentedButton(
                selected = subTab == 2,
                onClick = { subTab = 2 },
                shape = SegmentedButtonDefaults.itemShape(2, 3),
                modifier = Modifier.testTag("subtab_offline_alerts")
            ) {
                Text(language.t("Offline", "অফলাইন"), maxLines = 1)
            }
        }

        when (subTab) {
            0 -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (apps.isEmpty()) {
                        item {
                            KajKhujiEmptyState(
                                title = language.t("No applications submitted yet", "এখনো কোনো আবেদন করা হয়নি"),
                                subtitle = language.t(
                                    "Apply to any verified job to unlock KajKhuji's real-time 6-stage tracker — zero black-hole silence.",
                                    "যেকোনো ভেরিফাইড চাকরিতে আবেদন করলেই ৬-ধাপের লাইভ ট্র্যাকার চালু হবে।"
                                ),
                                dataSaver = dataSaver
                            )
                        }
                    } else {
                        items(apps, key = { it.id }) { app ->
                            SeekerApplicationTrackerCard(
                                application = app,
                                language = language,
                                viewModel = viewModel,
                                onConfirmInterview = { viewModel.confirmInterview(app) },
                                onOpenChat = { onOpenE2eeChat(app) }
                            )
                        }
                    }
                }
            }
            1 -> {
                SkillBadgesSection(
                    earnedBadges = badges,
                    language = language,
                    onStartQuiz = { activeQuiz = it }
                )
            }
            2 -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.OfflinePin, null, tint = BengalEmerald)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = language.t(
                                    "Encrypted Offline Commute Circulars (${offlineCirculars.size})",
                                    "অফলাইন সংরক্ষিত সার্কুলার (${offlineCirculars.size})"
                                ),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    if (offlineCirculars.isEmpty()) {
                        item {
                            Text(
                                text = language.t(
                                    "Tap the bookmark icon on any job card to read it offline during commutes.",
                                    "যেকোনো চাকরিতে বুকমার্ক আইকনে ট্যাপ করে ইন্টারনেট ছাড়াই পড়ুন।"
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else {
                        items(offlineCirculars, key = { it.jobId }) { circ ->
                            var expanded by remember(circ.jobId) { mutableStateOf(false) }
                            Surface(
                                onClick = { expanded = !expanded },
                                color = MaterialTheme.colorScheme.surface,
                                shape = MaterialTheme.shapes.medium,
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
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = language.t(circ.titleEn, circ.titleBn.ifBlank { circ.titleEn }),
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = "${language.t(circ.companyNameEn, circ.companyNameBn)} • ${circ.thanaArea}, ${circ.district}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        IconButton(
                                            onClick = { viewModel.removeOfflineCircular(circ.jobId) },
                                            modifier = Modifier.testTag("remove_offline_${circ.jobId}")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Delete,
                                                contentDescription = language.t("Remove offline circular", "অফলাইন সার্কুলার মুছুন"),
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    SalaryPill(
                                        minAmount = circ.salaryMinBdt,
                                        maxAmount = circ.salaryMaxBdt,
                                        currency = circ.currency,
                                        period = circ.salaryPeriod,
                                        language = language
                                    )
                                    if (circ.circularReferenceNo.isNotBlank()) {
                                        Text(
                                            text = "Ref: ${circ.circularReferenceNo}",
                                            fontFamily = JetBrainsMonoFamily,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = BengalEmerald
                                        )
                                    }
                                    Text(
                                        text = language.t(circ.descriptionEn, circ.descriptionBn.ifBlank { circ.descriptionEn }),
                                        style = MaterialTheme.typography.bodySmall,
                                        maxLines = if (expanded) Int.MAX_VALUE else 3
                                    )
                                    if (expanded && circ.officialPortalUrl.isNotBlank()) {
                                        Text(
                                            text = "${language.t("Official Portal", "অফিশিয়াল পোর্টাল")}: ${circ.officialPortalUrl}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    Text(
                                        text = language.t(
                                            if (expanded) "Tap to collapse" else "Tap to read full offline circular",
                                            if (expanded) "সংক্ষিপ্ত করুন" else "সম্পূর্ণ সার্কুলার পড়তে ট্যাপ করুন"
                                        ),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }

                    item {
                        Spacer(Modifier.height(6.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.NotificationsActive, null, tint = TerracottaGold)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = language.t("Saved Instant Job Alerts (${alerts.size})", "সেভ করা জব অ্যালার্ট (${alerts.size})"),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    if (alerts.isEmpty()) {
                        item {
                            Text(
                                text = language.t(
                                    "Open Filters on the Jobs tab and tap 'Save Alert' to receive instant matches.",
                                    "চাকরি ট্যাবে ফিল্টার খুলে 'অ্যালার্ট সেভ' ট্যাপ করে কাস্টম অ্যালার্ট তৈরি করুন।"
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else {
                        items(alerts, key = { it.id }) { alert ->
                            Surface(
                                onClick = { onApplyAlert(alert) },
                                color = MaterialTheme.colorScheme.surface,
                                shape = MaterialTheme.shapes.medium,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("saved_alert_${alert.id}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(alert.label, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                        Text(
                                            text = "${alert.category} • ${alert.district.ifBlank { "All BD" }} • Min ৳${alert.minSalaryBdt}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = language.t("Tap to view matching live jobs →", "মিল থাকা চাকরি দেখতে ট্যাপ করুন →"),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = BengalEmerald,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                    IconButton(onClick = { viewModel.deleteAlert(alert.id) }) {
                                        Icon(Icons.Filled.Delete, contentDescription = language.t("Delete alert", "অ্যালার্ট মুছুন"))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SeekerApplicationTrackerCard(
    application: ApplicationDoc,
    language: AppLanguage,
    viewModel: KajKhujiViewModel,
    onConfirmInterview: () -> Unit,
    onOpenChat: () -> Unit
) {
    val timelineFlow = remember(application.id) { viewModel.observeTimeline(application) }
    val timeline by timelineFlow.collectAsStateWithLifecycle(initialValue = emptyList())
    var expandedTimeline by remember { mutableStateOf(false) }

    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("application_card_${application.id}")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = language.t(application.jobTitleEn, application.jobTitleBn.ifBlank { application.jobTitleEn }),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = language.t(application.companyNameEn, application.companyNameBn.ifBlank { application.companyNameEn }),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(999.dp)
                ) {
                    Text(
                        text = "${application.matchScore}%",
                        fontFamily = JetBrainsMonoFamily,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            // Live 6-Stage Parcel-Style Progress Bar
            ApplicationStageProgressTracker(
                currentStage = application.currentStage,
                language = language
            )

            // Polite Rejection Notice if rejected
            if (application.currentStage == ApplicationStage.REJECTED.name && application.politeRejectionReason.isNotBlank()) {
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.45f),
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = language.t(
                            "Employer Feedback: ${application.politeRejectionReason}",
                            "নিয়োগকর্তার ফিডব্যাক: ${application.politeRejectionReason}"
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }

            // Interactive Interview Invitation Card
            if (application.interviewScheduledAtIso.isNotBlank()) {
                Surface(
                    color = TerracottaGold.copy(alpha = 0.12f),
                    shape = MaterialTheme.shapes.medium,
                    border = BorderStroke(1.dp, TerracottaGold.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.CalendarMonth, null, tint = TerracottaGold)
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = language.t("Interview Invitation", "ইন্টারভিউ আমন্ত্রণ"),
                                style = MaterialTheme.typography.titleSmall,
                                color = TerracottaGold,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = "${application.interviewType} • ${application.interviewScheduledAtIso}",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        if (application.interviewLocation.isNotBlank()) {
                            Text(
                                text = application.interviewLocation,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        if (!application.candidateConfirmed) {
                            Button(
                                onClick = onConfirmInterview,
                                colors = ButtonDefaults.buttonColors(containerColor = BengalEmerald),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("confirm_interview_${application.id}")
                            ) {
                                Icon(Icons.Filled.CheckCircle, null)
                                Spacer(Modifier.width(8.dp))
                                Text(language.t("1-Tap Confirm Attendance", "উপস্থিতি নিশ্চিত করুন"))
                            }
                        } else {
                            Text(
                                text = language.t("Attendance Confirmed ✓", "উপস্থিতি নিশ্চিত করা হয়েছে ✓"),
                                style = MaterialTheme.typography.labelLarge,
                                color = VerifiedGreen,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            PrivacyShieldBanner(contactUnlocked = application.contactUnlocked, language = language)

            // Allow candidate to release verified Phone & Email to HR immediately upon Shortlist (even before interview invite)
            if (application.contactUnlocked &&
                application.candidatePhoneUnlocked.isBlank() &&
                application.interviewScheduledAtIso.isBlank() &&
                application.currentStage != ApplicationStage.REJECTED.name
            ) {
                OutlinedButton(
                    onClick = onConfirmInterview,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("release_contact_${application.id}")
                ) {
                    Icon(Icons.Filled.CheckCircle, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        language.t(
                            "Release Verified Phone & Email to Shortlisted HR",
                            "শর্টলিস্টেড এইচআর-এর সাথে ফোন ও ইমেইল শেয়ার করুন"
                        )
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = { expandedTimeline = !expandedTimeline },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Text(
                        language.t(
                            if (expandedTimeline) "Hide Logs" else "Audit Trail (${timeline.size})",
                            if (expandedTimeline) "লগ লুকান" else "টাইমলাইন (${timeline.size})"
                        )
                    )
                }
                if (application.contactUnlocked) {
                    Button(
                        onClick = onOpenChat,
                        colors = ButtonDefaults.buttonColors(containerColor = BengalEmerald),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("open_e2ee_chat_${application.id}")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Chat, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(language.t("E2EE Chat", "এনক্রিপ্টেড চ্যাট"))
                    }
                }
            }

            if (expandedTimeline && timeline.isNotEmpty()) {
                HorizontalDivider()
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    timeline.forEach { log ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "• ${log.newStage}: ${language.t(log.noteEn, log.noteBn.ifBlank { log.noteEn })}",
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SkillBadgesSection(
    earnedBadges: List<SkillBadgeDoc>,
    language: AppLanguage,
    onStartQuiz: (SkillQuizDto) -> Unit
) {
    val nowMs = System.currentTimeMillis()
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.EmojiEvents, null, tint = BengalEmerald, modifier = Modifier.size(26.dp))
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = language.t(
                            "Pass >= 80% on any 5-minute assessment to earn a Verified Skill Badge displayed at the top of employer ATS lists. Failed attempts trigger a 30-day anti-cheat cooldown.",
                            "যেকোনো ৫-মিনিটের পরীক্ষায় ৮০%+ পেলেই ভেরিফাইড স্কিল ব্যাজ অর্জন করবেন যা নিয়োগকর্তার তালিকার শীর্ষে দেখাবে।"
                        ),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }

        items(SkillQuizBank.quizzes, key = { it.slug }) { quiz ->
            val existing = earnedBadges.firstOrNull { it.skillSlug == quiz.slug }
            val passed = existing?.passed == true
            val onCooldown = !passed && (existing?.cooldownUntilEpochMs ?: 0L) > nowMs
            val daysLeft = if (onCooldown) {
                (((existing!!.cooldownUntilEpochMs - nowMs) / (24L * 60 * 60 * 1000)) + 1).toInt()
            } else 0

            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = MaterialTheme.shapes.large,
                border = BorderStroke(1.dp, if (passed) VerifiedGreen else MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = language.t(quiz.titleEn, quiz.titleBn),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                        if (passed) {
                            Surface(
                                color = VerifiedGreen,
                                shape = RoundedCornerShape(999.dp)
                            ) {
                                Text(
                                    text = "${existing!!.scorePercent}% ✓",
                                    fontFamily = JetBrainsMonoFamily,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                    Text(
                        text = language.t(quiz.descriptionEn, quiz.descriptionBn),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(
                        onClick = { onStartQuiz(quiz) },
                        enabled = !passed && !onCooldown,
                        colors = ButtonDefaults.buttonColors(containerColor = BengalEmerald),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("start_quiz_${quiz.slug}")
                    ) {
                        Text(
                            text = when {
                                passed -> language.t("Verified Badge Active", "ভেরিফাইড ব্যাজ অর্জিত")
                                onCooldown -> language.t("Cooldown: $daysLeft days remaining", "বিরতি: $daysLeft দিন বাকি")
                                else -> language.t("Start 5-Min Timed Assessment", "৫-মিনিটের পরীক্ষা শুরু করুন")
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TimedSkillQuizRunner(
    quiz: SkillQuizDto,
    language: AppLanguage,
    onComplete: (scorePercent: Int, passed: Boolean) -> Unit,
    onCancel: () -> Unit
) {
    BackHandler(onBack = onCancel)
    val randomizedQuestions = remember(quiz.slug) { quiz.questions.shuffled() }
    var currentIndex by remember { mutableIntStateOf(0) }
    var correctCount by remember { mutableIntStateOf(0) }
    var secondsLeft by remember(currentIndex) { mutableIntStateOf(60) }

    fun advance(selectedIndex: Int?) {
        val currentQ = randomizedQuestions[currentIndex]
        val updatedCorrect = if (selectedIndex == currentQ.correctOptionIndex) correctCount + 1 else correctCount
        if (currentIndex + 1 >= randomizedQuestions.size) {
            val percent = ((updatedCorrect.toDouble() / randomizedQuestions.size.toDouble()) * 100.0).toInt()
            onComplete(percent, percent >= quiz.passingScorePercent)
        } else {
            correctCount = updatedCorrect
            currentIndex += 1
        }
    }

    LaunchedEffect(currentIndex) {
        while (secondsLeft > 0) {
            delay(1000L)
            secondsLeft -= 1
        }
        advance(null)
    }

    val question = randomizedQuestions[currentIndex]
    val options = if (language == AppLanguage.BN) question.optionsBn else question.optionsEn

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = language.t(quiz.titleEn, quiz.titleBn),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
            Surface(
                color = if (secondsLeft <= 15) ScamCrimson else BengalEmerald,
                shape = RoundedCornerShape(999.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.Timer, null, tint = Color.White, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "${secondsLeft}s",
                        fontFamily = JetBrainsMonoFamily,
                        color = Color.White,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }

        Text(
            text = language.t(
                "Question ${currentIndex + 1} of ${randomizedQuestions.size}",
                "প্রশ্ন ${currentIndex + 1} / ${randomizedQuestions.size}"
            ),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary
        )

        Surface(
            color = MaterialTheme.colorScheme.surface,
            shape = MaterialTheme.shapes.large,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = if (language == AppLanguage.BN) question.questionBn else question.questionEn,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(18.dp)
            )
        }

        options.forEachIndexed { idx, opt ->
            OutlinedButton(
                onClick = { advance(idx) },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("quiz_option_$idx")
            ) {
                Text(
                    text = opt,
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                )
            }
        }

        Spacer(Modifier.height(8.dp))
        OutlinedButton(
            onClick = onCancel,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            Text(language.t("Exit Quiz", "পরীক্ষা থেকে বের হন"))
        }
    }
}
