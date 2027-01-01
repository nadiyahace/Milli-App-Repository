package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.core.configureAppCheck
import com.example.data.GeminiAiRepository
import com.example.data.MiliRepository
import com.example.data.UmCampusData
import com.example.data.ai.InsightsUiState
import com.example.data.model.CampusFacilityPin
import com.example.data.model.DemoStudentAccount
import com.example.data.model.FacilityType
import com.example.data.model.Notification
import com.example.data.model.TechnicianReport
import com.example.ui.activities.ActivitiesScreen
import com.example.ui.auth.LoginScreen
import com.example.ui.auth.attemptAutoSignIn
import com.example.ui.auth.isAllowedSession
import com.example.ui.auth.signOut
import com.example.ui.components.MainTab
import com.example.ui.components.MiliWavyBottomBar
import com.example.ui.home.HomeScreen
import com.example.ui.technician.TechnicianHomeScreen
import com.example.ui.components.TechnicianTab
import com.example.ui.components.MiliTechnicianBottomBar
import com.example.ui.maps.MapsScreen
import com.example.ui.profile.ProfileScreen
import com.example.ui.notifications.NotificationsScreen
import com.example.ui.report.ReportScreen
import com.example.ui.splash.AnimatedSplashScreen
import com.example.ui.theme.MiliCreamYellow
import com.example.ui.theme.MiliDeepOcean
import com.example.ui.theme.MiliPinkCard
import com.example.ui.theme.MiliTealGlow
import com.example.ui.theme.MiliTheme
import com.example.ui.viewmodel.MiliViewModel
import com.example.ui.viewmodel.UiState
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.serialization.Serializable

@Serializable
data object HomeRoute

@Serializable
data object MapsRoute

@Serializable
data object ActivitiesRoute

@Serializable
data object ProfileRoute

@Serializable
data object ReportRoute

@Serializable
data object NotificationsRoute

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        configureAppCheck(this, intent)
        enableEdgeToEdge()
        setContent {
            MiliTheme {
                MiliRootApp()
            }
        }
    }
}

@Composable
private fun MiliRootApp() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var showSplash by remember { mutableStateOf(true) }
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    var demoStudent by remember { mutableStateOf<DemoStudentAccount?>(null) }

    var pendingSiswaEmail by remember { mutableStateOf("") }
    var pendingFullName by remember { mutableStateOf("") }
    var pendingFaculty by remember { mutableStateOf(UmCampusData.faculties.first().name) }
    var pendingRole by remember { mutableStateOf("student") }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            currentUser = firebaseAuth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose {
            Firebase.auth.removeAuthStateListener(listener)
        }
    }

    LaunchedEffect(Unit) {
        delay(750.milliseconds)
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = {
                currentUser = Firebase.auth.currentUser
            },
            onUnauthenticated = {},
            scope = scope
        )
    }

    if (showSplash) {
        AnimatedSplashScreen(
            onFinished = {
                showSplash = false
            }
        )
        return
    }

    val signedInUser = currentUser?.takeIf { it.isEmailVerified && isAllowedSession(it.email) }
    val activeDemo = demoStudent

    if (signedInUser == null && activeDemo == null) {
        LoginScreen(
            pendingSiswaEmail = pendingSiswaEmail,
            pendingFullName = pendingFullName,
            pendingFaculty = pendingFaculty,
            onPendingStudentInfoChanged = { email, fullName, faculty, role ->
                pendingSiswaEmail = email
                pendingFullName = fullName
                pendingFaculty = faculty
                pendingRole = role
            },
            onLocalStudentSignIn = { account ->
                demoStudent = account
            },
            onAuthSuccess = {
                currentUser = Firebase.auth.currentUser
            }
        )
    } else {
        val sessionKey = signedInUser?.uid ?: activeDemo!!.id
        key(sessionKey) {
            AuthenticatedMiliShell(
                sessionKey = sessionKey,
                firebaseUser = signedInUser,
                demoStudent = activeDemo,
                pendingSiswaEmail = pendingSiswaEmail,
                pendingFullName = pendingFullName,
                pendingFaculty = pendingFaculty,
                pendingRole = pendingRole,
                onSignOut = {
                    demoStudent = null
                    pendingSiswaEmail = ""
                    pendingFullName = ""
                    pendingRole = "student"
                    if (signedInUser != null) {
                        signOut(
                            credentialManager = credentialManager,
                            scope = scope,
                            onSignOutComplete = {
                                currentUser = null
                            }
                        )
                    }
                }
            )
        }
    }
}

@Composable
private fun AuthenticatedMiliShell(
    sessionKey: String,
    firebaseUser: FirebaseUser?,
    demoStudent: DemoStudentAccount?,
    pendingSiswaEmail: String,
    pendingFullName: String,
    pendingFaculty: String,
    pendingRole: String,
    onSignOut: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val isLocalSession = firebaseUser == null && demoStudent != null

    val viewModel: MiliViewModel = viewModel(
        key = sessionKey,
        factory = viewModelFactory {
            initializer {
                val dbId = context.getString(R.string.firestore_database_id)
                val firestore = FirebaseFirestore.getInstance(dbId)
                MiliRepository(
                    db = firestore,
                    isLocalSession = isLocalSession
                ).let { repo ->
                    MiliViewModel(
                        repository = repo,
                        geminiAiRepository = GeminiAiRepository(),
                        currentUserId = sessionKey
                    )
                }
            }
        }
    )

    LaunchedEffect(sessionKey) {
        if (demoStudent != null && firebaseUser == null) {
            viewModel.initializeStudentProfile(
                fullName = demoStudent.fullName,
                siswaEmail = demoStudent.siswaEmail,
                googleEmail = demoStudent.siswaEmail,
                facultyName = demoStudent.facultyName,
                matricNumber = demoStudent.matricNumber,
                role = demoStudent.role,
                allowRoleRepair = true
            )
        } else if (firebaseUser != null) {
            // Always trust the verified Google email, never text typed in the form.
            val chosenEmail = firebaseUser.email?.trim()?.lowercase().orEmpty()
            val chosenName = pendingFullName.trim()
                .ifBlank { firebaseUser.displayName?.trim().orEmpty() }
                .ifBlank { "UM Student" }
            val chosenFaculty = pendingFaculty.takeIf { facName ->
                UmCampusData.faculties.any { it.name == facName }
            } ?: UmCampusData.inferFacultyFromEmail(chosenEmail).name
            val matric = UmCampusData.inferMatricFromEmail(chosenEmail)
            val chosenRole = if (pendingRole == "technician" && UmCampusData.isAdminEmail(chosenEmail)) {
                "technician"
            } else {
                "student"
            }
            val isDemoAccount = (UmCampusData.sampleGoogleAccounts + UmCampusData.sampleTechnicianAccounts)
                .any { it.siswaEmail.equals(chosenEmail, ignoreCase = true) }
            val allowRoleRepair = isDemoAccount ||
                    (chosenRole == "technician" && UmCampusData.isAdminEmail(chosenEmail))

            viewModel.initializeStudentProfile(
                fullName = chosenName,
                siswaEmail = chosenEmail,
                googleEmail = firebaseUser.email.orEmpty(),
                facultyName = chosenFaculty,
                matricNumber = matric,
                role = chosenRole,
                allowRoleRepair = allowRoleRepair
            )
        }
    }

    val userProfileState by viewModel.userProfileState.collectAsStateWithLifecycle()
    val facilityReviewsState by viewModel.facilityReviewsState.collectAsStateWithLifecycle()
    val userReviewsState by viewModel.userReviewsState.collectAsStateWithLifecycle()
    val userReportsState by viewModel.userReportsState.collectAsStateWithLifecycle()
    val sharedReportsState by viewModel.sharedReportsState.collectAsStateWithLifecycle()
    val notificationsState by viewModel.notificationsState.collectAsStateWithLifecycle()
    val leaderboardState by viewModel.leaderboardState.collectAsStateWithLifecycle()
    val emailDraftState by viewModel.emailDraftState.collectAsStateWithLifecycle()
    val mapsGroundingState by viewModel.mapsGroundingState.collectAsStateWithLifecycle()
    val recommendationState by viewModel.recommendationState.collectAsStateWithLifecycle()
    val insightsState by viewModel.insightsState.collectAsStateWithLifecycle()
    val actionMessage by viewModel.actionMessage.collectAsStateWithLifecycle()

    LaunchedEffect(actionMessage) {
        actionMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearActionMessage()
        }
    }

    val userProfile = (userProfileState as? UiState.Success)?.data
    val facilityReviews = (facilityReviewsState as? UiState.Success)?.data.orEmpty()
    val userReviews = (userReviewsState as? UiState.Success)?.data.orEmpty()
    val userReports = (userReportsState as? UiState.Success)?.data.orEmpty()
    val sharedReports = (sharedReportsState as? UiState.Success)?.data.orEmpty()
    val allNotifications = (notificationsState as? UiState.Success)?.data.orEmpty()
    val leaderboard = (leaderboardState as? UiState.Success)?.data.orEmpty()

    var selectedMapFilter by remember { mutableStateOf<FacilityType?>(null) }
    var selectedMapPin by remember { mutableStateOf<CampusFacilityPin?>(null) }
    var reportPrefilledPin by remember { mutableStateOf<CampusFacilityPin?>(null) }

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination

    val isReportRoute = currentDestination?.hasRoute<ReportRoute>() == true
    val isTabRoot = currentDestination?.hasRoute<HomeRoute>() == true ||
            currentDestination?.hasRoute<MapsRoute>() == true ||
            currentDestination?.hasRoute<ActivitiesRoute>() == true ||
            currentDestination?.hasRoute<ProfileRoute>() == true
    val selectedTab = when {
        currentDestination?.hasRoute<MapsRoute>() == true -> MainTab.MAPS
        currentDestination?.hasRoute<ActivitiesRoute>() == true -> MainTab.ACTIVITIES
        currentDestination?.hasRoute<ProfileRoute>() == true -> MainTab.PROFILE
        else -> MainTab.HOME
    }

    val navigateToTab: (MainTab) -> Unit = { tab ->
        val route: Any = when (tab) {
            MainTab.HOME -> HomeRoute
            MainTab.MAPS -> MapsRoute
            MainTab.ACTIVITIES -> ActivitiesRoute
            MainTab.PROFILE -> ProfileRoute
        }
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BackHandler(enabled = isTabRoot && selectedTab != MainTab.HOME) {
        navigateToTab(MainTab.HOME)
    }

    val openReportFlow: (CampusFacilityPin?) -> Unit = { pin ->
        reportPrefilledPin = pin
        viewModel.resetEmailDraft()
        navController.navigate(ReportRoute) {
            launchSingleTop = true
        }
    }

    val isTechnician = (userProfile?.role ?: pendingRole) == "technician"
    val notifications = if (isTechnician) allNotifications else allNotifications.filter { it.recipientRole != "technician" }
    val unreadNotifications = notifications.count { !it.read }
    if (isTechnician) {
        TechnicianMiliShell(
            viewModel = viewModel,
            sharedReports = sharedReports,
            notifications = notifications,
            unreadNotifications = unreadNotifications,
            insightsState = insightsState,
            onRequestInsights = { viewModel.requestInsights() },
            onSignOut = onSignOut,
            snackbarHostState = snackbarHostState
        )
        return
    }

    Box(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = LocalConfiguration.current.screenWidthDp >= 840

        Scaffold(
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (!useNavigationRail && !isReportRoute) {
                    MiliWavyBottomBar(
                        selectedTab = selectedTab,
                        onSelectTab = navigateToTab,
                        onReportClick = { openReportFlow(selectedMapPin) }
                    )
                }
            }
        ) { innerPadding ->
            Row(modifier = Modifier.fillMaxSize()) {
                if (useNavigationRail && !isReportRoute) {
                    NavigationRail(
                        containerColor = MiliDeepOcean,
                        contentColor = Color.White,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        Spacer(modifier = Modifier.height(16.dp))
                        FloatingActionButton(
                            onClick = { openReportFlow(selectedMapPin) },
                            shape = CircleShape,
                            containerColor = MiliPinkCard,
                            contentColor = Color.White,
                            modifier = Modifier.testTag("rail_report_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Build,
                                contentDescription = "Report to Mili Admin"
                            )
                        }
                        Spacer(modifier = Modifier.height(20.dp))
                        MainTab.entries.forEach { tab ->
                            val selected = tab == selectedTab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateToTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label,
                                        modifier = Modifier.size(22.dp)
                                    )
                                },
                                label = {
                                    Text(
                                        text = tab.label,
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = MiliDeepOcean,
                                    selectedTextColor = MiliCreamYellow,
                                    indicatorColor = MiliCreamYellow,
                                    unselectedIconColor = Color.White,
                                    unselectedTextColor = MiliTealGlow
                                ),
                                modifier = Modifier.testTag("rail_tab_${tab.name.lowercase()}")
                            )
                        }
                    }
                }

                val contentBottomPadding = if (!useNavigationRail && !isReportRoute) {
                    PaddingValues(bottom = innerPadding.calculateBottomPadding().coerceAtLeast(96.dp))
                } else {
                    PaddingValues(bottom = 24.dp)
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    NavHost(
                        navController = navController,
                        startDestination = HomeRoute
                    ) {
                        composable<HomeRoute> {
                            HomeScreen(
                                userProfile = userProfile,
                                unreadNotifications = unreadNotifications,
                                onOpenNotifications = { navController.navigate(NotificationsRoute) { launchSingleTop = true } },
                                onOpenMapFilter = { filter ->
                                    selectedMapFilter = filter
                                    selectedMapPin = null
                                    navigateToTab(MainTab.MAPS)
                                },
                                onOpenFacilityOnMap = { pin ->
                                    selectedMapFilter = null
                                    selectedMapPin = pin
                                    navigateToTab(MainTab.MAPS)
                                },
                                onOpenReport = { openReportFlow(null) },
                                onOpenActivities = { navigateToTab(MainTab.ACTIVITIES) },
                                onOpenProfile = { navigateToTab(MainTab.PROFILE) },
                                bottomContentPadding = contentBottomPadding
                            )
                        }

                        composable<MapsRoute> {
                            MapsScreen(
                                recommendationState = recommendationState,
                                onRequestRecommendation = { pin -> viewModel.requestFacilityRecommendation(pin) },
                                selectedFilter = selectedMapFilter,
                                onFilterChange = { selectedMapFilter = it },
                                selectedPin = selectedMapPin,
                                onSelectPin = { selectedMapPin = it },
                                firestoreReviews = facilityReviews,
                                onSubmitReview = { pin, stars, comment ->
                                    viewModel.submitReview(pin, stars, comment)
                                },
                                onReportFacility = { pin ->
                                    openReportFlow(pin)
                                },
                                mapsGroundingState = mapsGroundingState,
                                onAskMapsGrounding = { query ->
                                    viewModel.askMapsGroundedCampusAssistant(query)
                                },
                                onClearMapsGrounding = {
                                    viewModel.clearMapsGrounding()
                                },
                                bottomInsetPadding = contentBottomPadding
                            )
                        }

                        composable<ActivitiesRoute> {
                            ActivitiesScreen(
                                userProfile = userProfile,
                                leaderboard = leaderboard,
                                onCompleteMission = { mission ->
                                    viewModel.completeMission(mission)
                                },
                                onClaimReward = { reward ->
                                    viewModel.claimReward(reward)
                                },
                                bottomContentPadding = contentBottomPadding
                            )
                        }

                        composable<ProfileRoute> {
                            ProfileScreen(
                                userProfile = userProfile,
                                reviews = userReviews,
                                reports = userReports,
                                sharedReports = sharedReports,
                                onUpdateIdentity = { name, email, faculty, matric ->
                                    viewModel.updateStudentIdentity(name, email, faculty, matric)
                                },
                                onLogout = onSignOut,
                                bottomContentPadding = contentBottomPadding
                            )
                        }

                        composable<NotificationsRoute> {
                            NotificationsScreen(
                                notifications = notifications,
                                reports = sharedReports,
                                myReports = userReports,
                                onMarkRead = { id -> viewModel.markNotificationRead(id) },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable<ReportRoute> {
                            ReportScreen(
                                prefilledPin = reportPrefilledPin,
                                draftState = emailDraftState,
                                onGenerateDraft = { faculty, typeLabel, floor, tags, desc ->
                                    viewModel.generateReportEmailDraft(
                                        facultyName = faculty,
                                        facilityTypeLabel = typeLabel,
                                        floorLocation = floor,
                                        issueTags = tags,
                                        description = desc
                                    )
                                },
                                onDraftTextChange = { edited ->
                                    viewModel.updateDraftText(edited)
                                },
                                onSubmitReport = { faculty, typeName, floor, tags, desc, draft ->
                                    viewModel.submitTechnicianReport(
                                        facultyName = faculty,
                                        facilityTypeName = typeName,
                                        floorLocation = floor,
                                        issueTags = tags,
                                        description = desc,
                                        emailDraft = draft,
                                        onComplete = {
                                            viewModel.resetEmailDraft()
                                            navController.popBackStack()
                                        }
                                    )
                                },
                                onShowMessage = { msg ->
                                    scope.launch { snackbarHostState.showSnackbar(msg) }
                                },
                                onBack = {
                                    navController.popBackStack()
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TechnicianMiliShell(
    viewModel: MiliViewModel,
    sharedReports: List<TechnicianReport>,
    notifications: List<Notification>,
    unreadNotifications: Int,
    insightsState: InsightsUiState,
    onRequestInsights: () -> Unit,
    onSignOut: () -> Unit,
    snackbarHostState: SnackbarHostState
) {
    var selectedTab by remember { mutableStateOf(TechnicianTab.REPORTS) }
    val userProfileState by viewModel.userProfileState.collectAsStateWithLifecycle()

    BackHandler(enabled = selectedTab != TechnicianTab.REPORTS) {
        selectedTab = TechnicianTab.REPORTS
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            MiliTechnicianBottomBar(
                selectedTab = selectedTab,
                onSelectTab = { selectedTab = it }
            )
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            when (selectedTab) {
                TechnicianTab.REPORTS -> TechnicianHomeScreen(
                    reports = sharedReports,
                    unreadCount = unreadNotifications,
                    insightsState = insightsState,
                    onRequestInsights = onRequestInsights,
                    onOpenNotifications = { selectedTab = TechnicianTab.NOTIFICATIONS },
                    onStatusChange = { report, status ->
                        viewModel.updateReportStatus(report.id, report.userId, status)
                    }
                )
                TechnicianTab.NOTIFICATIONS -> NotificationsScreen(
                    notifications = notifications,
                    reports = sharedReports,
                    onMarkRead = { id -> viewModel.markNotificationRead(id) },
                    onBack = { selectedTab = TechnicianTab.REPORTS },
                    showReportNotifications = false,
                    applyStatusBarPadding = false
                )
                TechnicianTab.PROFILE -> ProfileScreen(
                    userProfile = (userProfileState as? UiState.Success)?.data,
                    reviews = emptyList(),
                    reports = emptyList(),
                    sharedReports = sharedReports,
                    // BARU: edit profil admin sekarang benar-benar tersimpan
                    onUpdateIdentity = { name, email, faculty, matric ->
                        viewModel.updateStudentIdentity(name, email, faculty, matric)
                    },
                    onLogout = onSignOut
                )
            }
        }
    }
}