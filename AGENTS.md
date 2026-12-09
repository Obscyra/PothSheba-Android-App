# AGENTS.md — PothSheba Android Client Memory

Citizen Android app (Kotlin, Jetpack Compose, Material 3, Retrofit + OkHttp, Coil, osmdroid) for PothSheba Bangladesh.
- **Repo path**: `/mnt/f/PothSheba/PothSheba_Android_App`
- **Paired backend repo**: `/home/magnum/PothSheba` (Next.js 15 + Prisma, `API_CONTRACT.md`)
- **Default API base URL**: `https://pothsheba.vercel.app/` (`core/config/ApiConfig.kt`)

---

## Build & Test (from WSL)
```bash
cd /mnt/c && cmd.exe /c "set JAVA_HOME=C:\Program Files\Android\Android Studio\jbr&& cd /d F:\PothSheba\PothSheba_Android_App&& gradlew.bat --no-daemon --console=plain testDebugUnitTest" < /dev/null
```
- `local.properties` points `sdk.dir` to `C:\Users\magnum\AppData\Local\Android\Sdk`.
- Release APKs live in `release/` (update/rebuild APK when shipping changes to devices).

---

## Key File Map
- `core/config/ApiConfig.kt` — Base URL defaults (`DEFAULT_BASE_URL`), LAN/localhost normalization, `ALLOWED_CATEGORIES`.
- `core/network/PothShebaApi.kt` — Retrofit endpoints (`api/ai/analyze`, `api/reports`, `api/auth/*`, `api/areas`, `api/alerts`, `api/stats`).
- `core/network/NetworkModule.kt` — IPv4-first DNS, Bearer auth interceptor, transient GET retries, 90s read timeout, dedicated Coil `ImageLoader` OkHttp client.
- `core/util/ImageUtils.kt` — EXIF orientation fix, downscale max width `1024px`, JPEG compression (`78` quality, capped at `1.4 MB`), outputs `data:image/jpeg;base64,...`.
- `data/model/ApiModels.kt` — All request/response DTOs (`AnalyzeImageResponse`, `CreateReportRequest`, `ReportDto`, `AiAssessmentDto`, enums).
- `data/repository/ReportRepository.kt` — Calls `analyzeIssueImage` and `createReport`.
- `ui/screens/submit/SubmitReportViewModel.kt` — Photo selection -> image compression -> `POST /api/ai/analyze` -> auto-fills `description` with AI `reasoning` -> stores `aiPreview` (with `analysisToken`) -> submits `CreateReportRequest`.
- `ui/screens/submit/SubmitReportScreen.kt` — Capture/gallery picker, live AI status card, editable description, OSM pin map, submitting modal, and `SubmissionConfirmationScreen`.
- `ui/screens/reports/ReportDetailScreen.kt` — Displays report details, AI Vision Assessment, status timeline.
- `ui/theme/AppStrings.kt` — All UI strings in `EnglishStrings` and `BengaliStrings`.

---

## Submit & AI Flow Invariants
1. **Live AI Preview**: Picking/taking a photo triggers `analyzeIssueImage(base64)`.
   - Valid issue: auto-fills `description` (unless `hasUserEditedDescription` is true) and stores `aiPreview` (including `analysisToken`).
   - Declined photo (`declined == true` or `!isValidIssue`): clears `aiPreview` / `aiDraftText` (and clears `description` if user hadn't edited it) and shows the rejection warning.
2. **Avoid Duplicate AI Analysis on Submit**:
   - If `uiState.aiPreview != null && !uiState.isAnalyzingAi`, `submitReport()` sends `analysisToken = state.aiPreview.analysisToken` in `CreateReportRequest` so the backend skips re-running NVIDIA NIM.
   - The blocking submit `Dialog` checks `hasPrecomputedAi = uiState.aiPreview != null && !uiState.isAnalyzingAi` and shows `submittingReportTitle` / `submittingReportSubtitle` instead of `analyzingRoadEvidence` / `analyzingSubtitle`.
   - If the user taps Submit while `isAnalyzingAi` is still running, `aiAnalysisJob` is cancelled and `analysisToken = null` so the server runs fresh analysis.
3. **Bilingual Strings**: Always add new user-facing UI strings to `AppStrings`, `EnglishStrings`, and `BengaliStrings` in `ui/theme/AppStrings.kt`.
