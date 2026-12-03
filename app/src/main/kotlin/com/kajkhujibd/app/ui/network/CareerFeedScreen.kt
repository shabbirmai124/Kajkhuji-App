package com.kajkhujibd.app.ui.network

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.BusinessCenter
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Create
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.QuestionAnswer
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.outlined.ThumbUp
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kajkhujibd.app.data.remote.CareerPostDoc
import com.kajkhujibd.app.data.remote.PostCommentDoc
import com.kajkhujibd.app.ui.components.HorizontalChipBar
import com.kajkhujibd.app.ui.components.KajKhujiEmptyState
import com.kajkhujibd.app.ui.theme.BengalEmerald
import com.kajkhujibd.app.ui.theme.BengalEmeraldDark
import com.kajkhujibd.app.ui.theme.DeepTealSlate
import com.kajkhujibd.app.ui.theme.JetBrainsMonoFamily
import com.kajkhujibd.app.ui.theme.ShieldLockBlue
import com.kajkhujibd.app.ui.theme.TerracottaGold
import com.kajkhujibd.app.ui.theme.VerifiedGreen
import com.kajkhujibd.app.ui.theme.t
import com.kajkhujibd.app.viewmodel.KajKhujiViewModel
import com.kajkhujibd.app.viewmodel.UiState
import com.kajkhujibd.shared.i18n.AppLanguage
import java.text.SimpleDateFormat
import java.util.Locale

private val POST_TYPE_FILTERS = listOf(
    "ALL" to ("All Updates" to "সব পোস্ট"),
    "HIRING" to ("Hiring Now" to "নিয়োগ চলছে"),
    "CAREER_TIP" to ("Career Tips" to "ক্যারিয়ার টিপস"),
    "INTERVIEW_PREP" to ("Interview Prep" to "ইন্টারভিউ প্রস্তুতি"),
    "ACHIEVEMENT" to ("Milestones" to "অর্জন"),
    "MARKET_INSIGHT" to ("BD Salary Trends" to "বেতন ও বাজার বিশ্লেষণ")
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CareerFeedScreen(
    language: AppLanguage,
    dataSaver: Boolean,
    viewModel: KajKhujiViewModel,
    onExploreJobs: () -> Unit = {},
    onOpenLinkedJob: (String) -> Unit = {}
) {
    val postsState by viewModel.careerPosts.collectAsStateWithLifecycle()
    val profileState by viewModel.seekerProfile.collectAsStateWithLifecycle()
    val connectionsState by viewModel.myConnections.collectAsStateWithLifecycle()
    val jobsState by viewModel.publishedJobs.collectAsStateWithLifecycle()

    val myProfile = (profileState as? UiState.Success)?.data
    val connectionCount = ((connectionsState as? UiState.Success)?.data ?: emptyList()).size
    val liveJobCount = ((jobsState as? UiState.Success)?.data ?: emptyList()).size

    var selectedTypeFilter by remember { mutableStateOf("ALL") }
    var showComposer by remember { mutableStateOf(false) }
    var composerInitialType by remember { mutableStateOf("CAREER_TIP") }
    var activeCommentsPost by remember { mutableStateOf<CareerPostDoc?>(null) }
    var postPendingDelete by remember { mutableStateOf<CareerPostDoc?>(null) }

    val displayName = myProfile?.fullNameEn?.ifBlank { null } ?: language.t("KajKhuji Member", "কাজখুঁজি সদস্য")
    val initials = remember(displayName) {
        displayName.split(" ")
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercase() }
            .ifBlank { "KK" }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // LinkedIn x BDJobs Executive Pulse Strip
        item {
            Surface(
                shape = MaterialTheme.shapes.large,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(Color(0xFF064B38), BengalEmerald, DeepTealSlate)
                            )
                        )
                        .padding(16.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = language.t(
                                        "Bangladesh Career Pulse",
                                        "বাংলাদেশ ক্যারিয়ার ফিড"
                                    ),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = language.t(
                                        "Verified hiring updates, salary benchmarks & peer insights",
                                        "ভেরিফাইড নিয়োগ আপডেট, বেতন বিশ্লেষণ ও পেশাদার নেটওয়ার্ক"
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.88f)
                                )
                            }
                            Surface(
                                onClick = onExploreJobs,
                                color = Color.White.copy(alpha = 0.18f),
                                shape = RoundedCornerShape(999.dp),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("feed_live_jobs_pill")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "$liveJobCount ${language.t("Live Jobs", "লাইভ চাকরি")}",
                                        fontFamily = JetBrainsMonoFamily,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text(
                                text = language.t(
                                    "Network: $connectionCount connections",
                                    "নেটওয়ার্ক: $connectionCount সংযোগ"
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFD2F7E8)
                            )
                            Text(
                                text = "•",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.6f)
                            )
                            Text(
                                text = language.t("Zero-Spam Verified Feed", "ভেরিফাইড ও স্প্যামমুক্ত"),
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFFFD8A8)
                            )
                        }
                    }
                }
            }
        }

        // LinkedIn-style "Start a Post" Composer Card
        item {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = MaterialTheme.shapes.large,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(BengalEmerald),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = initials,
                                color = Color.White,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Surface(
                            onClick = {
                                composerInitialType = "CAREER_TIP"
                                showComposer = true
                            },
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                            shape = RoundedCornerShape(999.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("start_career_post_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Create,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = language.t(
                                        "Share a hiring update, interview tip, or milestone...",
                                        "নিয়োগ আপডেট, ক্যারিয়ার টিপস বা অর্জন শেয়ার করুন..."
                                    ),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        QuickPostActionChip(
                            icon = Icons.Filled.BusinessCenter,
                            label = language.t("Hiring", "নিয়োগ"),
                            tint = BengalEmerald,
                            onClick = {
                                composerInitialType = "HIRING"
                                showComposer = true
                            }
                        )
                        QuickPostActionChip(
                            icon = Icons.Filled.Lightbulb,
                            label = language.t("Tip", "টিপস"),
                            tint = TerracottaGold,
                            onClick = {
                                composerInitialType = "CAREER_TIP"
                                showComposer = true
                            }
                        )
                        QuickPostActionChip(
                            icon = Icons.Filled.QuestionAnswer,
                            label = language.t("Interview", "ইন্টারভিউ"),
                            tint = ShieldLockBlue,
                            onClick = {
                                composerInitialType = "INTERVIEW_PREP"
                                showComposer = true
                            }
                        )
                        QuickPostActionChip(
                            icon = Icons.Filled.EmojiEvents,
                            label = language.t("Milestone", "অর্জন"),
                            tint = VerifiedGreen,
                            onClick = {
                                composerInitialType = "ACHIEVEMENT"
                                showComposer = true
                            }
                        )
                    }
                }
            }
        }

        // Category Filter Chip Strip
        item {
            HorizontalChipBar(
                items = POST_TYPE_FILTERS.map { (key, labels) ->
                    key to language.t(labels.first, labels.second)
                },
                selectedKey = selectedTypeFilter,
                onSelected = { selectedTypeFilter = it }
            )
        }

        // Live Career Feed Stream
        when (val state = postsState) {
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
                        title = language.t("Could not load career feed", "ক্যারিয়ার ফিড লোড করা যায়নি"),
                        subtitle = state.message,
                        dataSaver = dataSaver
                    )
                }
            }
            is UiState.Success -> {
                val filteredPosts = state.data.filter { post ->
                    selectedTypeFilter == "ALL" || post.postType.equals(selectedTypeFilter, ignoreCase = true)
                }

                if (filteredPosts.isEmpty()) {
                    item {
                        KajKhujiEmptyState(
                            title = language.t("Be the first to share a career insight", "প্রথম ক্যারিয়ার পোস্টটি শেয়ার করুন"),
                            subtitle = language.t(
                                "Post Bangladesh interview experiences, salary trends, or verified hiring announcements for the KajKhuji community.",
                                "বাংলাদেশের চাকরির ইন্টারভিউ অভিজ্ঞতা, বেতন ধারণা বা ভেরিফাইড নিয়োগের খবর সবার সাথে শেয়ার করুন।"
                            ),
                            dataSaver = dataSaver,
                            actionLabel = language.t("Write a Post", "নতুন পোস্ট লিখুন"),
                            onAction = {
                                composerInitialType = "CAREER_TIP"
                                showComposer = true
                            }
                        )
                    }
                } else {
                    items(filteredPosts, key = { it.id }) { post ->
                        CareerPostCard(
                            post = post,
                            currentUserId = viewModel.currentUserId,
                            canDelete = post.authorUserId == viewModel.currentUserId || viewModel.isAdmin,
                            language = language,
                            onToggleLike = { viewModel.toggleLikePost(post) },
                            onOpenComments = { activeCommentsPost = post },
                            onDeletePost = { postPendingDelete = post },
                            onExploreJobs = {
                                if (post.linkedJobId.isNotBlank()) {
                                    onOpenLinkedJob(post.linkedJobId)
                                } else {
                                    onExploreJobs()
                                }
                            }
                        )
                    }
                }
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }

    // Bilingual Post Composer Modal
    if (showComposer) {
        CareerPostComposerDialog(
            initialType = composerInitialType,
            language = language,
            onDismiss = { showComposer = false },
            onPublish = { type, bodyEn, bodyBn, tags ->
                viewModel.publishCareerPost(
                    postType = type,
                    bodyEn = bodyEn,
                    bodyBn = bodyBn,
                    tagsCsv = tags
                ) {
                    showComposer = false
                }
            }
        )
    }

    // Live Post Comments Modal
    if (activeCommentsPost != null) {
        PostCommentsDialog(
            post = activeCommentsPost!!,
            language = language,
            viewModel = viewModel,
            onDismiss = { activeCommentsPost = null }
        )
    }

    // Delete Post Confirmation Dialog
    if (postPendingDelete != null) {
        val target = postPendingDelete!!
        AlertDialog(
            onDismissRequest = { postPendingDelete = null },
            title = { Text(language.t("Delete Career Post?", "পোস্টটি মুছে ফেলবেন?")) },
            text = {
                Text(
                    language.t(
                        "This post will be permanently removed from the KajKhuji Career Feed.",
                        "এই পোস্টটি কাজখুঁজি ক্যারিয়ার ফিড থেকে স্থায়ীভাবে মুছে ফেলা হবে।"
                    )
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteCareerPost(target.id)
                        postPendingDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text(language.t("Delete", "মুছে ফেলুন"))
                }
            },
            dismissButton = {
                TextButton(onClick = { postPendingDelete = null }) {
                    Text(language.t("Cancel", "বাতিল"))
                }
            }
        )
    }
}

@Composable
private fun QuickPostActionChip(
    icon: ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        color = Color.Transparent,
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.height(48.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = tint,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CareerPostCard(
    post: CareerPostDoc,
    currentUserId: String,
    canDelete: Boolean,
    language: AppLanguage,
    onToggleLike: () -> Unit,
    onOpenComments: () -> Unit,
    onDeletePost: () -> Unit,
    onExploreJobs: () -> Unit
) {
    val isLiked = currentUserId in post.likedByUserIds
    val initials = remember(post.authorName) {
        post.authorName.split(" ")
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercase() }
            .ifBlank { "KK" }
    }
    val dateLabel = remember(post.createdAt) {
        post.createdAt?.toDate()?.let {
            SimpleDateFormat("dd MMM • HH:mm", Locale.US).format(it)
        } ?: language.t("Just now", "এইমাত্র")
    }
    val (typeLabel, typeColor) = when (post.postType.uppercase()) {
        "HIRING" -> language.t("Hiring Now", "নিয়োগ চলছে") to BengalEmerald
        "INTERVIEW_PREP" -> language.t("Interview Prep", "ইন্টারভিউ প্রস্তুতি") to ShieldLockBlue
        "ACHIEVEMENT" -> language.t("Milestone", "অর্জন") to VerifiedGreen
        "MARKET_INSIGHT" -> language.t("Market Insight", "বাজার বিশ্লেষণ") to DeepTealSlate
        else -> language.t("Career Tip", "ক্যারিয়ার টিপস") to TerracottaGold
    }

    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("career_post_${post.id}")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Author Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(typeColor.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = initials,
                        color = typeColor,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = post.authorName.ifBlank { "KajKhuji Member" },
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (post.authorVerified) {
                            Icon(
                                imageVector = Icons.Filled.Verified,
                                contentDescription = language.t("Verified member", "ভেরিফাইড সদস্য"),
                                tint = VerifiedGreen,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                    if (post.authorHeadline.isNotBlank()) {
                        Text(
                            text = post.authorHeadline,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = "$dateLabel • ${post.authorRole.replace("_", " ")}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        color = typeColor.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(999.dp)
                    ) {
                        Text(
                            text = typeLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = typeColor,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    if (canDelete) {
                        IconButton(
                            onClick = onDeletePost,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("delete_post_${post.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.DeleteOutline,
                                contentDescription = language.t("Delete post", "পোস্ট মুছুন"),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            // Bilingual Body Copy
            Text(
                text = language.t(post.bodyEn, post.bodyBn.ifBlank { post.bodyEn }),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )

            // Hashtag Pills
            if (post.tags.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    post.tags.take(6).forEach { tag ->
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "#${tag.removePrefix("#")}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            // Hiring Post CTA Banner
            if (post.postType.equals("HIRING", ignoreCase = true) || post.linkedJobId.isNotBlank()) {
                Surface(
                    onClick = onExploreJobs,
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.TrendingUp,
                                contentDescription = null,
                                tint = BengalEmerald,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = language.t(
                                    "Explore Verified Roles with Exact BDT Salary",
                                    "নিশ্চিত বেতনসহ ভেরিফাইড চাকরিগুলো দেখুন"
                                ),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))

            // LinkedIn-style Engagement Bar (Like + Comment)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    onClick = onToggleLike,
                    color = if (isLiked) BengalEmerald.copy(alpha = 0.12f) else Color.Transparent,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("like_post_${post.id}")
                ) {
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (isLiked) Icons.Filled.ThumbUp else Icons.Outlined.ThumbUp,
                            contentDescription = language.t("Like post", "পোস্টে লাইক দিন"),
                            tint = if (isLiked) BengalEmerald else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "${language.t("Helpful", "সহায়ক")} (${post.likedByUserIds.size})",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (isLiked) BengalEmerald else MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = if (isLiked) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                }

                Surface(
                    onClick = onOpenComments,
                    color = Color.Transparent,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("comment_post_${post.id}")
                ) {
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ChatBubbleOutline,
                            contentDescription = language.t("Comments", "মন্তব্য"),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "${language.t("Comment", "মন্তব্য")} (${post.commentCount})",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CareerPostComposerDialog(
    initialType: String,
    language: AppLanguage,
    onDismiss: () -> Unit,
    onPublish: (type: String, bodyEn: String, bodyBn: String, tagsCsv: String) -> Unit
) {
    var postType by remember(initialType) { mutableStateOf(initialType) }
    var bodyEn by remember { mutableStateOf("") }
    var bodyBn by remember { mutableStateOf("") }
    var tagsCsv by remember { mutableStateOf("BangladeshCareers, KajKhuji") }

    val types = POST_TYPE_FILTERS.filter { it.first != "ALL" }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = language.t("Publish Career Update", "ক্যারিয়ার পোস্ট প্রকাশ করুন"),
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = language.t("Topic Category", "পোস্টের ধরন"),
                    style = MaterialTheme.typography.labelLarge
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    types.forEach { (key, labels) ->
                        FilterChip(
                            selected = postType == key,
                            onClick = { postType = key },
                            label = { Text(language.t(labels.first, labels.second)) }
                        )
                    }
                }
                OutlinedTextField(
                    value = bodyEn,
                    onValueChange = { bodyEn = it },
                    label = { Text(language.t("Post Content (English)", "পোস্টের বিবরণ (ইংরেজি)")) },
                    minLines = 3,
                    maxLines = 6,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("composer_body_en_input")
                )
                OutlinedTextField(
                    value = bodyBn,
                    onValueChange = { bodyBn = it },
                    label = { Text(language.t("Bangla Version (Optional)", "বাংলা বিবরণ (ঐচ্ছিক)")) },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = tagsCsv,
                    onValueChange = { tagsCsv = it },
                    label = { Text(language.t("Hashtags (comma separated)", "হ্যাশট্যাগ (কমা দিয়ে)")) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (bodyEn.trim().length >= 5) {
                        onPublish(postType, bodyEn.trim(), bodyBn.trim(), tagsCsv)
                    }
                },
                enabled = bodyEn.trim().length >= 5,
                colors = ButtonDefaults.buttonColors(containerColor = BengalEmerald),
                modifier = Modifier.testTag("publish_career_post_confirm")
            ) {
                Text(language.t("Publish Live", "প্রকাশ করুন"))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(language.t("Cancel", "বাতিল"))
            }
        }
    )
}

@Composable
private fun PostCommentsDialog(
    post: CareerPostDoc,
    language: AppLanguage,
    viewModel: KajKhujiViewModel,
    onDismiss: () -> Unit
) {
    val commentsFlow = remember(post.id) { viewModel.observePostComments(post.id) }
    val comments by commentsFlow.collectAsStateWithLifecycle(initialValue = emptyList())
    var commentDraft by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = language.t("Discussion (${comments.size})", "আলোচনা (${comments.size})"),
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (comments.isEmpty()) {
                    Text(
                        text = language.t(
                            "No comments yet. Share a constructive perspective below!",
                            "এখনো কোনো মন্তব্য নেই। আপনার মতামত লিখুন!"
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 260.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(comments, key = { it.id }) { comment ->
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = comment.authorName,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                    if (comment.authorHeadline.isNotBlank()) {
                                        Text(
                                            text = comment.authorHeadline,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Text(
                                        text = comment.text,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    OutlinedTextField(
                        value = commentDraft,
                        onValueChange = { commentDraft = it },
                        placeholder = { Text(language.t("Write a comment...", "মন্তব্য লিখুন...")) },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("comment_input")
                    )
                    IconButton(
                        onClick = {
                            if (commentDraft.isNotBlank()) {
                                val textToSend = commentDraft
                                commentDraft = ""
                                viewModel.addPostComment(post, textToSend)
                            }
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("send_comment_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = language.t("Send comment", "মন্তব্য পাঠান"),
                            tint = BengalEmerald
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(language.t("Close", "বন্ধ করুন"))
            }
        }
    )
}
