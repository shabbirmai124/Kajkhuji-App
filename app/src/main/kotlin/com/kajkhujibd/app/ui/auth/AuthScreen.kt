package com.kajkhujibd.app.ui.auth

import android.content.Context
import android.util.Log
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.Firebase
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import com.kajkhujibd.app.R
import com.kajkhujibd.app.ui.theme.BengalEmerald
import com.kajkhujibd.app.ui.theme.BengalEmeraldDark
import com.kajkhujibd.app.ui.theme.TerracottaGold
import com.kajkhujibd.app.ui.theme.t
import com.kajkhujibd.shared.i18n.AppLanguage
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

private const val AUTH_TAG = "Auth"

suspend fun signOutFromKajKhuji(context: Context) {
    withContext(NonCancellable) {
        Firebase.auth.signOut()
        runCatching {
            CredentialManager.create(context)
                .clearCredentialState(ClearCredentialStateRequest())
        }.onFailure { err ->
            Log.w(AUTH_TAG, "Failed to clear credential state on sign-out", err)
        }
    }
}

@Composable
fun AuthScreen(
    language: AppLanguage,
    onToggleLanguage: () -> Unit,
    onSignedIn: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    suspend fun handleGoogleCredential(credential: androidx.credentials.Credential) {
        if (credential is CustomCredential &&
            credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
        ) {
            val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
            val firebaseCredential = GoogleAuthProvider.getCredential(googleIdTokenCredential.idToken, null)
            Firebase.auth.signInWithCredential(firebaseCredential).await()
            onSignedIn()
        } else {
            errorMessage = language.t(
                "Unexpected credential type returned. Please try again.",
                "অপ্রত্যাশিত ক্রেডেনশিয়াল পাওয়া গেছে। অনুগ্রহ করে আবার চেষ্টা করুন।"
            )
        }
    }

    // Silent auto sign-in for returning authorized accounts
    LaunchedEffect(Unit) {
        val webClientId = runCatching { context.getString(R.string.default_web_client_id) }.getOrNull()
        if (webClientId.isNullOrBlank()) return@LaunchedEffect
        try {
            val autoOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(true)
                .setServerClientId(webClientId)
                .setAutoSelectEnabled(true)
                .build()
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(autoOption)
                .build()
            val response = credentialManager.getCredential(context, request)
            handleGoogleCredential(response.credential)
        } catch (_: NoCredentialException) {
            // Returning user has no authorized saved credential yet — show button normally
        } catch (e: GetCredentialCancellationException) {
            Log.w(AUTH_TAG, "Silent auto sign-in cancelled", e)
        } catch (e: GetCredentialException) {
            Log.w(AUTH_TAG, "Silent auto sign-in unavailable: ${e.message}")
        } catch (e: Exception) {
            Log.w(AUTH_TAG, "Silent auto sign-in error", e)
        }
    }

    fun launchInteractiveGoogleSignIn() {
        if (isLoading) return
        val webClientId = runCatching { context.getString(R.string.default_web_client_id) }.getOrNull()
        if (webClientId.isNullOrBlank()) {
            errorMessage = language.t(
                "Google Sign-In configuration missing.",
                "গুগল সাইন-ইন কনফিগারেশন পাওয়া যায়নি।"
            )
            return
        }
        scope.launch {
            isLoading = true
            errorMessage = null
            try {
                val signInOption = GetSignInWithGoogleOption.Builder(webClientId).build()
                val request = GetCredentialRequest.Builder()
                    .addCredentialOption(signInOption)
                    .build()
                val response = credentialManager.getCredential(context, request)
                handleGoogleCredential(response.credential)
            } catch (e: GetCredentialCancellationException) {
                Log.w(AUTH_TAG, "User cancelled Google Sign-In", e)
            } catch (e: NoCredentialException) {
                Log.w(AUTH_TAG, "No Google accounts available on device", e)
                errorMessage = language.t(
                    "No Google account found on this device. Please add one in device settings.",
                    "এই ডিভাইসে কোনো গুগল অ্যাকাউন্ট পাওয়া যায়নি। সেটিংস থেকে একটি গুগল অ্যাকাউন্ট যুক্ত করুন।"
                )
            } catch (e: GetCredentialException) {
                Log.w(AUTH_TAG, "Google Sign-In failed", e)
                errorMessage = e.localizedMessage ?: language.t(
                    "Google Sign-In failed. Please try again.",
                    "গুগল সাইন-ইন ব্যর্থ হয়েছে। অনুগ্রহ করে আবার চেষ্টা করুন।"
                )
            } catch (e: Exception) {
                Log.w(AUTH_TAG, "Firebase Auth sign-in failed", e)
                errorMessage = e.localizedMessage ?: language.t(
                    "Authentication failed. Please check your internet connection.",
                    "লগইন ব্যর্থ হয়েছে। ইন্টারনেট সংযোগ পরীক্ষা করে আবার চেষ্টা করুন।"
                )
            } finally {
                isLoading = false
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .widthIn(max = 560.dp)
                .align(Alignment.TopCenter)
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Hero Banner with Architectural Framing & Bilingual Switch
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(276.dp)
            ) {
                Image(
                    painter = painterResource(R.drawable.img_kajkhuji_hero),
                    contentDescription = language.t("KajKhuji Bangladesh Career Ecosystem", "কাজখুঁজি বাংলাদেশ ক্যারিয়ার প্ল্যাটফর্ম"),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    BengalEmeraldDark.copy(alpha = 0.65f),
                                    BengalEmeraldDark.copy(alpha = 0.35f),
                                    MaterialTheme.colorScheme.background
                                )
                            )
                        )
                )

                // Top Row: Brand Mark & Instant Bilingual Toggle
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = Color(0xFF064B38).copy(alpha = 0.88f),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.25.dp, Color(0xFFD9A441).copy(alpha = 0.72f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Image(
                                painter = painterResource(R.drawable.ic_kajkhuji_mark),
                                contentDescription = "KajKhuji Logo",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(10.dp))
                            )
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = language.t("KajKhuji", "কাজখুঁজি"),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = language.t("BDJobs × LinkedIn Hybrid", "জব পোর্টাল × পেশাদার নেটওয়ার্ক"),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFFFFD8A8)
                                )
                            }
                        }
                    }

                    Surface(
                        onClick = onToggleLanguage,
                        color = Color.White.copy(alpha = 0.94f),
                        shape = RoundedCornerShape(999.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("auth_language_toggle")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (language == AppLanguage.BN) "English" else "বাংলা",
                                style = MaterialTheme.typography.labelLarge,
                                color = BengalEmeraldDark,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // Bottom Hero Copy
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(horizontal = 20.dp, vertical = 12.dp)
                ) {
                    Surface(
                        color = TerracottaGold,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = language.t(
                                "BANGLADESH JOBS PORTAL × CAREER NETWORK",
                                "বাংলাদেশের ভেরিফাইড চাকরি ও ক্যারিয়ার নেটওয়ার্ক"
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = language.t(
                            "Verified Jobs. Exact Salary.\nTrusted Professional Network.",
                            "ভেরিফাইড চাকরি। নিশ্চিত বেতন।\nবিশ্বস্ত পেশাদার নেটওয়ার্ক।"
                        ),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Platform Trust Laws Strip
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = language.t(
                        "Protected by KajKhuji's 6 Non-Negotiable Platform Laws:",
                        "কাজখুঁজির ৬টি কঠোর নিরাপত্তা নীতিমালা দ্বারা সুরক্ষিত:"
                    ),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                TrustLawRow(
                    icon = Icons.Filled.Payments,
                    title = language.t("Mandatory Numeric Salary", "নিশ্চিত বেতন উল্লেখ বাধ্যতামূলক"),
                    subtitle = language.t(
                        "No hidden 'Negotiable' traps — every private role lists exact BDT/USD bounds.",
                        "কোনো গোপন 'আলোচনা সাপেক্ষে' নেই — প্রতিটি বেসরকারি চাকরিতে নির্দিষ্ট বেতন।"
                    )
                )
                TrustLawRow(
                    icon = Icons.Filled.VerifiedUser,
                    title = language.t("Zero Anonymous Employers", "বেনামী নিয়োগকর্তা সম্পূর্ণ নিষিদ্ধ"),
                    subtitle = language.t(
                        "Trade License / NBR e-TIN verified before any company can publish live.",
                        "ট্রেড লাইসেন্স বা ই-টিন যাচাই ছাড়া কোনো কোম্পানি বিজ্ঞাপন প্রকাশ করতে পারে না।"
                    )
                )
                TrustLawRow(
                    icon = Icons.Filled.TrackChanges,
                    title = language.t("Live 6-Stage Application Tracking", "৬-ধাপের লাইভ ট্র্যাকিং"),
                    subtitle = language.t(
                        "Instant alert the exact second HR opens your CV, plus 14-day ghost-job auto-pause.",
                        "সিভি দেখার সাথে সাথেই লাইভ নোটিফিকেশন এবং ১৪-দিনের ঘোস্ট-জব সুরক্ষা।"
                    )
                )
                TrustLawRow(
                    icon = Icons.Filled.Lock,
                    title = language.t("Privacy Shield & E2EE Chat", "প্রাইভেসি শিল্ড ও এনক্রিপ্টেড চ্যাট"),
                    subtitle = language.t(
                        "Phone & email stay masked until shortlisted; ECDH + AES-256-GCM encrypted messaging.",
                        "শর্টলিস্ট হওয়ার আগে ফোন ও ইমেইল গোপন থাকে; সম্পূর্ণ এন্ড-টু-এন্ড এনক্রিপ্টেড মেসেজ।"
                    )
                )

                Spacer(Modifier.height(10.dp))

                if (errorMessage != null) {
                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer,
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = errorMessage!!,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }

                // Primary Google Sign-In CTA
                Button(
                    onClick = { launchInteractiveGoogleSignIn() },
                    enabled = !isLoading,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BengalEmerald,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .testTag("google_sign_in_button")
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            strokeWidth = 2.5.dp,
                            color = Color.White
                        )
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = language.t("Signing in securely...", "নিরাপদভাবে লগইন হচ্ছে..."),
                            style = MaterialTheme.typography.titleMedium
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Filled.Shield,
                            contentDescription = null,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = language.t("Continue with Google", "গুগল দিয়ে নিরাপদে প্রবেশ করুন"),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = null,
                        tint = BengalEmerald,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = language.t(
                            "One account works for Job Seeker & Verified Employer workspaces.",
                            "একই অ্যাকাউন্টে চাকরিপ্রার্থী ও ভেরিফাইড নিয়োগকর্তা উভয় সুবিধা।"
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun TrustLawRow(
    icon: ImageVector,
    title: String,
    subtitle: String
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.size(38.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
