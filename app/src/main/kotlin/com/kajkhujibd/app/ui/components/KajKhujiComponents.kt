package com.kajkhujibd.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DataSaverOn
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.PersonSearch
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.kajkhujibd.app.R
import com.kajkhujibd.app.ui.theme.BengalEmerald
import com.kajkhujibd.app.ui.theme.JetBrainsMonoFamily
import com.kajkhujibd.app.ui.theme.ScamCrimson
import com.kajkhujibd.app.ui.theme.ShieldLockBlue
import com.kajkhujibd.app.ui.theme.TerracottaGold
import com.kajkhujibd.app.ui.theme.VerifiedGreen
import com.kajkhujibd.app.ui.theme.t
import com.kajkhujibd.shared.domain.MatchScoreBreakdown
import com.kajkhujibd.shared.geo.BangladeshLocations
import com.kajkhujibd.shared.i18n.AppLanguage
import com.kajkhujibd.shared.model.ApplicationStage
import com.kajkhujibd.shared.model.UserRole
import java.text.NumberFormat
import java.util.Locale

@Composable
fun KajKhujiBrandLogoMark(
    sizeDp: Int = 34,
    modifier: Modifier = Modifier
) {
    Surface(
        color = Color(0xFF064B38),
        shape = RoundedCornerShape((sizeDp * 0.28f).dp),
        border = BorderStroke(1.25.dp, Color(0xFFD9A441).copy(alpha = 0.72f)),
        shadowElevation = 2.dp,
        modifier = modifier.size(sizeDp.dp)
    ) {
        Image(
            painter = painterResource(R.drawable.ic_kajkhuji_mark),
            contentDescription = "KajKhuji Emblem",
            contentScale = ContentScale.Crop,
            modifier = Modifier.size(sizeDp.dp)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KajKhujiTopBar(
    language: AppLanguage,
    activeRole: UserRole,
    isAdmin: Boolean,
    darkMode: Boolean,
    dataSaver: Boolean,
    onToggleLanguage: () -> Unit,
    onToggleDarkMode: () -> Unit,
    onToggleDataSaver: () -> Unit,
    onSwitchRole: (UserRole) -> Unit,
    onSignOut: () -> Unit
) {
    var roleMenuOpen by remember { mutableStateOf(false) }

    TopAppBar(
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface,
            titleContentColor = MaterialTheme.colorScheme.onSurface
        ),
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                KajKhujiBrandLogoMark(sizeDp = 34)
                Spacer(Modifier.width(9.dp))
                Column {
                    Text(
                        text = language.t("KajKhuji", "কাজখুঁজি"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                    Text(
                        text = when (activeRole) {
                            UserRole.SEEKER -> language.t("Jobs • Network", "চাকরি • নেটওয়ার্ক")
                            UserRole.EMPLOYER -> language.t("Employer ATS", "নিয়োগকর্তা প্যানেল")
                            UserRole.SUPER_ADMIN -> language.t("Super Admin", "সুপার অ্যাডমিন")
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1
                    )
                }
            }
        },
        actions = {
            // Role Switcher
            Box {
                Surface(
                    onClick = { roleMenuOpen = true },
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(999.dp),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .height(36.dp)
                        .testTag("role_switcher_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = when (activeRole) {
                                UserRole.SEEKER -> Icons.Filled.PersonSearch
                                UserRole.EMPLOYER -> Icons.Filled.Business
                                UserRole.SUPER_ADMIN -> Icons.Filled.AdminPanelSettings
                            },
                            contentDescription = language.t("Switch workspace", "ওয়ার্কস্পেস পরিবর্তন"),
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.Filled.ExpandMore,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                DropdownMenu(
                    expanded = roleMenuOpen,
                    onDismissRequest = { roleMenuOpen = false }
                ) {
                    DropdownMenuItem(
                        text = { Text(language.t("Job Seeker Mode", "চাকরিপ্রার্থী মোড")) },
                        leadingIcon = { Icon(Icons.Filled.PersonSearch, null) },
                        onClick = {
                            roleMenuOpen = false
                            onSwitchRole(UserRole.SEEKER)
                        },
                        modifier = Modifier.testTag("switch_role_seeker")
                    )
                    DropdownMenuItem(
                        text = { Text(language.t("Employer ATS Mode", "নিয়োগকর্তা মোড")) },
                        leadingIcon = { Icon(Icons.Filled.Business, null) },
                        onClick = {
                            roleMenuOpen = false
                            onSwitchRole(UserRole.EMPLOYER)
                        },
                        modifier = Modifier.testTag("switch_role_employer")
                    )
                    if (isAdmin) {
                        DropdownMenuItem(
                            text = { Text(language.t("Super Admin Control", "সুপার অ্যাডমিন কন্ট্রোল")) },
                            leadingIcon = { Icon(Icons.Filled.AdminPanelSettings, null) },
                            onClick = {
                                roleMenuOpen = false
                                onSwitchRole(UserRole.SUPER_ADMIN)
                            },
                            modifier = Modifier.testTag("switch_role_admin")
                        )
                    }
                }
            }

            // Instant Bilingual Pill (Zero Reload)
            Surface(
                onClick = onToggleLanguage,
                color = MaterialTheme.colorScheme.secondaryContainer,
                shape = RoundedCornerShape(999.dp),
                modifier = Modifier
                    .padding(start = 4.dp)
                    .minimumInteractiveComponentSize()
                    .height(36.dp)
                    .testTag("topbar_language_toggle")
            ) {
                Box(
                    modifier = Modifier.padding(horizontal = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (language == AppLanguage.BN) "EN" else "বাংলা",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }

            // Data-Saver / Lite Mode Toggle
            IconButton(
                onClick = onToggleDataSaver,
                modifier = Modifier.testTag("data_saver_toggle")
            ) {
                Icon(
                    imageVector = Icons.Filled.DataSaverOn,
                    contentDescription = language.t("Toggle Data-Saver Lite Mode", "ডাটা-সেভার লাইট মোড"),
                    tint = if (dataSaver) TerracottaGold else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Dark/Light Mode Toggle
            IconButton(
                onClick = onToggleDarkMode,
                modifier = Modifier.testTag("dark_mode_toggle")
            ) {
                Icon(
                    imageVector = if (darkMode) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                    contentDescription = language.t("Toggle theme", "থিম পরিবর্তন"),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Sign Out
            IconButton(
                onClick = onSignOut,
                modifier = Modifier.testTag("sign_out_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Logout,
                    contentDescription = language.t("Sign out", "লগআউট"),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    )
}

fun formatBdtAmount(amount: Int, currency: String = "BDT"): String {
    val formatted = NumberFormat.getNumberInstance(Locale.US).format(amount)
    return if (currency.equals("USD", ignoreCase = true)) "$$formatted" else "৳$formatted"
}

@Composable
fun SalaryPill(
    minAmount: Int,
    maxAmount: Int,
    currency: String,
    period: String,
    language: AppLanguage,
    modifier: Modifier = Modifier
) {
    val suffix = when (period.uppercase()) {
        "DAILY" -> language.t("/day", "/দিন")
        "HOURLY" -> language.t("/hr", "/ঘণ্টা")
        else -> language.t("/mo", "/মাস")
    }
    val text = "${formatBdtAmount(minAmount, currency)} – ${formatBdtAmount(maxAmount, currency)}$suffix"
    Surface(
        color = MaterialTheme.colorScheme.primaryContainer,
        shape = RoundedCornerShape(10.dp),
        modifier = modifier
    ) {
        Text(
            text = text,
            fontFamily = JetBrainsMonoFamily,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            maxLines = 1
        )
    }
}

@Composable
fun VerifiedEmployerShield(
    verified: Boolean,
    language: AppLanguage,
    isGovtCircular: Boolean = false
) {
    val bg = when {
        isGovtCircular -> MaterialTheme.colorScheme.tertiaryContainer
        verified -> VerifiedGreen.copy(alpha = 0.14f)
        else -> MaterialTheme.colorScheme.surfaceVariant
    }
    val fg = when {
        isGovtCircular -> MaterialTheme.colorScheme.onTertiaryContainer
        verified -> VerifiedGreen
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    val label = when {
        isGovtCircular -> language.t("Official Govt/Bank", "সরকারি/ব্যাংক সার্কুলার")
        verified -> language.t("Verified Employer", "ভেরিফাইড কোম্পানি")
        else -> language.t("Pending Review", "যাচাই অপেক্ষমাণ")
    }
    Surface(
        color = bg,
        shape = RoundedCornerShape(999.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Filled.Verified,
                contentDescription = null,
                tint = fg,
                modifier = Modifier.size(14.dp)
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = fg,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )
        }
    }
}

@Composable
fun HrResponseRatePill(
    ratePercent: Int,
    language: AppLanguage
) {
    val high = ratePercent >= 80
    Surface(
        color = if (high) BengalEmerald.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(999.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Filled.Bolt,
                contentDescription = null,
                tint = if (high) BengalEmerald else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(13.dp)
            )
            Spacer(Modifier.width(3.dp))
            Text(
                text = language.t("$ratePercent% HR Views", "$ratePercent% সিভি ভিউ"),
                style = MaterialTheme.typography.labelSmall,
                color = if (high) BengalEmerald else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun PrivacyShieldBanner(
    contactUnlocked: Boolean,
    language: AppLanguage,
    modifier: Modifier = Modifier
) {
    val bg = if (contactUnlocked) VerifiedGreen.copy(alpha = 0.12f) else ShieldLockBlue.copy(alpha = 0.12f)
    val fg = if (contactUnlocked) VerifiedGreen else ShieldLockBlue
    Surface(
        color = bg,
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.dp, fg.copy(alpha = 0.35f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (contactUnlocked) Icons.Filled.LockOpen else Icons.Filled.Lock,
                contentDescription = null,
                tint = fg,
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (contactUnlocked) {
                        language.t("Privacy Shield Unlocked (Shortlisted)", "প্রাইভেসি শিল্ড আনলক হয়েছে (শর্টলিস্টেড)")
                    } else {
                        language.t("Candidate Privacy Shield Active", "প্রার্থী প্রাইভেসি শিল্ড সক্রিয়")
                    },
                    style = MaterialTheme.typography.labelLarge,
                    color = fg,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (contactUnlocked) {
                        language.t(
                            "Direct phone, email, and ECDH+AES-256-GCM E2EE messaging are now enabled.",
                            "সরাসরি ফোন, ইমেইল এবং এন্ড-টু-এন্ড এনক্রিপ্টেড চ্যাট এখন সক্রিয়।"
                        )
                    } else {
                        language.t(
                            "Phone, email, and chat remain masked until employer shortlists this application.",
                            "নিয়োগকর্তা শর্টলিস্ট না করা পর্যন্ত ফোন, ইমেইল ও চ্যাট সম্পূর্ণ গোপন থাকবে।"
                        )
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun MatchScoreBreakdownCard(
    breakdown: MatchScoreBreakdown,
    language: AppLanguage,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = language.t("100-Point Commute & Skill Match", "১০০-পয়েন্ট ম্যাচ স্কোর বিশ্লেষণ"),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Surface(
                    color = if (breakdown.totalScore >= 75) VerifiedGreen else TerracottaGold,
                    shape = RoundedCornerShape(999.dp)
                ) {
                    Text(
                        text = "${breakdown.totalScore}/100",
                        fontFamily = JetBrainsMonoFamily,
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            MatchMetricBar(
                label = language.t("Skills (50 pts)", "দক্ষতা (৫০)"),
                score = breakdown.skillScore,
                max = 50
            )
            MatchMetricBar(
                label = language.t("Experience (20 pts)", "অভিজ্ঞতা (২০)"),
                score = breakdown.experienceScore,
                max = 20
            )
            MatchMetricBar(
                label = language.t("Salary Fit (15 pts)", "বেতন সামঞ্জস্য (১৫)"),
                score = breakdown.salaryScore,
                max = 15
            )
            MatchMetricBar(
                label = language.t("Thana Commute (15 pts)", "থানা/যাতায়াত (১৫)"),
                score = breakdown.locationScore,
                max = 15
            )

            if (breakdown.missingSkills.isNotEmpty()) {
                Text(
                    text = language.t(
                        "Missing skills to level up: ${breakdown.missingSkills.joinToString(", ")}",
                        "যে দক্ষতাগুলো যুক্ত করলে ম্যাচ বাড়বে: ${breakdown.missingSkills.joinToString(", ")}"
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = TerracottaGold
                )
            }
        }
    }
}

@Composable
private fun MatchMetricBar(label: String, score: Int, max: Int) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = label, style = MaterialTheme.typography.bodySmall)
            Text(
                text = "$score/$max",
                fontFamily = JetBrainsMonoFamily,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary
            )
        }
        LinearProgressIndicator(
            progress = { (score.toFloat() / max.toFloat()).coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(999.dp))
        )
    }
}

@Composable
fun ApplicationStageProgressTracker(
    currentStage: String,
    language: AppLanguage,
    modifier: Modifier = Modifier
) {
    val stages = listOf(
        ApplicationStage.APPLIED to language.t("Applied", "আবেদন"),
        ApplicationStage.CV_VIEWED to language.t("CV Viewed", "সিভি দেখা"),
        ApplicationStage.SHORTLISTED to language.t("Shortlisted", "শর্টলিস্ট"),
        ApplicationStage.INTERVIEW_SCHEDULED to language.t("Interview", "ইন্টারভিউ"),
        ApplicationStage.OFFERED to language.t("Offered", "অফার")
    )
    val isRejected = currentStage == ApplicationStage.REJECTED.name
    val activeIdx = stages.indexOfFirst { it.first.name == currentStage }
        .let { if (it == -1 && isRejected) 1 else it.coerceAtLeast(0) }

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            stages.forEachIndexed { index, (stage, label) ->
                val reached = index <= activeIdx && !isRejected
                val isCurrent = stage.name == currentStage
                val bg = when {
                    isCurrent -> BengalEmerald
                    reached -> BengalEmerald.copy(alpha = 0.16f)
                    else -> MaterialTheme.colorScheme.surfaceVariant
                }
                val fg = when {
                    isCurrent -> Color.White
                    reached -> BengalEmerald
                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                }
                Surface(
                    color = bg,
                    shape = RoundedCornerShape(999.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (reached) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = fg,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                        }
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall,
                            color = fg,
                            fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                }
            }
            if (isRejected) {
                Surface(
                    color = ScamCrimson,
                    shape = RoundedCornerShape(999.dp)
                ) {
                    Text(
                        text = language.t("Closed / Polite Decline", "সম্পন্ন / প্রত্যাখ্যাত"),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }
        }
    }
}

/**
 * 3-Tier Bangladesh Location Picker: 8 Divisions -> 64 Districts -> Exact Thana/Area.
 */
@Composable
fun BangladeshLocationPicker(
    selectedDivision: String,
    selectedDistrict: String,
    selectedThana: String,
    language: AppLanguage,
    allowAllOption: Boolean = false,
    onLocationChanged: (division: String, district: String, thana: String) -> Unit
) {
    var divMenu by remember { mutableStateOf(false) }
    var distMenu by remember { mutableStateOf(false) }
    var thanaMenu by remember { mutableStateOf(false) }

    val currentDiv = BangladeshLocations.divisions.firstOrNull {
        it.nameEn.equals(selectedDivision, ignoreCase = true) || it.slug.equals(selectedDivision, ignoreCase = true)
    }
    val districts = remember(currentDiv) {
        if (currentDiv != null) BangladeshLocations.districtsForDivision(currentDiv.slug)
        else BangladeshLocations.districts
    }
    val currentDist = districts.firstOrNull {
        it.nameEn.equals(selectedDistrict, ignoreCase = true) || it.slug.equals(selectedDistrict, ignoreCase = true)
    }
    val thanas = remember(currentDist) {
        currentDist?.thanas ?: emptyList()
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.LocationOn,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = language.t(
                    "Bangladesh Location (8 Divisions → 64 Districts → Thana)",
                    "বাংলাদেশ লোকেশন (৮ বিভাগ → ৬৪ জেলা → থানা/এলাকা)"
                ),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Division Picker
            Box(modifier = Modifier.weight(1f)) {
                OutlinedButton(
                    onClick = { divMenu = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text(
                        text = currentDiv?.let { if (language == AppLanguage.BN) it.nameBn else it.nameEn }
                            ?: language.t("All Div", "সব বিভাগ"),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.labelMedium
                    )
                }
                DropdownMenu(expanded = divMenu, onDismissRequest = { divMenu = false }) {
                    if (allowAllOption) {
                        DropdownMenuItem(
                            text = { Text(language.t("All Divisions", "সব বিভাগ")) },
                            onClick = {
                                divMenu = false
                                onLocationChanged("", "", "")
                            }
                        )
                    }
                    BangladeshLocations.divisions.forEach { div ->
                        DropdownMenuItem(
                            text = { Text(if (language == AppLanguage.BN) "${div.nameBn} (${div.nameEn})" else div.nameEn) },
                            onClick = {
                                divMenu = false
                                val firstDist = BangladeshLocations.districtsForDivision(div.slug).firstOrNull()
                                val firstThana = firstDist?.thanas?.firstOrNull()
                                onLocationChanged(
                                    div.nameEn,
                                    if (allowAllOption) "" else (firstDist?.nameEn ?: ""),
                                    if (allowAllOption) "" else (firstThana?.nameEn ?: "")
                                )
                            }
                        )
                    }
                }
            }

            // District Picker
            Box(modifier = Modifier.weight(1f)) {
                OutlinedButton(
                    onClick = { distMenu = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text(
                        text = currentDist?.let { if (language == AppLanguage.BN) it.nameBn else it.nameEn }
                            ?: language.t("All Dist", "সব জেলা"),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.labelMedium
                    )
                }
                DropdownMenu(expanded = distMenu, onDismissRequest = { distMenu = false }) {
                    if (allowAllOption) {
                        DropdownMenuItem(
                            text = { Text(language.t("All Districts", "সব জেলা")) },
                            onClick = {
                                distMenu = false
                                onLocationChanged(selectedDivision, "", "")
                            }
                        )
                    }
                    districts.forEach { dist ->
                        DropdownMenuItem(
                            text = { Text(if (language == AppLanguage.BN) "${dist.nameBn} (${dist.nameEn})" else dist.nameEn) },
                            onClick = {
                                distMenu = false
                                val parentDiv = BangladeshLocations.divisions.firstOrNull { it.slug == dist.divisionSlug }
                                onLocationChanged(
                                    parentDiv?.nameEn ?: selectedDivision,
                                    dist.nameEn,
                                    if (allowAllOption) "" else (dist.thanas.firstOrNull()?.nameEn ?: "")
                                )
                            }
                        )
                    }
                }
            }

            // Thana Picker
            Box(modifier = Modifier.weight(1f)) {
                OutlinedButton(
                    onClick = { thanaMenu = true },
                    enabled = thanas.isNotEmpty(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    val matchedThana = thanas.firstOrNull { it.nameEn.equals(selectedThana, ignoreCase = true) }
                    Text(
                        text = matchedThana?.let { if (language == AppLanguage.BN) it.nameBn else it.nameEn }
                            ?: selectedThana.ifBlank { language.t("All Thana", "সব থানা") },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.labelMedium
                    )
                }
                DropdownMenu(expanded = thanaMenu, onDismissRequest = { thanaMenu = false }) {
                    if (allowAllOption) {
                        DropdownMenuItem(
                            text = { Text(language.t("All Thanas", "সব থানা")) },
                            onClick = {
                                thanaMenu = false
                                onLocationChanged(selectedDivision, selectedDistrict, "")
                            }
                        )
                    }
                    thanas.forEach { thana ->
                        DropdownMenuItem(
                            text = { Text(if (language == AppLanguage.BN) "${thana.nameBn} (${thana.nameEn})" else thana.nameEn) },
                            onClick = {
                                thanaMenu = false
                                onLocationChanged(selectedDivision, selectedDistrict, thana.nameEn)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun KajKhujiEmptyState(
    title: String,
    subtitle: String,
    dataSaver: Boolean = false,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (!dataSaver) {
                Image(
                    painter = painterResource(R.drawable.img_empty_state),
                    contentDescription = title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(130.dp)
                        .clip(RoundedCornerShape(18.dp))
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (actionLabel != null && onAction != null) {
                OutlinedButton(
                    onClick = onAction,
                    modifier = Modifier.height(48.dp)
                ) {
                    Text(actionLabel)
                }
            }
        }
    }
}

@Composable
fun HorizontalChipBar(
    items: List<Pair<String, String>>,
    selectedKey: String,
    onSelected: (String) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items.forEach { (key, label) ->
            FilterChip(
                selected = selectedKey == key,
                onClick = { onSelected(key) },
                label = { Text(label, maxLines = 1) }
            )
        }
    }
}
