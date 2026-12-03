package com.kajkhujibd.app.ui.network

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.WorkOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kajkhujibd.app.data.remote.CompanyDoc
import com.kajkhujibd.app.data.remote.NetworkConnectionDoc
import com.kajkhujibd.app.data.remote.PublicProfileDoc
import com.kajkhujibd.app.ui.components.HrResponseRatePill
import com.kajkhujibd.app.ui.components.KajKhujiEmptyState
import com.kajkhujibd.app.ui.components.VerifiedEmployerShield
import com.kajkhujibd.app.ui.theme.BengalEmerald
import com.kajkhujibd.app.ui.theme.DeepTealSlate
import com.kajkhujibd.app.ui.theme.JetBrainsMonoFamily
import com.kajkhujibd.app.ui.theme.TerracottaGold
import com.kajkhujibd.app.ui.theme.VerifiedGreen
import com.kajkhujibd.app.ui.theme.t
import com.kajkhujibd.app.viewmodel.KajKhujiViewModel
import com.kajkhujibd.app.viewmodel.UiState
import com.kajkhujibd.shared.i18n.AppLanguage

@Composable
fun ProfessionalNetworkScreen(
    language: AppLanguage,
    dataSaver: Boolean,
    viewModel: KajKhujiViewModel,
    onViewCompanyJobs: (companyName: String) -> Unit
) {
    val profilesState by viewModel.publicProfiles.collectAsStateWithLifecycle()
    val companiesState by viewModel.verifiedCompanies.collectAsStateWithLifecycle()
    val connectionsState by viewModel.myConnections.collectAsStateWithLifecycle()
    val jobsState by viewModel.publishedJobs.collectAsStateWithLifecycle()
    val badgesState by viewModel.skillBadges.collectAsStateWithLifecycle()

    val connections = (connectionsState as? UiState.Success)?.data ?: emptyList()
    val publishedJobs = (jobsState as? UiState.Success)?.data ?: emptyList()
    val earnedBadgesCount = ((badgesState as? UiState.Success)?.data ?: emptyList()).count { it.passed }

    val connectedIds = remember(connections) { connections.map { it.targetId }.toSet() }
    val peopleConnectedCount = remember(connections) { connections.count { it.targetType == "PERSON" } }
    val companiesFollowedCount = remember(connections) { connections.count { it.targetType == "COMPANY" } }

    var selectedTab by remember { mutableIntStateOf(0) } // 0 = People, 1 = Companies, 2 = My Network
    var searchQuery by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Executive Network KPI Strip
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                NetworkKpiTile(
                    value = peopleConnectedCount.toString(),
                    label = language.t("Connections", "সংযোগ"),
                    accent = BengalEmerald,
                    modifier = Modifier.weight(1f)
                )
                NetworkKpiTile(
                    value = companiesFollowedCount.toString(),
                    label = language.t("Companies", "কোম্পানি"),
                    accent = DeepTealSlate,
                    modifier = Modifier.weight(1f)
                )
                NetworkKpiTile(
                    value = earnedBadgesCount.toString(),
                    label = language.t("Skill Badges", "দক্ষতা ব্যাজ"),
                    accent = TerracottaGold,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Segmented Navigation: People | Companies | My Network
        item {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SegmentedButton(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    shape = SegmentedButtonDefaults.itemShape(index = 0, count = 3),
                    modifier = Modifier.testTag("network_tab_people")
                ) {
                    Text(language.t("People", "পেশাদার"), maxLines = 1)
                }
                SegmentedButton(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    shape = SegmentedButtonDefaults.itemShape(index = 1, count = 3),
                    modifier = Modifier.testTag("network_tab_companies")
                ) {
                    Text(language.t("Companies", "কোম্পানি"), maxLines = 1)
                }
                SegmentedButton(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    shape = SegmentedButtonDefaults.itemShape(index = 2, count = 3),
                    modifier = Modifier.testTag("network_tab_mine")
                ) {
                    Text(language.t("My Network", "আমার নেটওয়ার্ক"), maxLines = 1)
                }
            }
        }

        // Search Bar
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = {
                    Text(
                        language.t(
                            "Search professionals, skills, companies, or thana...",
                            "পেশাদার, দক্ষতা, কোম্পানি বা থানা খুঁজুন..."
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("network_search_input")
            )
        }

        when (selectedTab) {
            0 -> {
                when (val state = profilesState) {
                    is UiState.Loading -> {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 40.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator()
                            }
                        }
                    }
                    is UiState.Error -> {
                        item {
                            KajKhujiEmptyState(
                                title = language.t("Could not load directory", "ডিরেক্টরি লোড করা যায়নি"),
                                subtitle = state.message,
                                dataSaver = dataSaver
                            )
                        }
                    }
                    is UiState.Success -> {
                        val q = searchQuery.trim().lowercase()
                        val filtered = state.data.filter { person ->
                            q.isEmpty() ||
                                person.fullNameEn.lowercase().contains(q) ||
                                person.fullNameBn.lowercase().contains(q) ||
                                person.headlineEn.lowercase().contains(q) ||
                                person.currentCompany.lowercase().contains(q) ||
                                person.thanaArea.lowercase().contains(q) ||
                                person.district.lowercase().contains(q) ||
                                person.skills.any { it.lowercase().contains(q) }
                        }

                        if (filtered.isEmpty()) {
                            item {
                                KajKhujiEmptyState(
                                    title = language.t("No public profiles yet", "এখনো কোনো পাবলিক প্রোফাইল নেই"),
                                    subtitle = language.t(
                                        "Save your Career Profile to appear in Bangladesh's zero-PII professional network (phone & email always stay private).",
                                        "আপনার ক্যারিয়ার প্রোফাইল সংরক্ষণ করলে এখানে প্রদর্শিত হবে (ফোন ও ইমেইল সম্পূর্ণ গোপন থাকে)।"
                                    ),
                                    dataSaver = dataSaver
                                )
                            }
                        } else {
                            items(filtered, key = { it.userId.ifBlank { it.id } }) { person ->
                                val isSelf = person.userId == viewModel.currentUserId
                                val isConnected = person.userId in connectedIds
                                PersonDirectoryCard(
                                    person = person,
                                    isSelf = isSelf,
                                    isConnected = isConnected,
                                    language = language,
                                    onToggleConnect = {
                                        viewModel.toggleConnectPerson(person, isConnected)
                                    },
                                    onEndorse = {
                                        viewModel.endorsePeer(person)
                                    }
                                )
                            }
                        }
                    }
                }
            }

            1 -> {
                when (val state = companiesState) {
                    is UiState.Loading -> {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 40.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator()
                            }
                        }
                    }
                    is UiState.Error -> {
                        item {
                            KajKhujiEmptyState(
                                title = language.t("Could not load verified companies", "ভেরিফাইড কোম্পানি লোড হয়নি"),
                                subtitle = state.message,
                                dataSaver = dataSaver
                            )
                        }
                    }
                    is UiState.Success -> {
                        val q = searchQuery.trim().lowercase()
                        val filtered = state.data.filter { c ->
                            q.isEmpty() ||
                                c.companyNameEn.lowercase().contains(q) ||
                                c.companyNameBn.lowercase().contains(q) ||
                                c.industry.lowercase().contains(q) ||
                                c.thanaArea.lowercase().contains(q) ||
                                c.district.lowercase().contains(q)
                        }
                        if (filtered.isEmpty()) {
                            item {
                                KajKhujiEmptyState(
                                    title = language.t("No verified companies found", "কোনো ভেরিফাইড কোম্পানি পাওয়া যায়নি"),
                                    subtitle = language.t(
                                        "Only Trade License / e-TIN verified employers appear in the KajKhuji Company Directory.",
                                        "শুধুমাত্র ট্রেড লাইসেন্স / ই-টিন যাচাইকৃত কোম্পানিগুলো এই ডিরেক্টরিতে যুক্ত হয়।"
                                    ),
                                    dataSaver = dataSaver
                                )
                            }
                        } else {
                            items(filtered, key = { it.id }) { company ->
                                val openCount = remember(publishedJobs, company.id) {
                                    publishedJobs.count { it.companyId == company.id }
                                }
                                val isFollowing = company.id in connectedIds
                                VerifiedCompanyDirectoryCard(
                                    company = company,
                                    openJobCount = openCount,
                                    isFollowing = isFollowing,
                                    language = language,
                                    onToggleFollow = {
                                        viewModel.toggleFollowCompany(company, isFollowing)
                                    },
                                    onViewOpenJobs = {
                                        onViewCompanyJobs(company.companyNameEn)
                                    }
                                )
                            }
                        }
                    }
                }
            }

            else -> {
                val q = searchQuery.trim().lowercase()
                val filteredConnections = connections.filter { conn ->
                    q.isEmpty() ||
                        conn.targetName.lowercase().contains(q) ||
                        conn.targetSubtitle.lowercase().contains(q) ||
                        conn.targetLocation.lowercase().contains(q)
                }
                if (filteredConnections.isEmpty()) {
                    item {
                        KajKhujiEmptyState(
                            title = language.t("Your professional network is empty", "আপনার নেটওয়ার্ক এখনো খালি"),
                            subtitle = language.t(
                                "Connect with Bangladesh professionals or follow Verified Employers to stay ahead of new circulars.",
                                "পেশাদারদের সাথে সংযুক্ত হোন এবং ভেরিফাইড কোম্পানিগুলো ফলো করুন।"
                            ),
                            dataSaver = dataSaver,
                            actionLabel = language.t("Discover Companies", "কোম্পানি খুঁজুন"),
                            onAction = { selectedTab = 1 }
                        )
                    }
                } else {
                    items(filteredConnections, key = { it.id.ifBlank { it.targetId } }) { conn ->
                        MyConnectionCard(
                            connection = conn,
                            language = language,
                            onRemove = {
                                if (conn.targetType == "COMPANY") {
                                    viewModel.toggleFollowCompany(
                                        CompanyDoc(id = conn.targetId, companyNameEn = conn.targetName),
                                        currentlyFollowing = true
                                    )
                                } else {
                                    viewModel.toggleConnectPerson(
                                        PublicProfileDoc(userId = conn.targetId, fullNameEn = conn.targetName),
                                        currentlyConnected = true
                                    )
                                }
                            },
                            onViewJobsIfCompany = if (conn.targetType == "COMPANY") {
                                { onViewCompanyJobs(conn.targetName) }
                            } else null
                        )
                    }
                }
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun NetworkKpiTile(
    value: String,
    label: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = value,
                fontFamily = JetBrainsMonoFamily,
                style = MaterialTheme.typography.headlineSmall,
                color = accent,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PersonDirectoryCard(
    person: PublicProfileDoc,
    isSelf: Boolean,
    isConnected: Boolean,
    language: AppLanguage,
    onToggleConnect: () -> Unit,
    onEndorse: () -> Unit
) {
    val displayName = language.t(person.fullNameEn, person.fullNameBn.ifBlank { person.fullNameEn })
    val headline = language.t(person.headlineEn, person.headlineBn.ifBlank { person.headlineEn })
    val initials = remember(person.fullNameEn) {
        person.fullNameEn.split(" ")
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercase() }
            .ifBlank { "KK" }
    }

    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("person_card_${person.userId}")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.Top
            ) {
                // Avatar with LinkedIn-style #OpenToWork ring
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .border(
                            width = if (person.openToWork) 2.5.dp else 1.dp,
                            color = if (person.openToWork) VerifiedGreen else MaterialTheme.colorScheme.outlineVariant,
                            shape = CircleShape
                        )
                        .padding(3.dp)
                        .clip(CircleShape)
                        .background(BengalEmerald.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = initials,
                        style = MaterialTheme.typography.titleMedium,
                        color = BengalEmerald,
                        fontWeight = FontWeight.Bold
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = displayName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (person.verifiedMember) {
                            Icon(
                                imageVector = Icons.Filled.Verified,
                                contentDescription = null,
                                tint = VerifiedGreen,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        if (isSelf) {
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = RoundedCornerShape(999.dp)
                            ) {
                                Text(
                                    text = language.t("You", "আপনি"),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }

                    if (headline.isNotBlank()) {
                        Text(
                            text = headline,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.LocationOn,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = buildString {
                                append("${person.thanaArea}, ${person.district}")
                                if (person.currentCompany.isNotBlank()) {
                                    append(" • ${person.currentCompany}")
                                }
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    if (person.openToWork) {
                        Surface(
                            color = VerifiedGreen.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(999.dp)
                        ) {
                            Text(
                                text = language.t("#OpenToWork • Privacy Protected", "#OpenToWork • প্রাইভেসি সুরক্ষিত"),
                                style = MaterialTheme.typography.labelSmall,
                                color = VerifiedGreen,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
            }

            if (person.badgeTitles.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    person.badgeTitles.take(4).forEach { badgeTitle ->
                        Surface(
                            color = TerracottaGold.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "★ $badgeTitle",
                                style = MaterialTheme.typography.labelSmall,
                                color = TerracottaGold,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            if (person.skills.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    person.skills.take(5).forEach { skill ->
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = skill,
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            if (!isSelf) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (isConnected) {
                        OutlinedButton(
                            onClick = onToggleConnect,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("connect_person_${person.userId}")
                        ) {
                            Icon(Icons.Filled.Check, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(language.t("Connected", "সংযুক্ত"))
                        }
                    } else {
                        Button(
                            onClick = onToggleConnect,
                            colors = ButtonDefaults.buttonColors(containerColor = BengalEmerald),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("connect_person_${person.userId}")
                        ) {
                            Icon(Icons.Filled.PersonAdd, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(language.t("Connect", "যুক্ত হোন"))
                        }
                    }

                    OutlinedButton(
                        onClick = onEndorse,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("endorse_person_${person.userId}")
                    ) {
                        Icon(Icons.Filled.ThumbUp, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(language.t("Endorse (${person.endorsementCount})", "সমর্থন (${person.endorsementCount})"))
                    }
                }
            }
        }
    }
}

@Composable
private fun VerifiedCompanyDirectoryCard(
    company: CompanyDoc,
    openJobCount: Int,
    isFollowing: Boolean,
    language: AppLanguage,
    onToggleFollow: () -> Unit,
    onViewOpenJobs: () -> Unit
) {
    val name = language.t(company.companyNameEn, company.companyNameBn.ifBlank { company.companyNameEn })
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("company_card_${company.id}")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.Top
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.size(50.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.Business,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${company.industry} • ${company.companySize} • ${company.thanaArea}, ${company.district}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        VerifiedEmployerShield(verified = true, language = language)
                        HrResponseRatePill(ratePercent = company.hrResponseRatePercent, language = language)
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (isFollowing) {
                    OutlinedButton(
                        onClick = onToggleFollow,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("follow_company_${company.id}")
                    ) {
                        Icon(Icons.Filled.Check, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(language.t("Following", "ফলো করা হয়েছে"))
                    }
                } else {
                    Button(
                        onClick = onToggleFollow,
                        colors = ButtonDefaults.buttonColors(containerColor = BengalEmerald),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("follow_company_${company.id}")
                    ) {
                        Text(language.t("+ Follow", "+ ফলো করুন"))
                    }
                }

                OutlinedButton(
                    onClick = onViewOpenJobs,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("company_open_jobs_${company.id}")
                ) {
                    Icon(Icons.Filled.WorkOutline, null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = language.t("Jobs ($openJobCount)", "চাকরি ($openJobCount)"),
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun MyConnectionCard(
    connection: NetworkConnectionDoc,
    language: AppLanguage,
    onRemove: () -> Unit,
    onViewJobsIfCompany: (() -> Unit)?
) {
    val isCompany = connection.targetType == "COMPANY"
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = connection.targetName,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Surface(
                        color = if (isCompany) DeepTealSlate.copy(alpha = 0.14f) else BengalEmerald.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(999.dp)
                    ) {
                        Text(
                            text = if (isCompany) language.t("Company", "কোম্পানি") else language.t("Peer", "সংযোগ"),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isCompany) DeepTealSlate else BengalEmerald,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
                if (connection.targetSubtitle.isNotBlank()) {
                    Text(
                        text = connection.targetSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (connection.targetLocation.isNotBlank()) {
                    Text(
                        text = connection.targetLocation,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                if (onViewJobsIfCompany != null) {
                    OutlinedButton(
                        onClick = onViewJobsIfCompany,
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text(language.t("Jobs", "চাকরি"))
                    }
                }
                OutlinedButton(
                    onClick = onRemove,
                    modifier = Modifier.height(48.dp)
                ) {
                    Text(if (isCompany) language.t("Unfollow", "আনফলো") else language.t("Remove", "সরান"))
                }
            }
        }
    }
}
