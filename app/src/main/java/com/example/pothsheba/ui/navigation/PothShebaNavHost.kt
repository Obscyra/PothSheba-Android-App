package com.example.pothsheba.ui.navigation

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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.pothsheba.AppContainer
import com.example.pothsheba.core.storage.AppLanguage
import com.example.pothsheba.core.storage.ThemeMode
import com.example.pothsheba.ui.components.PothShebaLogoMark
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
    const val MAIN = "main"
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
    val mapPreloadEnabled by container.sessionManager.mapPreloadEnabledFlow
        .collectAsStateWithLifecycle(initialValue = true)
    val mapPreloadState by container.mapPreloadManager.state
        .collectAsStateWithLifecycle()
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
                        authNavController.navigate(Routes.REGISTER)
                    },
                    onOpenSettings = {
                        authNavController.navigate(Routes.SETTINGS)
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
                    mapPreloadEnabled = mapPreloadEnabled,
                    mapPreloadState = mapPreloadState,
                    onSelectThemeMode = { mode ->
                        prefsScope.launch { container.sessionManager.saveThemeMode(mode) }
                    },
                    onSelectLanguage = { lang ->
                        prefsScope.launch { container.sessionManager.saveLanguage(lang) }
                    },
                    onSaveServerUrl = authViewModel::updateServerUrl,
                    onResetServerUrl = authViewModel::resetServerUrl,
                    onTestConnection = authViewModel::testServerConnection,
                    onToggleMapPreload = { enabled ->
                        prefsScope.launch {
                            container.sessionManager.saveMapPreloadEnabled(enabled)
                            if (enabled) container.mapPreloadManager.preloadDhakaNow()
                        }
                    },
                    onPreloadMapNow = container.mapPreloadManager::preloadDhakaNow,
                    onRefreshMapStorage = container.mapPreloadManager::refreshStorageSize,
                    onClearMapCache = { container.mapPreloadManager.clearSavedTiles() },
                    onLogout = null,
                    onBack = { authNavController.popBackStack() }
                )
            }
        }
        return
    }

    // Authenticated Citizen Shell
    val mainNavController = rememberNavController()
    var selectedTab by rememberSaveable { mutableStateOf(MainTab.HOME) }

    val homeViewModel: HomeViewModel = viewModel(
        factory = HomeViewModel.Factory(
            reportRepository = container.reportRepository,
            areaAlertRepository = container.areaAlertRepository,
            sessionManager = container.sessionManager
        )
    )
    val mapViewModel: MapViewModel = viewModel(
        factory = MapViewModel.Factory(
            reportRepository = container.reportRepository,
            sessionManager = container.sessionManager
        )
    )
    val myReportsViewModel: MyReportsViewModel = viewModel(
        factory = MyReportsViewModel.Factory(container.reportRepository)
    )
    val alertsViewModel: AlertsViewModel = viewModel(
        factory = AlertsViewModel.Factory(container.areaAlertRepository)
    )

    NavHost(
        navController = mainNavController,
        startDestination = Routes.MAIN
    ) {
        composable(Routes.MAIN) {
            MainScaffold(
                selectedTab = selectedTab,
                onSelectTab = { selectedTab = it },
                onReportFabClick = {
                    mainNavController.navigate(Routes.SUBMIT)
                }
            ) {
                when (selectedTab) {
                    MainTab.HOME -> {
                        val homeState by homeViewModel.uiState.collectAsStateWithLifecycle()
                        HomeScreen(
                            uiState = homeState,
                            currentUser = authState.currentUser,
                            currentServerUrl = authState.currentServerUrl,
                            serverStatus = authState.serverStatus,
                            onRefresh = { homeViewModel.loadDashboard(isRefresh = true) },
                            onNewReport = { mainNavController.navigate(Routes.SUBMIT) },
                            onOpenAlerts = { selectedTab = MainTab.ALERTS },
                            onReportClick = { id ->
                                mainNavController.navigate(Routes.detail(id))
                            },
                            onOpenSettings = {
                                mainNavController.navigate(Routes.SETTINGS)
                            },
                            onTestConnection = authViewModel::testServerConnection,
                            onLogout = authViewModel::logout
                        )
                    }
                    MainTab.MAP -> {
                        val mapState by mapViewModel.uiState.collectAsStateWithLifecycle()
                        val mapContext = LocalContext.current
                        CommunityMapScreen(
                            uiState = mapState,
                            onSelectFilter = mapViewModel::selectFilter,
                            onSelectReport = mapViewModel::selectReport,
                            onViewportChanged = mapViewModel::updateViewport,
                            onRefresh = mapViewModel::loadReports,
                            onLocateUser = { granted, onLocated ->
                                mapViewModel.detectUserLocation(mapContext, granted, onLocated)
                            },
                            onViewDetails = { id ->
                                mainNavController.navigate(Routes.detail(id))
                            }
                        )
                    }
                    MainTab.MY_REPORTS -> {
                        val myReportsState by myReportsViewModel.uiState.collectAsStateWithLifecycle()
                        MyReportsScreen(
                            uiState = myReportsState,
                            onSelectFilter = myReportsViewModel::selectFilter,
                            onRefresh = { myReportsViewModel.loadMyReports(isRefresh = true) },
                            onReportClick = { id ->
                                mainNavController.navigate(Routes.detail(id))
                            }
                        )
                    }
                    MainTab.ALERTS -> {
                        val alertsState by alertsViewModel.uiState.collectAsStateWithLifecycle()
                        AlertsScreen(
                            uiState = alertsState,
                            onSelectFilter = alertsViewModel::selectFilter,
                            onRefresh = { alertsViewModel.loadAlerts(isRefresh = true) },
                            onRelatedReportClick = { id ->
                                mainNavController.navigate(Routes.detail(id))
                            }
                        )
                    }
                }
            }
        }

        composable(route = Routes.SUBMIT) {
            val submitViewModel: SubmitReportViewModel = viewModel(
                factory = SubmitReportViewModel.Factory(
                    reportRepository = container.reportRepository
                )
            )
            val submitState by submitViewModel.uiState.collectAsStateWithLifecycle()
            val context = LocalContext.current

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
                onBack = { mainNavController.popBackStack() },
                onViewSubmittedReport = { reportId ->
                    mainNavController.navigate(Routes.detail(reportId)) {
                        popUpTo(Routes.MAIN)
                    }
                }
            )
        }

        composable(
            route = Routes.DETAIL,
            arguments = listOf(navArgument("reportId") { type = NavType.StringType })
        ) { backStackEntry ->
            val reportId = backStackEntry.arguments?.getString("reportId") ?: "1"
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
                onBack = { mainNavController.popBackStack() }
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
                mapPreloadEnabled = mapPreloadEnabled,
                mapPreloadState = mapPreloadState,
                onSelectThemeMode = { mode ->
                    prefsScope.launch { container.sessionManager.saveThemeMode(mode) }
                },
                onSelectLanguage = { lang ->
                    prefsScope.launch { container.sessionManager.saveLanguage(lang) }
                },
                onSaveServerUrl = authViewModel::updateServerUrl,
                onResetServerUrl = authViewModel::resetServerUrl,
                onTestConnection = authViewModel::testServerConnection,
                onToggleMapPreload = { enabled ->
                    prefsScope.launch {
                        container.sessionManager.saveMapPreloadEnabled(enabled)
                        if (enabled) container.mapPreloadManager.preloadDhakaNow()
                    }
                },
                onPreloadMapNow = container.mapPreloadManager::preloadDhakaNow,
                onRefreshMapStorage = container.mapPreloadManager::refreshStorageSize,
                onClearMapCache = { container.mapPreloadManager.clearSavedTiles() },
                onLogout = {
                    mainNavController.popBackStack()
                    authViewModel.logout()
                },
                onBack = { mainNavController.popBackStack() }
            )
        }
    }
}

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
