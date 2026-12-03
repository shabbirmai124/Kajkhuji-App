package com.kajkhujibd.app.ui.chat

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.EnhancedEncryption
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kajkhujibd.app.data.remote.ApplicationDoc
import com.kajkhujibd.app.security.E2eeCryptoManager
import com.kajkhujibd.app.security.SecureScreenEffect
import com.kajkhujibd.app.ui.theme.BengalEmerald
import com.kajkhujibd.app.ui.theme.JetBrainsMonoFamily
import com.kajkhujibd.app.ui.theme.ShieldLockBlue
import com.kajkhujibd.app.ui.theme.t
import com.kajkhujibd.app.viewmodel.KajKhujiViewModel
import com.kajkhujibd.shared.i18n.AppLanguage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun E2eeChatScreen(
    application: ApplicationDoc,
    language: AppLanguage,
    viewModel: KajKhujiViewModel,
    onBack: () -> Unit
) {
    // Enforce FLAG_SECURE & tapjacking protection while viewing E2EE messages
    SecureScreenEffect(enabled = true)
    BackHandler(onBack = onBack)

    val messagesFlow = remember(application.id) { viewModel.observeEncryptedMessages(application) }
    val messages by messagesFlow.collectAsStateWithLifecycle(initialValue = emptyList())
    val prefs by viewModel.prefs.collectAsStateWithLifecycle()

    var draft by remember { mutableStateOf("") }
    var sending by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()
    val timeFormatter = remember { SimpleDateFormat("hh:mm a", Locale.getDefault()) }

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    val peerTitle = if (application.seekerUserId == viewModel.currentUserId) {
        language.t(application.companyNameEn, application.companyNameBn.ifBlank { application.companyNameEn })
    } else {
        language.t(application.candidateNameEn, application.candidateNameBn.ifBlank { application.candidateNameEn })
    }
    val jobTitle = language.t(application.jobTitleEn, application.jobTitleBn.ifBlank { application.jobTitleEn })
    val fingerprint = remember(prefs.e2eePublicKeyBase64) {
        E2eeCryptoManager.fingerprintHex(prefs.e2eePublicKeyBase64)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("e2ee_chat_back")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = language.t("Back", "ফিরে যান")
                        )
                    }
                },
                title = {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = peerTitle,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                            Spacer(Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.Filled.Lock,
                                contentDescription = "E2EE",
                                tint = BengalEmerald,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Text(
                            text = jobTitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                }
            )
        },
        bottomBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 4.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .imePadding()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = draft,
                        onValueChange = { draft = it },
                        placeholder = {
                            Text(
                                language.t(
                                    "Write an E2EE encrypted message...",
                                    "এনক্রিপ্টেড মেসেজ লিখুন..."
                                )
                            )
                        },
                        maxLines = 3,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("e2ee_message_input")
                    )
                    FilledIconButton(
                        onClick = {
                            val text = draft.trim()
                            if (text.isNotBlank() && !sending) {
                                sending = true
                                viewModel.sendE2eeMessage(application, text) { success ->
                                    if (success) draft = ""
                                    sending = false
                                }
                            }
                        },
                        enabled = draft.isNotBlank() && application.contactUnlocked && !sending,
                        modifier = Modifier
                            .size(50.dp)
                            .testTag("e2ee_send_button")
                    ) {
                        if (sending) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Send,
                                contentDescription = language.t("Send encrypted message", "এনক্রিপ্টেড মেসেজ পাঠান")
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            // Cryptographic Verification Strip
            Surface(
                color = ShieldLockBlue.copy(alpha = 0.12f),
                border = BorderStroke(1.dp, ShieldLockBlue.copy(alpha = 0.3f)),
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 8.dp)
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.EnhancedEncryption,
                        contentDescription = null,
                        tint = ShieldLockBlue,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = language.t(
                                "End-to-End Encrypted (ECDH P-256 + AES-256-GCM)",
                                "এন্ড-টু-এন্ড এনক্রিপ্টেড (ECDH P-256 + AES-256-GCM)"
                            ),
                            style = MaterialTheme.typography.labelMedium,
                            color = ShieldLockBlue,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = language.t(
                                "Key Fingerprint: $fingerprint • Screenshots blocked • Zero server plaintext",
                                "কী ফিঙ্গারপ্রিন্ট: $fingerprint • স্ক্রিনশট ব্লক করা আছে"
                            ),
                            fontFamily = JetBrainsMonoFamily,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            if (!application.contactUnlocked) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = language.t(
                            "Messaging unlocks automatically once this application is Shortlisted.",
                            "আবেদনটি শর্টলিস্ট হলেই নিরাপদ মেসেজিং স্বয়ংক্রিয়ভাবে আনলক হবে।"
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 14.dp),
                    contentPadding = PaddingValues(vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (messages.isEmpty()) {
                        item {
                            Surface(
                                color = MaterialTheme.colorScheme.surface,
                                shape = MaterialTheme.shapes.medium,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.VerifiedUser,
                                        contentDescription = null,
                                        tint = BengalEmerald
                                    )
                                    Spacer(Modifier.width(10.dp))
                                    Text(
                                        text = language.t(
                                            "Start your private interview conversation. Every message is encrypted on-device before leaving your phone.",
                                            "নিরাপদ ইন্টারভিউ কথোপকথন শুরু করুন। প্রতিটি মেসেজ আপনার ডিভাইসে এনক্রিপ্ট হয়ে যায়।"
                                        ),
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }
                        }
                    }

                    items(messages, key = { it.id }) { msg ->
                        val isMine = msg.senderUserId == viewModel.currentUserId
                        val decryptedText = remember(msg.id, msg.ciphertextBase64, application.employerPublicKey, application.candidatePublicKey) {
                            viewModel.decryptMessage(application, msg)
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = if (isMine) Arrangement.End else Arrangement.Start
                        ) {
                            Surface(
                                color = if (isMine) BengalEmerald else MaterialTheme.colorScheme.surface,
                                contentColor = if (isMine) Color.White else MaterialTheme.colorScheme.onSurface,
                                shape = RoundedCornerShape(
                                    topStart = 16.dp,
                                    topEnd = 16.dp,
                                    bottomStart = if (isMine) 16.dp else 4.dp,
                                    bottomEnd = if (isMine) 4.dp else 16.dp
                                ),
                                border = if (isMine) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier.widthIn(max = 310.dp)
                            ) {
                                Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                                    Text(
                                        text = decryptedText,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    val formattedTime = msg.createdAt?.toDate()?.let { date ->
                                        timeFormatter.format(Date(date.time))
                                    } ?: language.t("Just now", "এইমাত্র")
                                    Text(
                                        text = "$formattedTime • AES-256-GCM",
                                        fontFamily = JetBrainsMonoFamily,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isMine) Color.White.copy(alpha = 0.78f)
                                        else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
