package com.example.pothsheba.ui.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.navigation
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.pothsheba.AppContainer
import com.example.pothsheba.core.storage.AppLanguage
import com.example.pothsheba.core.storage.ThemeMode
import com.example.pothsheba.ui.components.PothShebaLogoMark
import com.example.pothsheba.ui.components.createCommunityMapView
import com.example.pothsheba.ui.screens.alerts.AlertsScreen
import com.example.pothsheba.ui.screens.alerts.AlertsViewModel
import com.example.pothsheba.ui.screens.auth.AuthViewModel
import com.example.pothsheba.ui.screens.auth.LoginScreen
import com.example.pothsheba.ui.screens.auth.RegisterScreen
import com.example.pothsheba.ui.screens.home.HomeScreen
import com.example.pothsheba.ui.screens.home.HomeViewModel
import com.example.pothsheba.ui.screens.map.CommunityMapScreen
import com.example.pothsheba.ui.screens.map.MapViewModel
import com.example.pothsheba.ui.screens.reports.MyReportsScreen
import com.example.pothsheba.ui.screens.reports.MyReportsViewModel
import com.example.pothsheba.ui.screens.reports.ReportDetailScreen
import com.example.pothsheba.ui.screens.reports.ReportDetailViewModel
import com.example.pothsheba.ui.screens.settings.SettingsScreen
import com.example.pothsheba.ui.screens.submit.SubmitReportScreen
import com.example.pothsheba.ui.screens.submit.SubmitReportViewModel
import com.example.pothsheba.ui.theme.PothShebaTheme
import kotlinx.coroutines.launch

private object Routes {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val SESSION = "session"
    const val SUBMIT = "submit"
    const val DETAIL = "report/{reportId}"
    const val SETTINGS = "settings"

    fun detail(id: Int) = "report/$id"
}

@Composable
fun PothShebaNavHost(container: AppContainer) {
    val authViewModel: AuthViewModel = viewModel(
        factory = AuthViewModel.Factory(
            authRepository = container.authRepository,
            areaAlertRepository = container.areaAlertRepository,
            sessionManager = container.sessionManager
        )
    )
    val authState by authViewModel.uiState.collectAsStateWithLifecycle()
    val themeMode by container.sessionManager.themeModeFlow
        .collectAsStateWithLifecycle(initialValue = ThemeMode.SYSTEM)
    val appLanguage by container.sessionManager.languageFlow
        .collectAsStateWithLifecycle(initialValue = AppLanguage.ENGLISH)
    val prefsScope = rememberCoroutineScope()

    if (authState.isCheckingSession) {
        SplashCheckingView()
        return
    }

    if (!authState.isLoggedIn) {
        val authNavController = rememberNavController()
        NavHost(
            navController = authNavController,
            startDestination = Routes.LOGIN
        ) {
            composable(Routes.LOGIN) {
                LoginScreen(
                    uiState = authState,
                    onLogin = authViewModel::login,
                    onNavigateToRegister = {
                        authViewModel.clearErrors()
                        authNavController.navigate(Routes.REGISTER) { launchSingleTop = true }
                    },
                    onOpenSettings = {
                        authNavController.navigate(Routes.SETTINGS) { launchSingleTop = true }
                    },
                    onTestConnection = authViewModel::testServerConnection,
                    onClearError = authViewModel::clearErrors
                )
            }
            composable(Routes.REGISTER) {
                RegisterScreen(
                    uiState = authState,
                    onRegister = authViewModel::register,
                    onBack = {
                        authViewModel.clearErrors()
                        authNavController.popBackStack()
                    },
                    onClearError = authViewModel::clearErrors
                )
            }
            composable(Routes.SETTINGS) {
                SettingsScreen(
                    themeMode = themeMode,
                    appLanguage = appLanguage,
                    currentUser = null,
                    currentServerUrl = authState.currentServerUrl,
                    serverStatus = authState.serverStatus,
                    isLoggedIn = false,
                    onSelectThemeMode = { mode ->
                        prefsScope.launch { container.sessionManager.saveThemeMode(mode) }
                    },
                    onSelectLanguage = { lang ->
                        prefsScope.launch { container.sessionManager.saveLanguage(lang) }
                    },
                    onSaveServerUrl = authViewModel::updateServerUrl,
                    onResetServerUrl = authViewModel::resetServerUrl,
                    onTestConnection = authViewModel::testServerConnection,
                    onLogout = null,
                    onBack = { authNavController.popBackStack() }
                )
            }
        }
        return
    }

    // Signed-in shell. Leaving it discards the NavController, so the next user gets fresh ViewModels.
    val nav = rememberNavController()
    val context = LocalContext.current
    val communityMap = remember { createCommunityMapView(context) }
    DisposableEffect(communityMap) {
        onDispose { communityMap.onDetach() }
    }

    val backStackEntry by nav.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val currentTab = MainTab.entries.firstOrNull { it.route == currentRoute }

    fun openTab(tab: MainTab) {
        nav.navigate(tab.route) {
            popUpTo(nav.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }
    fun open(route: String) {
        nav.navigate(route) { launchSingleTop = true }
    }

    MainScaffold(
        selectedTab = currentTab,
        onSelectTab = ::openTab,
        onReportFabClick = { open(Routes.SUBMIT) }
    ) { tabModifier ->
        NavHost(
            navController = nav,
            startDestination = Routes.SESSION,
            enterTransition = { fadeIn(tween(180)) },
            exitTransition = { fadeOut(tween(120)) },
            popEnterTransition = { fadeIn(tween(180)) },
            popExitTransition = { fadeOut(tween(120)) }
        ) {
            navigation(startDestination = MainTab.HOME.route, route = Routes.SESSION) {
                composable(MainTab.HOME.route) { entry ->
                    val homeViewModel = sessionViewModel<HomeViewModel>(nav, entry, container.homeFactory())
                    val homeState by homeViewModel.uiState.collectAsStateWithLifecycle()
                    Box(tabModifier) {
                        HomeScreen(
                            uiState = homeState,
                            currentUser = authState.currentUser,
                            currentServerUrl = authState.currentServerUrl,
                            serverStatus = authState.serverStatus,
                            onRefresh = { homeViewModel.loadDashboard(isRefresh = true) },
                            onNewReport = { open(Routes.SUBMIT) },
                            onOpenAlerts = { openTab(MainTab.ALERTS) },
                            onReportClick = { id -> open(Routes.detail(id)) },
                            onOpenSettings = { open(Routes.SETTINGS) },
                            onTestConnection = authViewModel::testServerConnection,
                            onLogout = authViewModel::logout
                        )
                    }
                }
                composable(MainTab.MAP.route) { entry ->
                    val mapViewModel = sessionViewModel<MapViewModel>(nav, entry, container.mapFactory())
                    val mapState by mapViewModel.uiState.collectAsStateWithLifecycle()
                    Box(tabModifier) {
                        CommunityMapScreen(
                            uiState = mapState,
                            onSelectFilter = mapViewModel::selectFilter,
                            onSelectReport = mapViewModel::selectReport,
                            onViewportChanged = mapViewModel::updateViewport,
                            onRefresh = mapViewModel::loadReports,
                            onLocateUser = { granted, onLocated ->
                                mapViewModel.detectUserLocation(context, granted, onLocated)
                            },
                            onViewDetails = { id -> open(Routes.detail(id)) },
                            mapView = communityMap
                        )
                    }
                }
                composable(MainTab.MY_REPORTS.route) { entry ->
                    val viewModel = sessionViewModel<MyReportsViewModel>(
                        nav,
                        entry,
                        MyReportsViewModel.Factory(container.reportRepository, container.sessionManager)
                    )
                    val state by viewModel.uiState.collectAsStateWithLifecycle()
                    Box(tabModifier) {
                        MyReportsScreen(
                            uiState = state,
                            onSelectFilter = viewModel::selectFilter,
                            onRefresh = { viewModel.loadMyReports(isRefresh = true) },
                            onReportClick = { id -> open(Routes.detail(id)) }
                        )
                    }
                }
                composable(MainTab.ALERTS.route) { entry ->
                    val viewModel = sessionViewModel<AlertsViewModel>(
                        nav,
                        entry,
                        AlertsViewModel.Factory(container.areaAlertRepository, container.sessionManager)
                    )
                    val state by viewModel.uiState.collectAsStateWithLifecycle()
                    Box(tabModifier) {
                        AlertsScreen(
                            uiState = state,
                            onSelectFilter = viewModel::selectFilter,
                            onRefresh = { viewModel.loadAlerts(isRefresh = true) },
                            onRelatedReportClick = { id -> open(Routes.detail(id)) }
                        )
                    }
                }

                composable(Routes.SUBMIT) { entry ->
                    val submitViewModel: SubmitReportViewModel = viewModel(
                        factory = SubmitReportViewModel.Factory(
                            reportRepository = container.reportRepository
                        )
                    )
                    val submitState by submitViewModel.uiState.collectAsStateWithLifecycle()
                    val homeViewModel = sessionViewModel<HomeViewModel>(nav, entry, container.homeFactory())
                    val mapViewModel = sessionViewModel<MapViewModel>(nav, entry, container.mapFactory())
                    val myReportsViewModel = sessionViewModel<MyReportsViewModel>(
                        nav,
                        entry,
                        MyReportsViewModel.Factory(container.reportRepository, container.sessionManager)
                    )

                    LaunchedEffect(submitState.confirmation) {
                        if (submitState.confirmation != null) {
                            homeViewModel.loadDashboard(isRefresh = true)
                            myReportsViewModel.loadMyReports(isRefresh = true)
                            mapViewModel.loadReports()
                        }
                    }

                    SubmitReportScreen(
                        uiState = submitState,
                        onDescriptionChange = submitViewModel::setDescription,
                        onApplyAiDraft = submitViewModel::applyAiDraft,
                        onReanalyzePhoto = submitViewModel::reanalyzePhoto,
                        onPinMoved = submitViewModel::setPinLocation,
                        onDetectLocation = { granted -> submitViewModel.detectLocation(context, granted) },
                        onPendingCameraUri = submitViewModel::setPendingCameraUri,
                        onImagePicked = { uri -> submitViewModel.onImageSelected(context, uri) },
                        onImageError = submitViewModel::setImageError,
                        onClearImage = submitViewModel::clearImage,
                        onSubmit = submitViewModel::submitReport,
                        onBack = { nav.popBackStack() },
                        onViewSubmittedReport = { reportId ->
                            nav.navigate(Routes.detail(reportId)) { popUpTo(Routes.SUBMIT) { inclusive = true } }
                        }
                    )
                }

                composable(
                    route = Routes.DETAIL,
                    arguments = listOf(navArgument("reportId") { type = NavType.StringType })
                ) { entry ->
                    val reportId = requireNotNull(entry.arguments?.getString("reportId"))
                    val detailViewModel: ReportDetailViewModel = viewModel(
                        factory = ReportDetailViewModel.Factory(
                            reportRepository = container.reportRepository,
                            reportId = reportId
                        )
                    )
                    val detailState by detailViewModel.uiState.collectAsStateWithLifecycle()
                    ReportDetailScreen(
                        uiState = detailState,
                        onRetry = detailViewModel::loadDetail,
                        onBack = { nav.popBackStack() }
                    )
                }

                composable(Routes.SETTINGS) {
            SettingsScreen(
                themeMode = themeMode,
                appLanguage = appLanguage,
                currentUser = authState.currentUser,
                currentServerUrl = authState.currentServerUrl,
                serverStatus = authState.serverStatus,
                isLoggedIn = true,
                onSelectThemeMode = { mode ->
                    prefsScope.launch { container.sessionManager.saveThemeMode(mode) }
                },
                onSelectLanguage = { lang ->
                    prefsScope.launch { container.sessionManager.saveLanguage(lang) }
                },
                onSaveServerUrl = authViewModel::updateServerUrl,
                onResetServerUrl = authViewModel::resetServerUrl,
                onTestConnection = authViewModel::testServerConnection,
                onLogout = authViewModel::logout,
                onBack = { nav.popBackStack() }
            )
                }
            }
        }
    }
}

@Composable
private inline fun <reified VM : ViewModel> sessionViewModel(
    nav: NavController,
    entry: NavBackStackEntry,
    factory: ViewModelProvider.Factory
): VM {
    val session = remember(entry) { nav.getBackStackEntry(Routes.SESSION) }
    return viewModel(viewModelStoreOwner = session, factory = factory)
}

private fun AppContainer.homeFactory() =
    HomeViewModel.Factory(reportRepository, areaAlertRepository, sessionManager)

private fun AppContainer.mapFactory() = MapViewModel.Factory(reportRepository, sessionManager)

@Composable
private fun SplashCheckingView() {
    val colors = PothShebaTheme.colors
    val strings = PothShebaTheme.strings

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.canvasBackground),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            PothShebaLogoMark(size = 140.dp, cornerRadius = 30.dp)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = strings.appName,
                style = MaterialTheme.typography.headlineLarge,
                color = colors.textPrimary
            )
            Text(
                text = strings.taglineDhaka,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textSecondary
            )
            Spacer(modifier = Modifier.height(10.dp))
            CircularProgressIndicator(color = colors.accentPrimary)
        }
    }
}
