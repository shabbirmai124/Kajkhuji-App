package com.kajkhujibd.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.DynamicFeed
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.google.firebase.Firebase
import com.google.firebase.app
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import com.kajkhujibd.app.data.ai.KajKhujiAiService
import com.kajkhujibd.app.data.remote.ApplicationDoc
import com.kajkhujibd.app.data.remote.KajKhujiRepository
import com.kajkhujibd.app.security.LocalSecurityPrefs
import com.kajkhujibd.app.security.TinkEncryptedStore
import com.kajkhujibd.app.security.configureAppCheck
import com.kajkhujibd.app.ui.admin.SuperAdminScreen
import com.kajkhujibd.app.ui.auth.AuthScreen
import com.kajkhujibd.app.ui.auth.signOutFromKajKhuji
import com.kajkhujibd.app.ui.chat.E2eeChatScreen
import com.kajkhujibd.app.ui.components.KajKhujiTopBar
import com.kajkhujibd.app.ui.employer.EmployerWorkspaceScreen
import com.kajkhujibd.app.ui.network.CareerFeedScreen
import com.kajkhujibd.app.ui.network.ProfessionalNetworkScreen
import com.kajkhujibd.app.ui.seeker.ApplicationsAndQuizScreen
import com.kajkhujibd.app.ui.seeker.JobDiscoveryScreen
import com.kajkhujibd.app.ui.seeker.SeekerProfileScreen
import com.kajkhujibd.app.ui.theme.KajKhujiTheme
import com.kajkhujibd.app.ui.theme.t
import com.kajkhujibd.app.viewmodel.KajKhujiViewModel
import com.kajkhujibd.shared.model.UserRole
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        configureAppCheck(this, intent)

        setContent {
            KajKhujiRootApp()
        }
    }
}

private data class NavItem(
    val label: String,
    val icon: ImageVector,
    val tag: String
)

@Composable
private fun KajKhujiRootApp() {
    val context = LocalContext.current
    val appContext = context.applicationContext
    val scope = rememberCoroutineScope()

    val secureStore = remember(appContext) { TinkEncryptedStore.getInstance(appContext) }
    val prefs by secureStore.prefsFlow.collectAsStateWithLifecycle(initialValue = LocalSecurityPrefs())

    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    KajKhujiTheme(
        language = prefs.language,
        darkTheme = prefs.darkMode
    ) {
        val user = currentUser
        if (user == null) {
            AuthScreen(
                language = prefs.language,
                onToggleLanguage = { scope.launch { secureStore.toggleLanguage() } },
                onSignedIn = { currentUser = Firebase.auth.currentUser }
            )
        } else {
            val uid = user.uid
            key(uid) {
                val databaseId = remember(appContext) {
                    appContext.getString(R.string.firestore_database_id)
                }
                val viewModel: KajKhujiViewModel = viewModel(
                    key = uid,
                    factory = viewModelFactory {
                        initializer {
                            val firestore = FirebaseFirestore.getInstance(Firebase.app, databaseId)
                            val repository = KajKhujiRepository(firestore)
                            val aiService = KajKhujiAiService()
                            KajKhujiViewModel(
                                appContext = appContext,
                                repository = repository,
                                secureStore = secureStore,
                                aiService = aiService,
                                currentUserId = uid
                            )
                        }
                    }
                )
                KajKhujiAuthenticatedShell(
                    viewModel = viewModel,
                    onSignOut = {
                        scope.launch {
                            signOutFromKajKhuji(context)
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun KajKhujiAuthenticatedShell(
    viewModel: KajKhujiViewModel,
    onSignOut: () -> Unit
) {
    val prefs by viewModel.prefs.collectAsStateWithLifecycle()
    val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    val language = prefs.language
    val activeRole = if (prefs.activeRole == UserRole.SUPER_ADMIN && !viewModel.isAdmin) {
        UserRole.SEEKER
    } else {
        prefs.activeRole
    }

    val seekerAppsState by viewModel.seekerApplications.collectAsStateWithLifecycle()
    val employerAppsState by viewModel.employerApplications.collectAsStateWithLifecycle()

    var seekerTab by remember { mutableIntStateOf(0) } // 0 = Jobs, 1 = Feed, 2 = Network, 3 = Tracker, 4 = Profile
    var activeChatApplicationId by remember { mutableStateOf<String?>(null) }
    var activeChatFallback by remember { mutableStateOf<ApplicationDoc?>(null) }
    var pendingJobId by remember { mutableStateOf<String?>(null) }

    val liveChatApplication = remember(activeChatApplicationId, seekerAppsState, employerAppsState, activeChatFallback) {
        val targetId = activeChatApplicationId ?: return@remember null
        val seekerApps = (seekerAppsState as? com.kajkhujibd.app.viewmodel.UiState.Success)?.data.orEmpty()
        val employerApps = (employerAppsState as? com.kajkhujibd.app.viewmodel.UiState.Success)?.data.orEmpty()
        seekerApps.firstOrNull { it.id == targetId }
            ?: employerApps.firstOrNull { it.id == targetId }
            ?: activeChatFallback?.takeIf { it.id == targetId }
    }

    LaunchedEffect(toastMessage) {
        val msg = toastMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearToast()
        }
    }

    if (liveChatApplication != null) {
        E2eeChatScreen(
            application = liveChatApplication,
            language = language,
            viewModel = viewModel,
            onBack = {
                activeChatApplicationId = null
                activeChatFallback = null
            }
        )
        return
    }

    val seekerNavItems = listOf(
        NavItem(language.t("Jobs", "চাকরি"), Icons.Filled.Work, "nav_jobs"),
        NavItem(language.t("Feed", "ফিড"), Icons.Filled.DynamicFeed, "nav_feed"),
        NavItem(language.t("Network", "নেটওয়ার্ক"), Icons.Filled.Groups, "nav_network"),
        NavItem(language.t("Tracker", "ট্র্যাকার"), Icons.Filled.TrackChanges, "nav_tracker"),
        NavItem(language.t("Profile", "প্রোফাইল"), Icons.Filled.AccountCircle, "nav_profile")
    )

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                KajKhujiTopBar(
                    language = language,
                    activeRole = activeRole,
                    isAdmin = viewModel.isAdmin,
                    darkMode = prefs.darkMode,
                    dataSaver = prefs.dataSaverMode,
                    onToggleLanguage = { viewModel.toggleLanguage() },
                    onToggleDarkMode = { viewModel.setDarkMode(!prefs.darkMode) },
                    onToggleDataSaver = { viewModel.setDataSaverMode(!prefs.dataSaverMode) },
                    onSwitchRole = { role -> viewModel.switchRole(role) },
                    onSignOut = onSignOut
                )
            },
            bottomBar = {
                if (!useNavigationRail && activeRole == UserRole.SEEKER) {
                    NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                        seekerNavItems.forEachIndexed { idx, item ->
                            NavigationBarItem(
                                selected = seekerTab == idx,
                                onClick = { seekerTab = idx },
                                icon = { Icon(item.icon, contentDescription = item.label) },
                                label = { Text(item.label, maxLines = 1) },
                                modifier = Modifier.testTag(item.tag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavigationRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        if (activeRole == UserRole.SEEKER) {
                            seekerNavItems.forEachIndexed { idx, item ->
                                NavigationRailItem(
                                    selected = seekerTab == idx,
                                    onClick = { seekerTab = idx },
                                    icon = { Icon(item.icon, contentDescription = item.label) },
                                    label = { Text(item.label, maxLines = 1) },
                                    modifier = Modifier.testTag(item.tag)
                                )
                            }
                        } else {
                            NavigationRailItem(
                                selected = activeRole == UserRole.EMPLOYER,
                                onClick = { viewModel.switchRole(UserRole.EMPLOYER) },
                                icon = { Icon(Icons.Filled.Business, contentDescription = null) },
                                label = { Text(language.t("ATS", "এটিএস")) }
                            )
                            if (viewModel.isAdmin) {
                                NavigationRailItem(
                                    selected = activeRole == UserRole.SUPER_ADMIN,
                                    onClick = { viewModel.switchRole(UserRole.SUPER_ADMIN) },
                                    icon = { Icon(Icons.Filled.AdminPanelSettings, contentDescription = null) },
                                    label = { Text(language.t("Admin", "অ্যাডমিন")) }
                                )
                            }
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    when (activeRole) {
                        UserRole.SEEKER -> {
                            when (seekerTab) {
                                0 -> JobDiscoveryScreen(
                                    language = language,
                                    dataSaver = prefs.dataSaverMode,
                                    viewModel = viewModel,
                                    initialJobId = pendingJobId,
                                    onConsumedInitialJobId = { pendingJobId = null }
                                )
                                1 -> CareerFeedScreen(
                                    language = language,
                                    dataSaver = prefs.dataSaverMode,
                                    viewModel = viewModel,
                                    onExploreJobs = { seekerTab = 0 },
                                    onOpenLinkedJob = { jobId ->
                                        pendingJobId = jobId
                                        seekerTab = 0
                                    }
                                )
                                2 -> ProfessionalNetworkScreen(
                                    language = language,
                                    dataSaver = prefs.dataSaverMode,
                                    viewModel = viewModel,
                                    onViewCompanyJobs = { companyName ->
                                        viewModel.updateFilter {
                                            it.copy(query = companyName, tab = "RECOMMENDED", category = "ALL")
                                        }
                                        seekerTab = 0
                                    }
                                )
                                3 -> ApplicationsAndQuizScreen(
                                    language = language,
                                    dataSaver = prefs.dataSaverMode,
                                    viewModel = viewModel,
                                    onOpenE2eeChat = { app ->
                                        activeChatFallback = app
                                        activeChatApplicationId = app.id
                                    },
                                    onApplyAlert = { alert ->
                                        viewModel.applySavedAlert(alert)
                                        seekerTab = 0
                                    }
                                )
                                else -> SeekerProfileScreen(
                                    language = language,
                                    viewModel = viewModel
                                )
                            }
                        }
                        UserRole.EMPLOYER -> {
                            EmployerWorkspaceScreen(
                                language = language,
                                viewModel = viewModel,
                                onOpenE2eeChat = { app ->
                                    activeChatFallback = app
                                    activeChatApplicationId = app.id
                                }
                            )
                        }
                        UserRole.SUPER_ADMIN -> {
                            SuperAdminScreen(
                                language = language,
                                viewModel = viewModel
                            )
                        }
                    }
                }
            }
        }
    }
}
