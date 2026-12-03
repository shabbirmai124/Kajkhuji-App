package com.kajkhujibd.app.ui.seeker

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.browser.customtabs.CustomTabsIntent
import androidx.core.content.ContextCompat
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.ReportProblem
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.WorkOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kajkhujibd.app.data.remote.JobDoc
import com.kajkhujibd.app.data.remote.SeekerProfileDoc
import com.kajkhujibd.app.ui.components.BangladeshLocationPicker
import com.kajkhujibd.app.ui.components.HorizontalChipBar
import com.kajkhujibd.app.ui.components.HrResponseRatePill
import com.kajkhujibd.app.ui.components.KajKhujiEmptyState
import com.kajkhujibd.app.ui.components.MatchScoreBreakdownCard
import com.kajkhujibd.app.ui.components.SalaryPill
import com.kajkhujibd.app.ui.components.VerifiedEmployerShield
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
import com.kajkhujibd.shared.model.JobCategory
import com.kajkhujibd.shared.model.JobSourceType
import com.kajkhujibd.shared.model.WorkplaceType
import kotlin.math.roundToInt

@Composable
fun JobDiscoveryScreen(
    language: AppLanguage,
    dataSaver: Boolean,
    viewModel: KajKhujiViewModel,
    initialJobId: String? = null,
    onConsumedInitialJobId: () -> Unit = {}
) {
    val context = LocalContext.current
    val jobsState by viewModel.publishedJobs.collectAsStateWithLifecycle()
    val profileState by viewModel.seekerProfile.collectAsStateWithLifecycle()
    val appsState by viewModel.seekerApplications.collectAsStateWithLifecycle()
    val filter by viewModel.filterState.collectAsStateWithLifecycle()
    val offlineCirculars by viewModel.offlineCirculars.collectAsStateWithLifecycle()

    val profile = (profileState as? UiState.Success)?.data
    val appliedJobIds = remember(appsState) {
        ((appsState as? UiState.Success)?.data ?: emptyList()).map { it.jobId }.toSet()
    }
    val offlineIds = remember(offlineCirculars) { offlineCirculars.map { it.jobId }.toSet() }

    var selectedJob by remember { mutableStateOf<JobDoc?>(null) }
    var showFilters by remember { mutableStateOf(false) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ ->
        viewModel.saveCustomAlert("")
    }

    LaunchedEffect(initialJobId, jobsState) {
        if (!initialJobId.isNullOrBlank() && jobsState is UiState.Success) {
            val match = (jobsState as UiState.Success<List<JobDoc>>).data
                .firstOrNull { it.id == initialJobId }
            if (match != null) {
                selectedJob = match
            }
            onConsumedInitialJobId()
        }
    }

    if (selectedJob != null) {
        val job = selectedJob!!
        JobDetailView(
            job = job,
            profile = profile,
            alreadyApplied = job.id in appliedJobIds,
            savedOffline = job.id in offlineIds,
            language = language,
            viewModel = viewModel,
            onToggleSaveOffline = { viewModel.toggleSaveJobOffline(job) },
            onBack = { selectedJob = null }
        )
        return
    }

    val tabs = listOf(
        "RECOMMENDED" to language.t("Recommended", "প্রস্তাবিত"),
        "NEAR_ME" to language.t("Near My Area", "আমার এলাকায়"),
        "FRESHER" to language.t("Fresher", "ফ্রেশার"),
        "PART_TIME" to language.t("Part-Time", "পার্ট-টাইম"),
        "REMOTE" to language.t("Remote", "রিমোট"),
        "GOVT_BANK" to language.t("Govt & Bank", "সরকারি ও ব্যাংক")
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Search + Filter + Alert Row
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = filter.query,
                        onValueChange = { q -> viewModel.updateFilter { it.copy(query = q) } },
                        placeholder = {
                            Text(
                                language.t(
                                    "Search role, skill, company, or thana...",
                                    "পদবি, দক্ষতা, কোম্পানি বা থানা খুঁজুন..."
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("job_search_input")
                    )
                    Surface(
                        onClick = { showFilters = !showFilters },
                        color = if (showFilters) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .size(54.dp)
                            .testTag("job_filter_toggle")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.FilterList,
                                contentDescription = language.t("Filters", "ফিল্টার"),
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                // Personalized Discovery Tabs
                HorizontalChipBar(
                    items = tabs,
                    selectedKey = filter.tab,
                    onSelected = { tab -> viewModel.updateFilter { it.copy(tab = tab) } }
                )

                // Collapsible Smart Filter Drawer
                if (showFilters) {
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = MaterialTheme.shapes.medium,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            BangladeshLocationPicker(
                                selectedDivision = filter.division,
                                selectedDistrict = filter.district,
                                selectedThana = filter.thanaArea,
                                language = language,
                                allowAllOption = true,
                                onLocationChanged = { div, dist, thana ->
                                    viewModel.updateFilter {
                                        it.copy(division = div, district = dist, thanaArea = thana)
                                    }
                                }
                            )

                            Text(
                                text = language.t("Category", "ক্যাটাগরি"),
                                style = MaterialTheme.typography.labelLarge
                            )
                            HorizontalChipBar(
                                items = JobCategory.entries.map {
                                    it.name to if (language == AppLanguage.BN) it.labelBn else it.labelEn
                                },
                                selectedKey = filter.category,
                                onSelected = { cat -> viewModel.updateFilter { it.copy(category = cat) } }
                            )

                            Text(
                                text = language.t("Workplace", "কর্মস্থল"),
                                style = MaterialTheme.typography.labelLarge
                            )
                            HorizontalChipBar(
                                items = listOf("ALL" to language.t("Any", "সব")) +
                                    WorkplaceType.entries.map {
                                        it.name to if (language == AppLanguage.BN) it.labelBn else it.labelEn
                                    },
                                selectedKey = filter.workplaceType,
                                onSelected = { wp -> viewModel.updateFilter { it.copy(workplaceType = wp) } }
                            )

                            Column {
                                Text(
                                    text = language.t(
                                        "Minimum Salary: ${formatBdtAmount(filter.minSalaryBdt)}",
                                        "সর্বনিম্ন বেতন: ${formatBdtAmount(filter.minSalaryBdt)}"
                                    ),
                                    style = MaterialTheme.typography.labelLarge
                                )
                                Slider(
                                    value = filter.minSalaryBdt.toFloat(),
                                    onValueChange = { v ->
                                        val rounded = (v / 5000f).roundToInt() * 5000
                                        viewModel.updateFilter { it.copy(minSalaryBdt = rounded) }
                                    },
                                    valueRange = 0f..150000f
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = language.t("Fast-Responder HR only (>=80%)", "দ্রুত সাড়া দেওয়া এইচআর (>=৮০%)"),
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Switch(
                                    checked = filter.fastResponderOnly,
                                    onCheckedChange = { checked ->
                                        viewModel.updateFilter { it.copy(fastResponderOnly = checked) }
                                    }
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        viewModel.updateFilter {
                                            it.copy(
                                                query = "",
                                                division = "",
                                                district = "",
                                                thanaArea = "",
                                                category = "ALL",
                                                workplaceType = "ALL",
                                                minSalaryBdt = 0,
                                                fastResponderOnly = false
                                            )
                                        }
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                ) {
                                    Text(language.t("Reset", "রিসেট"))
                                }
                                Button(
                                    onClick = {
                                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                            ContextCompat.checkSelfPermission(
                                                context,
                                                Manifest.permission.POST_NOTIFICATIONS
                                            ) != PackageManager.PERMISSION_GRANTED
                                        ) {
                                            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                        } else {
                                            viewModel.saveCustomAlert("")
                                        }
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("save_job_alert_button")
                                ) {
                                    Icon(Icons.Filled.NotificationsActive, null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(language.t("Save Alert", "অ্যালার্ট সেভ"))
                                }
                            }
                        }
                    }
                }
            }
        }

        when (val state = jobsState) {
            is UiState.Loading -> {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 48.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
            }
            is UiState.Error -> {
                item {
                    KajKhujiEmptyState(
                        title = language.t("Could not load jobs", "চাকরি লোড করা যায়নি"),
                        subtitle = state.message,
                        dataSaver = dataSaver
                    )
                }
            }
            is UiState.Success -> {
                val allLiveJobs = state.data
                val hotJobs = allLiveJobs
                    .sortedByDescending { (if (it.featuredBoosted) 100 else 0) + it.hrResponseRatePercent }
                    .take(5)

                // BDJobs-Style Hot Jobs & Featured Verified Employers Strip
                if (hotJobs.isNotEmpty() && filter.query.isBlank() && filter.category == "ALL") {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.LocalFireDepartment,
                                        contentDescription = null,
                                        tint = TerracottaGold,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = language.t("Hot Jobs • Verified Employers", "হট জবস • ভেরিফাইড কোম্পানি"),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Text(
                                    text = "${allLiveJobs.size} ${language.t("Live", "সক্রিয়")}",
                                    fontFamily = JetBrainsMonoFamily,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = BengalEmerald,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                hotJobs.forEach { hotJob ->
                                    Surface(
                                        onClick = { selectedJob = hotJob },
                                        color = MaterialTheme.colorScheme.surface,
                                        shape = RoundedCornerShape(16.dp),
                                        border = BorderStroke(
                                            width = 1.dp,
                                            color = if (hotJob.featuredBoosted) TerracottaGold else MaterialTheme.colorScheme.outlineVariant
                                        ),
                                        modifier = Modifier
                                            .width(236.dp)
                                            .testTag("hot_job_card_${hotJob.id}")
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(12.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            VerifiedEmployerShield(
                                                verified = hotJob.companyVerified,
                                                language = language,
                                                isGovtCircular = hotJob.sourceType == JobSourceType.GOVT_BANK_CIRCULAR.name
                                            )
                                            Text(
                                                text = language.t(hotJob.titleEn, hotJob.titleBn.ifBlank { hotJob.titleEn }),
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = "${language.t(hotJob.companyNameEn, hotJob.companyNameBn.ifBlank { hotJob.companyNameEn })} • ${hotJob.thanaArea}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            SalaryPill(
                                                minAmount = hotJob.salaryMinBdt,
                                                maxAmount = hotJob.salaryMaxBdt,
                                                currency = hotJob.currency,
                                                period = hotJob.salaryPeriod,
                                                language = language
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // BDJobs-Style Quick Category Directory with Live Counts
                    item {
                        val quickCategories = remember(allLiveJobs) {
                            listOf(
                                JobCategory.IT_ENGINEERING,
                                JobCategory.CORPORATE_FINANCE,
                                JobCategory.RETAIL_SHOWROOM,
                                JobCategory.GARMENTS_TEXTILE,
                                JobCategory.DELIVERY_LOGISTICS,
                                JobCategory.GOVT_BANK
                            ).map { cat ->
                                val count = allLiveJobs.count {
                                    it.category == cat.name ||
                                        (cat == JobCategory.GOVT_BANK && it.sourceType == JobSourceType.GOVT_BANK_CIRCULAR.name)
                                }
                                cat to count
                            }
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = language.t("Browse by Bangladesh Sector", "খাত অনুযায়ী চাকরি খুঁজুন"),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                quickCategories.forEach { (cat, count) ->
                                    val selected = filter.category == cat.name
                                    Surface(
                                        onClick = {
                                            viewModel.updateFilter {
                                                it.copy(category = if (it.category == cat.name) "ALL" else cat.name)
                                            }
                                        },
                                        color = if (selected) BengalEmerald else MaterialTheme.colorScheme.surface,
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(
                                            1.dp,
                                            if (selected) BengalEmerald else MaterialTheme.colorScheme.outlineVariant
                                        ),
                                        modifier = Modifier.testTag("sector_tile_${cat.name}")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                text = if (language == AppLanguage.BN) cat.labelBn else cat.labelEn,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                                                fontWeight = FontWeight.SemiBold,
                                                maxLines = 1
                                            )
                                            Surface(
                                                color = if (selected) Color.White.copy(alpha = 0.22f) else MaterialTheme.colorScheme.primaryContainer,
                                                shape = RoundedCornerShape(999.dp)
                                            ) {
                                                Text(
                                                    text = count.toString(),
                                                    fontFamily = JetBrainsMonoFamily,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = if (selected) Color.White else MaterialTheme.colorScheme.onPrimaryContainer,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                val filtered = state.data
                    .filter { job ->
                        val q = filter.query.trim().lowercase()
                        val matchesQuery = q.isEmpty() ||
                            job.titleEn.lowercase().contains(q) ||
                            job.titleBn.lowercase().contains(q) ||
                            job.companyNameEn.lowercase().contains(q) ||
                            job.companyNameBn.lowercase().contains(q) ||
                            job.thanaArea.lowercase().contains(q) ||
                            job.district.lowercase().contains(q) ||
                            job.requiredSkills.any { it.lowercase().contains(q) }

                        val matchesTab = when (filter.tab) {
                            "NEAR_ME" -> profile == null ||
                                job.district.equals(profile.district, ignoreCase = true) ||
                                job.thanaArea.equals(profile.thanaArea, ignoreCase = true)
                            "FRESHER" -> job.fresherFriendly || job.minExperienceMonths == 0
                            "PART_TIME" -> job.employmentType == "PART_TIME" || job.employmentType == "DAILY_SHIFT"
                            "REMOTE" -> job.workplaceType == "REMOTE_BD" || job.workplaceType == "REMOTE_GLOBAL"
                            "GOVT_BANK" -> job.sourceType == JobSourceType.GOVT_BANK_CIRCULAR.name || job.category == "GOVT_BANK"
                            else -> true
                        }
                        val matchesDivision = filter.division.isBlank() || job.division.equals(filter.division, ignoreCase = true)
                        val matchesDistrict = filter.district.isBlank() || job.district.equals(filter.district, ignoreCase = true)
                        val matchesThana = filter.thanaArea.isBlank() || job.thanaArea.equals(filter.thanaArea, ignoreCase = true)
                        val matchesCategory = filter.category == "ALL" || job.category == filter.category
                        val matchesWorkplace = filter.workplaceType == "ALL" || job.workplaceType == filter.workplaceType
                        val matchesSalary = filter.minSalaryBdt <= 0 || job.salaryMaxBdt >= filter.minSalaryBdt
                        val matchesHr = !filter.fastResponderOnly || job.hrResponseRatePercent >= 80

                        matchesQuery && matchesTab && matchesDivision && matchesDistrict &&
                            matchesThana && matchesCategory && matchesWorkplace && matchesSalary && matchesHr
                    }
                    .sortedByDescending { job ->
                        (if (job.featuredBoosted) 1000 else 0) + viewModel.calculateMatch(job, profile).totalScore
                    }

                val visibleJobs = filtered.take(filter.pageLimit)

                if (visibleJobs.isEmpty()) {
                    item {
                        KajKhujiEmptyState(
                            title = language.t("No matching jobs yet", "কোনো চাকরি পাওয়া যায়নি"),
                            subtitle = language.t(
                                "Try relaxing filters, switching tabs, or ask a Super Admin to publish official verified circulars.",
                                "ফিল্টার পরিবর্তন করে দেখুন অথবা নতুন ভেরিফাইড সার্কুলার প্রকাশিত হওয়ার জন্য অপেক্ষা করুন।"
                            ),
                            dataSaver = dataSaver,
                            actionLabel = language.t("Clear Filters", "ফিল্টার মুছুন"),
                            onAction = {
                                viewModel.updateFilter {
                                    it.copy(
                                        query = "",
                                        tab = "RECOMMENDED",
                                        division = "",
                                        district = "",
                                        thanaArea = "",
                                        category = "ALL",
                                        workplaceType = "ALL",
                                        minSalaryBdt = 0,
                                        fastResponderOnly = false
                                    )
                                }
                            }
                        )
                    }
                } else {
                    items(visibleJobs, key = { it.id }) { job ->
                        val breakdown = remember(job.id, profile) {
                            viewModel.calculateMatch(job, profile)
                        }
                        JobCard(
                            job = job,
                            matchScore = breakdown.totalScore,
                            alreadyApplied = job.id in appliedJobIds,
                            savedOffline = job.id in offlineIds,
                            language = language,
                            onClick = { selectedJob = job },
                            onToggleSaveOffline = { viewModel.toggleSaveJobOffline(job) }
                        )
                    }

                    // Data-Saver 20-Item Pagination Control
                    if (filtered.size > visibleJobs.size) {
                        item {
                            OutlinedButton(
                                onClick = {
                                    viewModel.updateFilter { it.copy(pageLimit = it.pageLimit + 20) }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("load_more_jobs_button")
                            ) {
                                Text(
                                    language.t(
                                        "Load 20 more (${filtered.size - visibleJobs.size} remaining)",
                                        "আরও ২০টি দেখুন (${filtered.size - visibleJobs.size} বাকি)"
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun JobCard(
    job: JobDoc,
    matchScore: Int,
    alreadyApplied: Boolean,
    savedOffline: Boolean,
    language: AppLanguage,
    onClick: () -> Unit,
    onToggleSaveOffline: () -> Unit
) {
    val isGovt = job.sourceType == JobSourceType.GOVT_BANK_CIRCULAR.name
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(
            width = if (job.featuredBoosted) 1.5.dp else 1.dp,
            color = if (job.featuredBoosted) TerracottaGold else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("job_card_${job.id}")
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
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        VerifiedEmployerShield(
                            verified = job.companyVerified,
                            language = language,
                            isGovtCircular = isGovt
                        )
                        if (job.featuredBoosted) {
                            Surface(
                                color = TerracottaGold.copy(alpha = 0.16f),
                                shape = RoundedCornerShape(999.dp)
                            ) {
                                Text(
                                    text = language.t("URGENT", "জরুরি"),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TerracottaGold,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = language.t(job.titleEn, job.titleBn.ifBlank { job.titleEn }),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = language.t(job.companyNameEn, job.companyNameBn.ifBlank { job.companyNameEn }),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                IconButton(
                    onClick = onToggleSaveOffline,
                    modifier = Modifier.testTag("save_offline_${job.id}")
                ) {
                    Icon(
                        imageVector = if (savedOffline) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                        contentDescription = language.t("Save offline", "অফলাইনে সংরক্ষণ করুন"),
                        tint = if (savedOffline) BengalEmerald else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Law 1 Exact Numeric Salary + Match Score
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                SalaryPill(
                    minAmount = job.salaryMinBdt,
                    maxAmount = job.salaryMaxBdt,
                    currency = job.currency,
                    period = job.salaryPeriod,
                    language = language
                )
                Surface(
                    color = if (matchScore >= 75) VerifiedGreen.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(999.dp)
                ) {
                    Text(
                        text = "$matchScore% ${language.t("Match", "ম্যাচ")}",
                        fontFamily = JetBrainsMonoFamily,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (matchScore >= 75) VerifiedGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            // Location + Workplace + HR Activity
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Filled.LocationOn,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "${job.thanaArea}, ${job.district} • ${job.workplaceType.replace("_", " ")}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.width(8.dp))
                HrResponseRatePill(ratePercent = job.hrResponseRatePercent, language = language)
            }

            if (alreadyApplied) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = null,
                        tint = VerifiedGreen,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = language.t("Applied • Live tracking active", "আবেদন করা হয়েছে • লাইভ ট্র্যাকিং চালু"),
                        style = MaterialTheme.typography.labelMedium,
                        color = VerifiedGreen,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun JobDetailView(
    job: JobDoc,
    profile: SeekerProfileDoc?,
    alreadyApplied: Boolean,
    savedOffline: Boolean,
    language: AppLanguage,
    viewModel: KajKhujiViewModel,
    onToggleSaveOffline: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val breakdown = remember(job.id, profile) { viewModel.calculateMatch(job, profile) }
    val isGovt = job.sourceType == JobSourceType.GOVT_BANK_CIRCULAR.name

    var showApplyDialog by remember { mutableStateOf(false) }
    var showScamDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Back & Action Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedButton(
                onClick = onBack,
                modifier = Modifier
                    .height(48.dp)
                    .testTag("job_detail_back")
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text(language.t("All Jobs", "সব চাকরি"))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                IconButton(onClick = onToggleSaveOffline) {
                    Icon(
                        imageVector = if (savedOffline) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                        contentDescription = language.t("Save offline", "অফলাইনে সংরক্ষণ"),
                        tint = if (savedOffline) BengalEmerald else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = { showScamDialog = true },
                    modifier = Modifier.testTag("report_scam_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.ReportProblem,
                        contentDescription = language.t("Report Scam / Demanding Money", "প্রতারণা রিপোর্ট করুন"),
                        tint = ScamCrimson
                    )
                }
            }
        }

        // Job Header Card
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
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    VerifiedEmployerShield(verified = job.companyVerified, language = language, isGovtCircular = isGovt)
                    HrResponseRatePill(ratePercent = job.hrResponseRatePercent, language = language)
                }
                Text(
                    text = language.t(job.titleEn, job.titleBn.ifBlank { job.titleEn }),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = language.t(job.companyNameEn, job.companyNameBn.ifBlank { job.companyNameEn }),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                SalaryPill(
                    minAmount = job.salaryMinBdt,
                    maxAmount = job.salaryMaxBdt,
                    currency = job.currency,
                    period = job.salaryPeriod,
                    language = language
                )
                Text(
                    text = "${job.thanaArea}, ${job.district}, ${job.division} • ${job.workplaceType.replace("_", " ")} • ${job.employmentType.replace("_", " ")} • ${language.t("Vacancies: ${job.vacancies}", "পদসংখ্যা: ${job.vacancies}")}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Official Govt / Bank Circular Metadata
        if (isGovt) {
            Surface(
                color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.55f),
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = language.t("Official Circular Details", "অফিশিয়াল সার্কুলার তথ্য"),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    if (job.circularReferenceNo.isNotBlank()) {
                        Text(
                            text = language.t("Reference: ${job.circularReferenceNo}", "স্মারক নম্বর: ${job.circularReferenceNo}"),
                            fontFamily = JetBrainsMonoFamily,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    if (job.ageLimit.isNotBlank()) {
                        Text(
                            text = language.t("Age Limit: ${job.ageLimit}", "বয়সসীমা: ${job.ageLimit}"),
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    Text(
                        text = language.t(
                            "Official Application Fee: ${formatBdtAmount(job.applicationFeeBdt)}",
                            "সরকারি আবেদন ফি: ${formatBdtAmount(job.applicationFeeBdt)}"
                        ),
                        style = MaterialTheme.typography.bodySmall
                    )
                    if (job.officialPortalUrl.isNotBlank()) {
                        Button(
                            onClick = { openOfficialUrl(context, job.officialPortalUrl) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.OpenInNew, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(language.t("Open Official Application Portal", "অফিশিয়াল আবেদন পোর্টাল খুলুন"))
                        }
                    }
                }
            }
        }

        // Transparent 100-Point Match Score Breakdown
        MatchScoreBreakdownCard(breakdown = breakdown, language = language)

        // Bilingual Description & Required Skills
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shape = MaterialTheme.shapes.medium,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = language.t("Role Overview & Requirements", "কাজের বিবরণ ও যোগ্যতা"),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = language.t(job.descriptionEn, job.descriptionBn.ifBlank { job.descriptionEn }),
                    style = MaterialTheme.typography.bodyLarge
                )
                if (job.requiredSkills.isNotEmpty()) {
                    HorizontalDivider()
                    Text(
                        text = language.t("Required Skills", "প্রয়োজনীয় দক্ষতা"),
                        style = MaterialTheme.typography.labelLarge
                    )
                    Text(
                        text = job.requiredSkills.joinToString("  •  "),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        // Primary 1-Tap Apply CTA
        if (!isGovt) {
            Button(
                onClick = {
                    if (job.screeningQuestions.isEmpty()) {
                        viewModel.applyToJob(job, emptyList()) { onBack() }
                    } else {
                        showApplyDialog = true
                    }
                },
                enabled = !alreadyApplied,
                colors = ButtonDefaults.buttonColors(containerColor = BengalEmerald),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("apply_job_button")
            ) {
                Icon(Icons.Filled.WorkOutline, null)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (alreadyApplied) {
                        language.t("Already Applied — Track in Applications", "আবেদন সম্পন্ন — অ্যাপ্লিকেশন ট্যাবে দেখুন")
                    } else {
                        language.t("1-Tap Apply with Privacy Shield", "প্রাইভেসি শিল্ডসহ ১-ট্যাপ আবেদন")
                    },
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Anti-Scam Safety Button
        OutlinedButton(
            onClick = { showScamDialog = true },
            colors = ButtonDefaults.outlinedButtonColors(contentColor = ScamCrimson),
            border = BorderStroke(1.dp, ScamCrimson.copy(alpha = 0.5f)),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            Icon(Icons.Filled.ReportProblem, null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(language.t("Report Scam / Demanding Money", "প্রতারণা বা টাকা দাবি রিপোর্ট করুন"))
        }

        Spacer(Modifier.height(16.dp))
    }

    // Screening Questions Apply Modal
    if (showApplyDialog) {
        val answers = remember(job.id) {
            mutableStateListOf<String>().apply { repeat(job.screeningQuestions.size) { add("") } }
        }
        AlertDialog(
            onDismissRequest = { showApplyDialog = false },
            title = { Text(language.t("Employer Screening Questions", "নিয়োগকর্তার সংক্ষিপ্ত প্রশ্ন")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    job.screeningQuestions.forEachIndexed { idx, question ->
                        OutlinedTextField(
                            value = answers.getOrElse(idx) { "" },
                            onValueChange = { if (idx < answers.size) answers[idx] = it },
                            label = { Text("${idx + 1}. $question") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showApplyDialog = false
                        viewModel.applyToJob(job, answers.toList()) { onBack() }
                    },
                    modifier = Modifier.testTag("confirm_apply_dialog_button")
                ) {
                    Text(language.t("Submit Application", "আবেদন জমা দিন"))
                }
            },
            dismissButton = {
                TextButton(onClick = { showApplyDialog = false }) {
                    Text(language.t("Cancel", "বাতিল"))
                }
            }
        )
    }

    // Emergency Scam Report Modal
    if (showScamDialog) {
        var selectedReason by remember { mutableStateOf("DEMANDING_MONEY") }
        var details by remember { mutableStateOf("") }
        val reasons = listOf(
            "DEMANDING_MONEY" to language.t("Demanding Fee / Security Money", "টাকা বা জামানত দাবি করছে"),
            "FAKE_SALARY" to language.t("Misleading Salary", "ভুল বেতন তথ্য"),
            "ANONYMOUS_FAKE_COMPANY" to language.t("Fake / Anonymous Company", "ভুয়া বা বেনামী কোম্পানি")
        )
        AlertDialog(
            onDismissRequest = { showScamDialog = false },
            title = { Text(language.t("Report Suspicious Circular", "সন্দেহজনক বিজ্ঞাপন রিপোর্ট করুন")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    reasons.forEach { (code, label) ->
                        FilterChip(
                            selected = selectedReason == code,
                            onClick = { selectedReason = code },
                            label = { Text(label) }
                        )
                    }
                    OutlinedTextField(
                        value = details,
                        onValueChange = { details = it },
                        label = { Text(language.t("Additional evidence or details", "অতিরিক্ত বিবরণ লিখুন")) },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showScamDialog = false
                        viewModel.reportScam(job, selectedReason, details)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ScamCrimson)
                ) {
                    Text(language.t("Send to Super Admin", "অ্যাডমিনের কাছে পাঠান"))
                }
            },
            dismissButton = {
                TextButton(onClick = { showScamDialog = false }) {
                    Text(language.t("Cancel", "বাতিল"))
                }
            }
        )
    }
}

private fun openOfficialUrl(context: Context, url: String) {
    runCatching {
        val safeUrl = if (url.startsWith("http://") || url.startsWith("https://")) url else "https://$url"
        CustomTabsIntent.Builder().build().launchUrl(context, Uri.parse(safeUrl))
    }
}
