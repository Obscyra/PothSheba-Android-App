package com.example.pothsheba.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import com.example.pothsheba.core.storage.AppLanguage
import com.example.pothsheba.core.storage.ThemeMode
import com.example.pothsheba.data.model.AdvisoryLevel
import com.example.pothsheba.data.model.AlertType
import com.example.pothsheba.data.model.ReportStatus
import com.example.pothsheba.data.model.ReportType
import com.example.pothsheba.data.model.Severity

@Immutable
data class AppStrings(
    val language: AppLanguage,
    val appName: String,
    val taglineDhaka: String,

    // Navigation & Bottom Bar
    val tabHome: String,
    val tabMap: String,
    val tabMyReports: String,
    val tabAlerts: String,
    val fabReport: String,
    val newReportDesc: String,
    val back: String,
    val retry: String,

    // Auth - Login
    val welcomeBack: String,
    val signInSubtitle: String,
    val emailOrPhone: String,
    val password: String,
    val hidePassword: String,
    val showPassword: String,
    val signIn: String,
    val signingIn: String,
    val demoCitizen: String,
    val createAccount: String,
    val hideServerOverride: String,
    val serverPrefix: String,
    val debugServerBaseUrl: String,
    val production: String,
    val applyUrl: String,

    // Auth - Register
    val citizenRegistration: String,
    val createCitizenAccount: String,
    val registerSubtitle: String,
    val fullName: String,
    val emailOrLoginId: String,
    val phoneOptional: String,
    val selectDhakaZoneOptional: String,
    val homeZone: String,
    val noZonePreference: String,
    val passwordMinChars: String,
    val creatingAccount: String,

    // Home
    val defaultCitizenName: String,
    val dhakaCivicNetwork: String,
    val profileAndAccount: String,
    val settings: String,
    val reportCivicIssueTitle: String,
    val reportCivicIssueSubtitle: String,
    val accidentHazardTitle: String,
    val accidentHazardSubtitle: String,
    val reportIssueHeroTitle: String,
    val reportIssueHeroSubtitle: String,
    val myActivity: String,
    val total: String,
    val pending: String,
    val inReview: String,
    val resolved: String,
    val rejected: String,
    val communityAwarenessFeed: String,
    val noReportsYet: String,
    val noReportsSubtitle: String,
    val pothshebaCitizen: String,
    val allDhakaZones: String,
    val zoneLabel: String,
    val signOut: String,

    // Map
    val filterAll: String,
    val filterCivicIssues: String,
    val filterAccidentsHazards: String,
    val filterHighCritical: String,
    val refreshMap: String,
    val legendLow: String,
    val legendMed: String,
    val legendHigh: String,
    val legendCrit: String,
    val viewFullDetails: String,
    val dhaka: String,
    val dhakaZone: String,
    val zoomIn: String,
    val zoomOut: String,
    val myLocation: String,
    val centerOnPin: String,
    val noFilteredMapReports: String,
    val showAllReports: String,
    val osmAttributionShort: String,

    // My Reports
    val myReportsTitle: String,
    val noMatchingReports: String,
    val noMatchingReportsSubtitle: String,

    // Alerts & Weather
    val alertsAndWeather: String,
    val filterAccidents: String,
    val filterHazards: String,
    val filterWeather: String,
    val noActiveAlerts: String,
    val noActiveAlertsSubtitle: String,
    val allDhaka: String,
    val dhakaRoadWeather: String,

    // Report Detail
    val reportDetails: String,
    val reportNotFound: String,
    val aiVisionAssessment: String,
    val adminVerified: String,
    val aiEstimate: String,
    val predictedCategory: String,
    val confidenceScore: String,
    val adminNote: String,
    val statusHistoryTimeline: String,
    val systemUser: String,

    // Submit Report
    val submitRoadReport: String,
    val stepReportType: String,
    val stepPhotoEvidence: String,
    val readyForAi: String,
    val retake: String,
    val replace: String,
    val takePhoto: String,
    val gallery: String,
    val stepIncidentLocation: String,
    val dhakaDefaultSuffix: String,
    val gpsPinSuffix: String,
    val locating: String,
    val useGps: String,
    val mapPickerHint: String,
    val dhakaAreaZone: String,
    val autoDetectNearestZone: String,
    val stepCategoryDescription: String,
    val autoDetectWithAi: String,
    val describeRoadIssue: String,
    val describePlaceholder: String,
    val submitAndAnalyze: String,
    val submitReportAction: String,
    val stepPhotoSimple: String,
    val stepDetailsSimple: String,
    val stepLocationSimple: String,
    val aiAnalyzingPhoto: String,
    val aiDetectedIssue: String,
    val aiDraftReadyHint: String,
    val refineDescriptionLabel: String,
    val refineDescriptionPlaceholder: String,
    val reanalyzeWithAi: String,
    val useAiDraft: String,
    val aiAnalysisFailedHint: String,
    val aiPhotoDeclinedTitle: String,
    val aiPhotoDeclinedHint: String,
    val retryAi: String,
    val autoZoneApplied: String,
    val analyzingRoadEvidence: String,
    val analyzingSubtitle: String,
    val submittingReportTitle: String,
    val submittingReportSubtitle: String,
    val reportSubmittedTitle: String,
    val trackingCodeLabel: String,
    val instantAiAssessment: String,
    val modelConfidence: String,
    val viewFullReport: String,
    val backToHome: String,
    val selectedReportPin: String,

    // Settings
    val settingsTitle: String,
    val appearanceSection: String,
    val themeModeTitle: String,
    val themeModeSubtitle: String,
    val themeSystem: String,
    val themeLight: String,
    val themeDark: String,
    val languageSection: String,
    val appLanguageTitle: String,
    val appLanguageSubtitle: String,
    val accountSection: String,
    val guestUser: String,
    val signInRequiredNote: String,
    val mapAndStorageSection: String,
    val mapPreloadTitle: String,
    val mapPreloadSubtitle: String,
    val preloadMapNow: String,
    val preloadingMapLabel: String,
    val mapDataSavedReady: String,
    val clearMapCacheTitle: String,
    val mapCacheCleared: String,
    val serverSection: String,
    val serverUrlTitle: String,
    val testConnection: String,
    val testingConnection: String,
    val serverOnline: String,
    val serverOffline: String,
    val cameraLaunchFailed: String,
    val cameraResultMissing: String,
    val resetToDefault: String,
    val save: String,
    val cancel: String,
    val aboutSection: String,
    val appVersionTitle: String,
    val mapAttributionTitle: String,
    val mapAttributionSubtitle: String,
    val aboutDescription: String
) {
    fun serverConnectedMs(ms: Long): String = when (language) {
        AppLanguage.ENGLISH -> "Connected • ${ms}ms"
        AppLanguage.BENGALI -> "সংযুক্ত • ${ms}ms"
    }

    fun helloUser(name: String): String = when (language) {
        AppLanguage.ENGLISH -> "Hello, $name"
        AppLanguage.BENGALI -> "স্বাগতম, $name"
    }

    fun zoneHeader(areaName: String): String = when (language) {
        AppLanguage.ENGLISH -> "$areaName Zone • Dhaka"
        AppLanguage.BENGALI -> "$areaName জোন • ঢাকা"
    }

    fun recentCount(count: Int): String = when (language) {
        AppLanguage.ENGLISH -> "$count recent"
        AppLanguage.BENGALI -> "$count টি সাম্প্রতিক"
    }

    fun submittedCount(count: Int): String = when (language) {
        AppLanguage.ENGLISH -> "$count submitted"
        AppLanguage.BENGALI -> "$count টি জমা দেওয়া হয়েছে"
    }

    fun pinsCount(count: Int): String = when (language) {
        AppLanguage.ENGLISH -> "$count pins"
        AppLanguage.BENGALI -> "$count টি পিন"
    }

    fun humidityLabel(percent: Int): String = when (language) {
        AppLanguage.ENGLISH -> "$percent% Humidity"
        AppLanguage.BENGALI -> "$percent% আর্দ্রতা"
    }

    fun windLabel(speedKmh: Double): String = when (language) {
        AppLanguage.ENGLISH -> "$speedKmh km/h Wind"
        AppLanguage.BENGALI -> "$speedKmh কিমি/ঘঃ বাতাস"
    }

    fun cacheSizeSubtitle(sizeFormatted: String): String = when (language) {
        AppLanguage.ENGLISH -> "Saved map data: $sizeFormatted • Tap to clear"
        AppLanguage.BENGALI -> "সংরক্ষিত মানচিত্র তথ্য: $sizeFormatted • পরিষ্কার করতে ট্যাপ করুন"
    }

    fun preloadingProgress(done: Int, total: Int): String = when (language) {
        AppLanguage.ENGLISH -> "Preloading Dhaka map ($done / $total tiles)..."
        AppLanguage.BENGALI -> "ঢাকা মানচিত্র প্রিলোড হচ্ছে ($done / $total টাইলস)..."
    }

    fun themeLabel(mode: ThemeMode): String = when (mode) {
        ThemeMode.SYSTEM -> themeSystem
        ThemeMode.LIGHT -> themeLight
        ThemeMode.DARK -> themeDark
    }

    fun reportTypeLabel(type: ReportType): String = when (language) {
        AppLanguage.ENGLISH -> type.label
        AppLanguage.BENGALI -> when (type) {
            ReportType.CIVIC_ISSUE -> "নাগরিক সমস্যা"
            ReportType.ACCIDENT -> "দুর্ঘটনা"
            ReportType.HAZARD -> "বিপদ"
        }
    }

    fun severityLabel(severity: Severity): String = when (language) {
        AppLanguage.ENGLISH -> severity.label
        AppLanguage.BENGALI -> when (severity) {
            Severity.LOW -> "কম"
            Severity.MEDIUM -> "মাঝারি"
            Severity.HIGH -> "উচ্চ"
            Severity.CRITICAL -> "জরুরি"
        }
    }

    fun statusLabel(status: ReportStatus): String = when (language) {
        AppLanguage.ENGLISH -> status.label
        AppLanguage.BENGALI -> when (status) {
            ReportStatus.PENDING -> "অপেক্ষমাণ"
            ReportStatus.IN_REVIEW -> "পর্যালোচনাধীন"
            ReportStatus.RESOLVED -> "সমাধানকৃত"
            ReportStatus.REJECTED -> "প্রত্যাখ্যাত"
        }
    }

    fun alertTypeLabel(type: AlertType): String = when (language) {
        AppLanguage.ENGLISH -> type.label
        AppLanguage.BENGALI -> when (type) {
            AlertType.ACCIDENT -> "দুর্ঘটনা"
            AlertType.HAZARD -> "বিপদ"
            AlertType.WEATHER -> "আবহাওয়া"
        }
    }

    fun advisoryLabel(level: AdvisoryLevel): String = when (language) {
        AppLanguage.ENGLISH -> level.label
        AppLanguage.BENGALI -> when (level) {
            AdvisoryLevel.NORMAL -> "স্বাভাবিক"
            AdvisoryLevel.CAUTION -> "সতর্কতা"
            AdvisoryLevel.WARNING -> "সাবধানবাণী"
        }
    }

    fun categoryLabel(category: String): String = when (language) {
        AppLanguage.ENGLISH -> category
        AppLanguage.BENGALI -> when (category) {
            "Pothole" -> "গর্ত (পটহোল)"
            "Damaged Road" -> "ক্ষতিগ্রস্ত রাস্তা"
            "Garbage" -> "আবর্জনা"
            "Illegal Dumping" -> "অবৈধ বর্জ্য ফেলা"
            "Road Accident" -> "সড়ক দুর্ঘটনা"
            "Waterlogging" -> "জলাবদ্ধতা"
            "Road Hazard" -> "সড়ক ঝুঁকি"
            else -> category
        }
    }
}

val EnglishStrings = AppStrings(
    language = AppLanguage.ENGLISH,
    appName = "PothSheba",
    taglineDhaka = "Civic Road Safety • Dhaka",

    tabHome = "Home",
    tabMap = "Map",
    tabMyReports = "My Reports",
    tabAlerts = "Alerts",
    fabReport = "Report",
    newReportDesc = "New Report",
    back = "Back",
    retry = "Retry",

    welcomeBack = "Welcome Back",
    signInSubtitle = "Sign in to report & track road issues",
    emailOrPhone = "Email or Phone",
    password = "Password",
    hidePassword = "Hide password",
    showPassword = "Show password",
    signIn = "Sign In",
    signingIn = "Signing In...",
    demoCitizen = "Demo Citizen",
    createAccount = "Create Account",
    hideServerOverride = "Hide Server Override",
    serverPrefix = "Server:",
    debugServerBaseUrl = "Debug Server Base URL",
    production = "Production",
    applyUrl = "Apply URL",

    citizenRegistration = "Citizen Registration",
    createCitizenAccount = "Create Citizen Account",
    registerSubtitle = "Join PothSheba to report potholes, hazards, and road accidents across Dhaka.",
    fullName = "Full Name",
    emailOrLoginId = "Email or Login Identifier",
    phoneOptional = "Phone Number (Optional)",
    selectDhakaZoneOptional = "Select Dhaka Zone (Optional)",
    homeZone = "Home Zone",
    noZonePreference = "No Zone Preference",
    passwordMinChars = "Password (min 6 chars)",
    creatingAccount = "Creating Account...",

    defaultCitizenName = "Citizen",
    dhakaCivicNetwork = "Dhaka Civic Network",
    profileAndAccount = "Profile & Account",
    settings = "Settings",
    reportCivicIssueTitle = "Report Civic Issue",
    reportCivicIssueSubtitle = "Pothole, Road Damage, Garbage",
    accidentHazardTitle = "Accident / Hazard",
    accidentHazardSubtitle = "Urgent road incident",
    reportIssueHeroTitle = "Report a Road Issue",
    reportIssueHeroSubtitle = "Take a photo — AI detects the issue & fills details",
    myActivity = "My Activity",
    total = "Total",
    pending = "Pending",
    inReview = "In Review",
    resolved = "Resolved",
    rejected = "Rejected",
    communityAwarenessFeed = "Community Awareness Feed",
    noReportsYet = "No reports yet",
    noReportsSubtitle = "Recent road reports submitted across Dhaka will appear here.",
    pothshebaCitizen = "PothSheba Citizen",
    allDhakaZones = "All Dhaka Zones",
    zoneLabel = "Zone",
    signOut = "Sign Out",

    filterAll = "All",
    filterCivicIssues = "Civic Issues",
    filterAccidentsHazards = "Accidents & Hazards",
    filterHighCritical = "High / Critical",
    refreshMap = "Refresh map",
    legendLow = "Low",
    legendMed = "Med",
    legendHigh = "High",
    legendCrit = "Crit",
    viewFullDetails = "View Full Details",
    dhaka = "Dhaka",
    dhakaZone = "Dhaka Zone",
    zoomIn = "Zoom in",
    zoomOut = "Zoom out",
    myLocation = "My location",
    centerOnPin = "Center on pin",
    noFilteredMapReports = "No reports match this filter",
    showAllReports = "Show All",
    osmAttributionShort = "© OpenStreetMap",

    myReportsTitle = "My Reports",
    noMatchingReports = "No matching reports",
    noMatchingReportsSubtitle = "Tap + Report below to capture a pothole, hazard, or road incident.",

    alertsAndWeather = "Alerts & Weather",
    filterAccidents = "Accidents",
    filterHazards = "Hazards",
    filterWeather = "Weather",
    noActiveAlerts = "No active alerts",
    noActiveAlertsSubtitle = "City-wide and zone-specific road alerts will appear here.",
    allDhaka = "All Dhaka",
    dhakaRoadWeather = "DHAKA ROAD WEATHER",

    reportDetails = "Report Details",
    reportNotFound = "Report not found.",
    aiVisionAssessment = "AI Vision Assessment",
    adminVerified = "Admin Verified",
    aiEstimate = "AI Estimate",
    predictedCategory = "Predicted Category",
    confidenceScore = "Confidence Score",
    adminNote = "Admin Note",
    statusHistoryTimeline = "Status History Timeline",
    systemUser = "System",

    submitRoadReport = "Submit Road Report",
    stepReportType = "1. Report Type",
    stepPhotoEvidence = "2. Photo Evidence",
    readyForAi = "Ready for AI",
    retake = "Retake",
    replace = "Replace",
    takePhoto = "Take Photo",
    gallery = "Gallery",
    stepIncidentLocation = "3. Incident Location",
    dhakaDefaultSuffix = "(Dhaka Default)",
    gpsPinSuffix = "(GPS / Pin)",
    locating = "Locating...",
    useGps = "Use GPS",
    mapPickerHint = "Tap on the map or drag the green pin to adjust the exact road spot.",
    dhakaAreaZone = "Dhaka Area Zone",
    autoDetectNearestZone = "Auto-detect nearest Dhaka zone",
    stepCategoryDescription = "4. Category & Description",
    autoDetectWithAi = "Auto-Detect with AI",
    describeRoadIssue = "Describe the road issue",
    describePlaceholder = "e.g., Deep pothole blocking left lane near Mirpur-10 metro pillar...",
    submitAndAnalyze = "Submit & Analyze with AI",
    submitReportAction = "Submit Report",
    stepPhotoSimple = "1. Take or Choose a Photo",
    stepDetailsSimple = "2. Issue & Description",
    stepLocationSimple = "3. Pin Location",
    aiAnalyzingPhoto = "AI is identifying the issue & writing a draft...",
    aiDetectedIssue = "AI Detected",
    aiDraftReadyHint = "AI drafted this from your photo. You can edit or add details below.",
    refineDescriptionLabel = "Description (Editable)",
    refineDescriptionPlaceholder = "Describe the road issue or add details...",
    reanalyzeWithAi = "Re-analyze",
    useAiDraft = "Use AI Draft",
    aiAnalysisFailedHint = "AI couldn't analyze this photo right now. Please type a short description.",
    aiPhotoDeclinedTitle = "Photo Not Accepted as Road Issue",
    aiPhotoDeclinedHint = "Please retake or upload a clear photo showing a road pothole, damage, hazard, accident, waterlogging, or garbage.",
    retryAi = "Retry AI",
    autoZoneApplied = "Dhaka zone will be matched automatically from your pin.",
    analyzingRoadEvidence = "Analyzing Road Evidence",
    analyzingSubtitle = "Uploading evidence & running NVIDIA AI analysis...",
    submittingReportTitle = "Submitting Report",
    submittingReportSubtitle = "Uploading photo & saving your report...",
    reportSubmittedTitle = "Report Submitted!",
    trackingCodeLabel = "TRACKING CODE",
    instantAiAssessment = "Instant AI Assessment",
    modelConfidence = "Model Confidence",
    viewFullReport = "View Full Report",
    backToHome = "Back to Home",
    selectedReportPin = "Selected Report Pin",

    settingsTitle = "Settings",
    appearanceSection = "Appearance",
    themeModeTitle = "Theme",
    themeModeSubtitle = "Choose light, dark, or match your device",
    themeSystem = "System",
    themeLight = "Light",
    themeDark = "Dark",
    languageSection = "Language",
    appLanguageTitle = "App Language",
    appLanguageSubtitle = "Switch between English and বাংলা",
    accountSection = "Account",
    guestUser = "Not signed in",
    signInRequiredNote = "Sign in to manage your civic profile and reports.",
    mapAndStorageSection = "Map & Storage",
    mapPreloadTitle = "Preload & Save Offline Map",
    mapPreloadSubtitle = "Save Dhaka map tiles locally so the app reuses saved map data on startup",
    preloadMapNow = "Preload Map",
    preloadingMapLabel = "Preloading...",
    mapDataSavedReady = "Dhaka map saved for instant offline & startup reuse",
    clearMapCacheTitle = "Clear Saved Map Data",
    mapCacheCleared = "Saved map data cleared",
    serverSection = "Server & Network",
    serverUrlTitle = "API Server URL",
    testConnection = "Test Connection",
    testingConnection = "Testing...",
    serverOnline = "Server Online",
    serverOffline = "Server Unreachable",
    cameraLaunchFailed = "No camera app available or permission denied.",
    cameraResultMissing = "Camera photo could not be retrieved. Please try again.",
    resetToDefault = "Reset Default",
    save = "Save",
    cancel = "Cancel",
    aboutSection = "About",
    appVersionTitle = "App Version",
    mapAttributionTitle = "Map Data",
    mapAttributionSubtitle = "© OpenStreetMap contributors",
    aboutDescription = "PothSheba • Civic Road Safety & Incident Reporting for Dhaka"
)

val BengaliStrings = AppStrings(
    language = AppLanguage.BENGALI,
    appName = "পথসেবা",
    taglineDhaka = "নাগরিক সড়ক নিরাপত্তা • ঢাকা",

    tabHome = "হোম",
    tabMap = "মানচিত্র",
    tabMyReports = "আমার রিপোর্ট",
    tabAlerts = "সতর্কতা",
    fabReport = "রিপোর্ট",
    newReportDesc = "নতুন রিপোর্ট",
    back = "ফিরে যান",
    retry = "আবার চেষ্টা করুন",

    welcomeBack = "স্বাগতম",
    signInSubtitle = "সড়কের সমস্যা জানাতে ও ট্র্যাক করতে সাইন ইন করুন",
    emailOrPhone = "ইমেইল বা ফোন নম্বর",
    password = "পাসওয়ার্ড",
    hidePassword = "পাসওয়ার্ড লুকান",
    showPassword = "পাসওয়ার্ড দেখুন",
    signIn = "সাইন ইন",
    signingIn = "সাইন ইন হচ্ছে...",
    demoCitizen = "ডেমো নাগরিক",
    createAccount = "অ্যাকাউন্ট তৈরি করুন",
    hideServerOverride = "সার্ভার সেটিংস লুকান",
    serverPrefix = "সার্ভার:",
    debugServerBaseUrl = "সার্ভার বেস URL",
    production = "প্রোডাকশন",
    applyUrl = "URL প্রয়োগ করুন",

    citizenRegistration = "নাগরিক নিবন্ধন",
    createCitizenAccount = "নাগরিক অ্যাকাউন্ট তৈরি করুন",
    registerSubtitle = "ঢাকার রাস্তার গর্ত, ঝুঁকি ও দুর্ঘটনা জানাতে পথসেবায় যোগ দিন।",
    fullName = "পুরো নাম",
    emailOrLoginId = "ইমেইল বা লগইন আইডি",
    phoneOptional = "ফোন নম্বর (ঐচ্ছিক)",
    selectDhakaZoneOptional = "ঢাকার জোন নির্বাচন করুন (ঐচ্ছিক)",
    homeZone = "নিজস্ব জোন",
    noZonePreference = "কোনো জোন নির্ধারিত নয়",
    passwordMinChars = "পাসওয়ার্ড (কমপক্ষে ৬ অক্ষর)",
    creatingAccount = "অ্যাকাউন্ট তৈরি হচ্ছে...",

    defaultCitizenName = "নাগরিক",
    dhakaCivicNetwork = "ঢাকা নাগরিক নেটওয়ার্ক",
    profileAndAccount = "প্রোফাইল ও অ্যাকাউন্ট",
    settings = "সেটিংস",
    reportCivicIssueTitle = "নাগরিক সমস্যা জানান",
    reportCivicIssueSubtitle = "গর্ত, ভাঙা রাস্তা, আবর্জনা",
    accidentHazardTitle = "দুর্ঘটনা / ঝুঁকি",
    accidentHazardSubtitle = "জরুরি সড়ক ঘটনা",
    reportIssueHeroTitle = "সড়কের সমস্যা রিপোর্ট করুন",
    reportIssueHeroSubtitle = "ছবি তুলুন — AI সমস্যার ধরন ও বিবরণ লিখে দেবে",
    myActivity = "আমার কার্যক্রম",
    total = "মোট",
    pending = "অপেক্ষমাণ",
    inReview = "পর্যালোচনায়",
    resolved = "সমাধান",
    rejected = "প্রত্যাখ্যাত",
    communityAwarenessFeed = "কমিউনিটি সচেতনতা ফিড",
    noReportsYet = "এখনো কোনো রিপোর্ট নেই",
    noReportsSubtitle = "ঢাকা জুড়ে জমা দেওয়া সাম্প্রতিক সড়ক রিপোর্ট এখানে দেখা যাবে।",
    pothshebaCitizen = "পথসেবা নাগরিক",
    allDhakaZones = "সকল ঢাকা জোন",
    zoneLabel = "জোন",
    signOut = "সাইন আউট",

    filterAll = "সব",
    filterCivicIssues = "নাগরিক সমস্যা",
    filterAccidentsHazards = "দুর্ঘটনা ও ঝুঁকি",
    filterHighCritical = "উচ্চ / জরুরি",
    refreshMap = "মানচিত্র রিফ্রেশ করুন",
    legendLow = "কম",
    legendMed = "মাঝারি",
    legendHigh = "উচ্চ",
    legendCrit = "জরুরি",
    viewFullDetails = "বিস্তারিত দেখুন",
    dhaka = "ঢাকা",
    dhakaZone = "ঢাকা জোন",
    zoomIn = "জুম ইন",
    zoomOut = "জুম আউট",
    myLocation = "আমার অবস্থান",
    centerOnPin = "পিনে কেন্দ্র করুন",
    noFilteredMapReports = "এই ফিল্টারে কোনো রিপোর্ট নেই",
    showAllReports = "সব দেখুন",
    osmAttributionShort = "© OpenStreetMap",

    myReportsTitle = "আমার রিপোর্ট",
    noMatchingReports = "কোনো রিপোর্ট পাওয়া যায়নি",
    noMatchingReportsSubtitle = "গর্ত, ঝুঁকি বা দুর্ঘটনার ছবি তুলে রিপোর্ট করতে নিচের + রিপোর্ট বাটনে ট্যাপ করুন।",

    alertsAndWeather = "সতর্কতা ও আবহাওয়া",
    filterAccidents = "দুর্ঘটনা",
    filterHazards = "ঝুঁকি",
    filterWeather = "আবহাওয়া",
    noActiveAlerts = "কোনো সক্রিয় সতর্কতা নেই",
    noActiveAlertsSubtitle = "শহর ও জোনভিত্তিক সড়ক সতর্কতা এখানে দেখা যাবে।",
    allDhaka = "সারা ঢাকা",
    dhakaRoadWeather = "ঢাকা সড়ক আবহাওয়া",

    reportDetails = "রিপোর্টের বিবরণ",
    reportNotFound = "রিপোর্ট পাওয়া যায়নি।",
    aiVisionAssessment = "AI ভিশন মূল্যায়ন",
    adminVerified = "অ্যাডমিন যাচাইকৃত",
    aiEstimate = "AI অনুমান",
    predictedCategory = "অনুমিত ধরন",
    confidenceScore = "নিশ্চয়তা স্কোর",
    adminNote = "অ্যাডমিন নোট",
    statusHistoryTimeline = "অবস্থার ইতিহাস",
    systemUser = "সিস্টেম",

    submitRoadReport = "সড়ক রিপোর্ট জমা দিন",
    stepReportType = "১. রিপোর্টের ধরন",
    stepPhotoEvidence = "২. ছবির প্রমাণ",
    readyForAi = "AI এর জন্য প্রস্তুত",
    retake = "পুনরায় তুলুন",
    replace = "পরিবর্তন করুন",
    takePhoto = "ছবি তুলুন",
    gallery = "গ্যালারি",
    stepIncidentLocation = "৩. ঘটনার অবস্থান",
    dhakaDefaultSuffix = "(ঢাকা ডিফল্ট)",
    gpsPinSuffix = "(GPS / পিন)",
    locating = "অবস্থান খোঁজা হচ্ছে...",
    useGps = "GPS ব্যবহার করুন",
    mapPickerHint = "সঠিক স্থান নির্ধারণ করতে মানচিত্রে ট্যাপ করুন বা সবুজ পিন সরান।",
    dhakaAreaZone = "ঢাকা এলাকা জোন",
    autoDetectNearestZone = "নিকটতম ঢাকা জোন স্বয়ংক্রিয়ভাবে শনাক্ত করুন",
    stepCategoryDescription = "৪. ধরন ও বিবরণ",
    autoDetectWithAi = "AI দিয়ে স্বয়ংক্রিয় শনাক্তকরণ",
    describeRoadIssue = "সমস্যার বিবরণ লিখুন",
    describePlaceholder = "যেমন: মিরপুর-১০ মেট্রো পিলারের কাছে বাম লেনে গভীর গর্ত...",
    submitAndAnalyze = "জমা দিন ও AI বিশ্লেষণ করুন",
    submitReportAction = "রিপোর্ট জমা দিন",
    stepPhotoSimple = "১. ছবি তুলুন বা বাছাই করুন",
    stepDetailsSimple = "২. সমস্যা ও বিবরণ",
    stepLocationSimple = "৩. অবস্থান নির্ধারণ করুন",
    aiAnalyzingPhoto = "AI ছবি দেখে সমস্যা শনাক্ত ও বিবরণ তৈরি করছে...",
    aiDetectedIssue = "AI শনাক্তকৃত",
    aiDraftReadyHint = "AI আপনার ছবি থেকে এটি লিখেছে। চাইলে নিচে পরিবর্তন বা যোগ করতে পারেন।",
    refineDescriptionLabel = "বিবরণ (সম্পাদনাযোগ্য)",
    refineDescriptionPlaceholder = "সড়কের সমস্যা সম্পর্কে লিখুন বা বিস্তারিত যোগ করুন...",
    reanalyzeWithAi = "পুনরায় বিশ্লেষণ",
    useAiDraft = "AI বিবরণ ব্যবহার করুন",
    aiAnalysisFailedHint = "এখন AI ছবিটি বিশ্লেষণ করতে পারেনি। অনুগ্রহ করে সংক্ষিপ্ত বিবরণ লিখুন।",
    aiPhotoDeclinedTitle = "ছবিটি সড়ক সমস্যা হিসেবে গ্রহণযোগ্য নয়",
    aiPhotoDeclinedHint = "অনুগ্রহ করে গর্ত, ভাঙা রাস্তা, ঝুঁকি, দুর্ঘটনা, জলাবদ্ধতা বা আবর্জনার স্পষ্ট ছবি তুলে আপলোড করুন।",
    retryAi = "আবার AI চেষ্টা",
    autoZoneApplied = "আপনার পিন থেকে ঢাকার জোন স্বয়ংক্রিয়ভাবে নির্ধারিত হবে।",
    analyzingRoadEvidence = "ছবি বিশ্লেষণ করা হচ্ছে",
    analyzingSubtitle = "প্রমাণ আপলোড ও AI বিশ্লেষণ চলছে...",
    submittingReportTitle = "রিপোর্ট জমা হচ্ছে",
    submittingReportSubtitle = "ছবি আপলোড ও আপনার রিপোর্ট সংরক্ষণ করা হচ্ছে...",
    reportSubmittedTitle = "রিপোর্ট জমা হয়েছে!",
    trackingCodeLabel = "ট্র্যাকিং কোড",
    instantAiAssessment = "তাৎক্ষণিক AI মূল্যায়ন",
    modelConfidence = "মডেল নিশ্চয়তা",
    viewFullReport = "সম্পূর্ণ রিপোর্ট দেখুন",
    backToHome = "হোমে ফিরে যান",
    selectedReportPin = "নির্বাচিত স্থান",

    settingsTitle = "সেটিংস",
    appearanceSection = "দৃশ্যমানতা",
    themeModeTitle = "থিম",
    themeModeSubtitle = "লাইট, ডার্ক অথবা ডিভাইস থিম নির্বাচন করুন",
    themeSystem = "সিস্টেম",
    themeLight = "লাইট",
    themeDark = "ডার্ক",
    languageSection = "ভাষা",
    appLanguageTitle = "অ্যাপের ভাষা",
    appLanguageSubtitle = "English এবং বাংলা ভাষার মধ্যে পরিবর্তন করুন",
    accountSection = "অ্যাকাউন্ট",
    guestUser = "সাইন ইন করা নেই",
    signInRequiredNote = "আপনার প্রোফাইল ও রিপোর্ট পরিচালনা করতে সাইন ইন করুন।",
    mapAndStorageSection = "মানচিত্র ও স্টোরেজ",
    mapPreloadTitle = "অফলাইন মানচিত্র প্রিলোড ও সংরক্ষণ",
    mapPreloadSubtitle = "শুরুতে পুনরায় ডাউনলোড না করে সংরক্ষিত ঢাকা মানচিত্র ব্যবহার করুন",
    preloadMapNow = "মানচিত্র প্রিলোড",
    preloadingMapLabel = "প্রিলোড হচ্ছে...",
    mapDataSavedReady = "দ্রুত ও অফলাইন ব্যবহারের জন্য ঢাকা মানচিত্র সংরক্ষিত আছে",
    clearMapCacheTitle = "সংরক্ষিত মানচিত্র তথ্য মুছুন",
    mapCacheCleared = "সংরক্ষিত মানচিত্র তথ্য মুছে ফেলা হয়েছে",
    serverSection = "সার্ভার ও নেটওয়ার্ক",
    serverUrlTitle = "API সার্ভার URL",
    testConnection = "সংযোগ পরীক্ষা করুন",
    testingConnection = "পরীক্ষা চলছে...",
    serverOnline = "সার্ভার সচল",
    serverOffline = "সার্ভারে সংযোগ হচ্ছে না",
    cameraLaunchFailed = "ক্যামেরা অ্যাপ পাওয়া যায়নি বা অনুমতি বাতিল হয়েছে।",
    cameraResultMissing = "ক্যামেরার ছবি পাওয়া যায়নি। আবার চেষ্টা করুন।",
    resetToDefault = "ডিফল্ট রিসেট",
    save = "সংরক্ষণ",
    cancel = "বাতিল",
    aboutSection = "অ্যাপ সম্পর্কে",
    appVersionTitle = "অ্যাপ সংস্করণ",
    mapAttributionTitle = "মানচিত্র তথ্য",
    mapAttributionSubtitle = "© OpenStreetMap অবদানকারীবৃন্দ",
    aboutDescription = "পথসেবা • ঢাকার নাগরিক সড়ক নিরাপত্তা ও সমস্যা রিপোর্টিং"
)

val LocalAppStrings = staticCompositionLocalOf { EnglishStrings }
