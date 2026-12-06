package com.example.pothsheba.ui.screens.submit

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BrokenImage
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import coil.compose.SubcomposeAsyncImage
import com.example.pothsheba.core.util.ImageUtils
import com.example.pothsheba.data.model.CreateReportResponse
import com.example.pothsheba.data.model.parseModelResult
import com.example.pothsheba.ui.components.CivicCard
import com.example.pothsheba.ui.components.OsmPinPickerMap
import com.example.pothsheba.ui.components.SeverityBadge
import com.example.pothsheba.ui.components.SolidTextField
import com.example.pothsheba.ui.theme.CivicNavy
import com.example.pothsheba.ui.theme.PothShebaTheme
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubmitReportScreen(
    uiState: SubmitReportUiState,
    onDescriptionChange: (String) -> Unit,
    onApplyAiDraft: () -> Unit,
    onReanalyzePhoto: () -> Unit,
    onPinMoved: (Double, Double) -> Unit,
    onDetectLocation: (Boolean) -> Unit,
    onPendingCameraUri: (Uri?) -> Unit,
    onImagePicked: (Uri) -> Unit,
    onImageError: (String) -> Unit,
    onClearImage: () -> Unit,
    onSubmit: () -> Unit,
    onBack: () -> Unit,
    onViewSubmittedReport: (Int) -> Unit
) {
    val colors = PothShebaTheme.colors
    val strings = PothShebaTheme.strings
    val context = LocalContext.current

    // Persist camera output URI across Activity recreation / low-memory camera kills
    var savedCameraUriString by rememberSaveable { mutableStateOf<String?>(null) }

    val takePictureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val uriStr = savedCameraUriString ?: uiState.pendingCameraUriString
        val captured = uriStr?.let { runCatching { it.toUri() }.getOrNull() }
        savedCameraUriString = null
        onPendingCameraUri(null)
        if (success) {
            if (captured != null) {
                onImagePicked(captured)
            } else {
                onImageError(strings.cameraResultMissing)
            }
        }
    }

    fun launchCamera() {
        runCatching {
            val uri = ImageUtils.createCameraImageUri(context)
            savedCameraUriString = uri.toString()
            onPendingCameraUri(uri)
            takePictureLauncher.launch(uri)
        }.onFailure {
            savedCameraUriString = null
            onPendingCameraUri(null)
            onImageError(strings.cameraLaunchFailed)
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            launchCamera()
        } else {
            onImageError(strings.cameraLaunchFailed)
        }
    }

    val pickMediaLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onImagePicked(uri)
        }
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { perms ->
        val granted = perms[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            perms[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        onDetectLocation(granted)
    }

    fun hasLocationPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
    }

    LaunchedEffect(Unit) {
        // Never replace a pin the user (or GPS) already set.
        if (!uiState.isGpsFallback) return@LaunchedEffect
        if (hasLocationPermission()) {
            onDetectLocation(true)
        } else {
            locationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    if (uiState.confirmation != null) {
        SubmissionConfirmationScreen(
            confirmation = uiState.confirmation,
            onViewReport = { onViewSubmittedReport(uiState.confirmation.report.id) },
            onDone = onBack
        )
        return
    }

    Scaffold(
        containerColor = colors.canvasBackground,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = strings.submitRoadReport,
                        style = MaterialTheme.typography.titleLarge
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = strings.back
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = colors.surfaceCard,
                    titleContentColor = colors.textPrimary,
                    navigationIconContentColor = colors.textPrimary
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .imePadding()
                .navigationBarsPadding()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (!uiState.submitError.isNullOrBlank()) {
                Surface(
                    color = colors.severityCriticalContainer,
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Text(
                        text = uiState.submitError,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.statusRejected
                    )
                }
            }

            // 1. Photo Evidence Block
            CivicCard {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = strings.stepPhotoSimple,
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.textPrimary
                        )
                        if (uiState.compressedBase64 != null) {
                            Surface(
                                color = colors.accentContainer,
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text(
                                    text = strings.readyForAi,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.onAccentContainer,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    val previewModel: Any? = uiState.selectedImageUri ?: uiState.compressedBase64
                    if (previewModel != null) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(220.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(colors.surfaceBlock)
                        ) {
                            SubcomposeAsyncImage(
                                model = previewModel,
                                contentDescription = strings.stepPhotoSimple,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop,
                                loading = {
                                    Box(
                                        modifier = Modifier.fillMaxSize(),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        CircularProgressIndicator(color = colors.accentPrimary)
                                    }
                                },
                                error = {
                                    Box(
                                        modifier = Modifier.fillMaxSize(),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.BrokenImage,
                                            contentDescription = null,
                                            tint = colors.textSecondary,
                                            modifier = Modifier.size(32.dp)
                                        )
                                    }
                                }
                            )
                            if (uiState.isCompressingImage) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(Color.Black.copy(alpha = 0.45f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CircularProgressIndicator(color = Color.White)
                                }
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            FilledTonalButton(
                                onClick = {
                                    onClearImage()
                                    if (ContextCompat.checkSelfPermission(
                                            context,
                                            Manifest.permission.CAMERA
                                        ) == PackageManager.PERMISSION_GRANTED
                                    ) {
                                        launchCamera()
                                    } else {
                                        cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.filledTonalButtonColors(
                                    containerColor = colors.surfaceBlock,
                                    contentColor = colors.textPrimary
                                )
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(strings.retake)
                            }
                            FilledTonalButton(
                                onClick = {
                                    pickMediaLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.filledTonalButtonColors(
                                    containerColor = colors.surfaceBlock,
                                    contentColor = colors.textPrimary
                                )
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PhotoLibrary,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(strings.replace)
                            }
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = {
                                    if (ContextCompat.checkSelfPermission(
                                            context,
                                            Manifest.permission.CAMERA
                                        ) == PackageManager.PERMISSION_GRANTED
                                    ) {
                                        launchCamera()
                                    } else {
                                        cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                                    }
                                },
                                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(54.dp),
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = CivicNavy,
                                    contentColor = Color.White
                                )
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CameraAlt,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(strings.takePhoto)
                            }

                            FilledTonalButton(
                                onClick = {
                                    pickMediaLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(54.dp),
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.filledTonalButtonColors(
                                    containerColor = colors.surfaceBlock,
                                    contentColor = colors.textPrimary
                                )
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PhotoLibrary,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(strings.gallery)
                            }
                        }
                    }

                    uiState.fieldErrors["image"]?.let { errorMsg ->
                        Surface(
                            color = colors.severityCriticalContainer,
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = errorMsg,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.statusRejected
                            )
                        }
                    }
                }
            }

            // 2. AI Classification & Refinable Description Block
            CivicCard {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = strings.stepDetailsSimple,
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.textPrimary
                        )
                        if (uiState.compressedBase64 != null && !uiState.isAnalyzingAi) {
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable(onClick = onReanalyzePhoto),
                                color = colors.surfaceBlock,
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Refresh,
                                        contentDescription = null,
                                        tint = colors.textPrimary,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = strings.reanalyzeWithAi,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = colors.textPrimary
                                    )
                                }
                            }
                        }
                    }

                    if (uiState.isAnalyzingAi) {
                        Surface(
                            color = colors.accentContainer,
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AutoAwesome,
                                        contentDescription = null,
                                        tint = colors.onAccentContainer,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = strings.aiAnalyzingPhoto,
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = colors.onAccentContainer
                                    )
                                }
                                LinearProgressIndicator(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(4.dp)),
                                    color = colors.accentPrimary,
                                    trackColor = colors.surfaceCard.copy(alpha = 0.5f)
                                )
                            }
                        }
                    } else if (uiState.aiPreview != null) {
                        val ai = uiState.aiPreview
                        val confidencePct = (ai.confidence * 100).toInt().coerceIn(0, 100)
                        Surface(
                            color = colors.accentContainer,
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.AutoAwesome,
                                            contentDescription = null,
                                            tint = colors.onAccentContainer,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = "${strings.aiDetectedIssue} • $confidencePct%",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = colors.onAccentContainer
                                        )
                                    }
                                    ai.estimatedSeverity?.let { SeverityBadge(severity = it) }
                                }
                                Text(
                                    text = strings.categoryLabel(ai.predictedCategory),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = colors.onAccentContainer
                                )
                                Text(
                                    text = strings.aiDraftReadyHint,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.onAccentContainer.copy(alpha = 0.85f)
                                )
                            }
                        }
                    } else if (!uiState.aiDeclinedMessage.isNullOrBlank()) {
                        Surface(
                            color = colors.severityCriticalContainer,
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        modifier = Modifier.weight(1f),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.WarningAmber,
                                            contentDescription = null,
                                            tint = colors.statusRejected,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = strings.aiPhotoDeclinedTitle,
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = colors.statusRejected
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Surface(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(10.dp))
                                            .clickable(onClick = onReanalyzePhoto),
                                        color = colors.surfaceCard.copy(alpha = 0.7f),
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Text(
                                            text = strings.retryAi,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = colors.statusRejected
                                        )
                                    }
                                }
                                Text(
                                    text = uiState.aiDeclinedMessage,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colors.statusRejected
                                )
                                Text(
                                    text = strings.aiPhotoDeclinedHint,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.textSecondary
                                )
                            }
                        }
                    } else if (!uiState.aiErrorMessage.isNullOrBlank()) {
                        Surface(
                            color = colors.surfaceSubtle,
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = strings.aiAnalysisFailedHint,
                                    modifier = Modifier.weight(1f),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.textSecondary
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Surface(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable(onClick = onReanalyzePhoto),
                                    color = colors.surfaceBlock,
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text(
                                        text = strings.retryAi,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = colors.textPrimary
                                    )
                                }
                            }
                        }
                    }

                    SolidTextField(
                        value = uiState.description,
                        onValueChange = onDescriptionChange,
                        modifier = Modifier.height(132.dp),
                        singleLine = false,
                        minLines = 3,
                        maxLines = 6,
                        label = strings.refineDescriptionLabel,
                        placeholder = strings.refineDescriptionPlaceholder,
                        isError = uiState.fieldErrors.containsKey("description"),
                        errorMessage = uiState.fieldErrors["description"]
                    )

                    if (!uiState.aiDraftText.isNullOrBlank() && uiState.description != uiState.aiDraftText) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable(onClick = onApplyAiDraft),
                                color = colors.accentContainer,
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AutoAwesome,
                                        contentDescription = null,
                                        tint = colors.onAccentContainer,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = strings.useAiDraft,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = colors.onAccentContainer
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 3. Location Pin Block
            CivicCard {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.stepLocationSimple,
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.textPrimary
                            )
                            Text(
                                text = String.format(
                                    Locale.US,
                                    "%.5f, %.5f %s",
                                    uiState.latitude,
                                    uiState.longitude,
                                    if (uiState.isGpsFallback) strings.dhakaDefaultSuffix else strings.gpsPinSuffix
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                fontFamily = FontFamily.Monospace,
                                color = colors.textSecondary
                            )
                        }

                        FilledTonalButton(
                            onClick = {
                                if (hasLocationPermission()) {
                                    onDetectLocation(true)
                                } else {
                                    locationPermissionLauncher.launch(
                                        arrayOf(
                                            Manifest.permission.ACCESS_FINE_LOCATION,
                                            Manifest.permission.ACCESS_COARSE_LOCATION
                                        )
                                    )
                                }
                            },
                            shape = RoundedCornerShape(14.dp),
                            enabled = !uiState.isDetectingLocation,
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = colors.accentContainer,
                                contentColor = colors.onAccentContainer
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MyLocation,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(if (uiState.isDetectingLocation) strings.locating else strings.useGps)
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp)
                            .clip(RoundedCornerShape(18.dp))
                    ) {
                        OsmPinPickerMap(
                            latitude = uiState.latitude,
                            longitude = uiState.longitude,
                            onLocationSelected = onPinMoved,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    Text(
                        text = "${strings.mapPickerHint} ${strings.autoZoneApplied}",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.textSecondary
                    )

                    uiState.fieldErrors["location"]?.let { errorMsg ->
                        Text(
                            text = errorMsg,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.statusRejected
                        )
                    }
                }
            }

            Button(
                onClick = onSubmit,
                enabled = !uiState.isSubmitting && !uiState.isCompressingImage,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.accentPrimary,
                    contentColor = Color.White
                )
            ) {
                Text(
                    text = strings.submitReportAction,
                    style = MaterialTheme.typography.labelLarge
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    if (uiState.isSubmitting) {
        val hasPrecomputedAi = uiState.aiPreview != null && !uiState.isAnalyzingAi
        Dialog(
            onDismissRequest = {},
            properties = DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false)
        ) {
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = colors.surfaceCard
            ) {
                Column(
                    modifier = Modifier.padding(28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    CircularProgressIndicator(color = colors.accentPrimary)
                    Text(
                        text = if (hasPrecomputedAi) strings.submittingReportTitle else strings.analyzingRoadEvidence,
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.textPrimary
                    )
                    Text(
                        text = if (hasPrecomputedAi) strings.submittingReportSubtitle else strings.analyzingSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
private fun SubmissionConfirmationScreen(
    confirmation: CreateReportResponse,
    onViewReport: () -> Unit,
    onDone: () -> Unit
) {
    val colors = PothShebaTheme.colors
    val strings = PothShebaTheme.strings
    val ai = confirmation.aiAssessment ?: confirmation.report.aiAssessments.firstOrNull()
    val parsedModelResult = ai?.parseModelResult()

    Scaffold(containerColor = colors.canvasBackground) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(colors.accentContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = strings.reportSubmittedTitle,
                    tint = colors.onAccentContainer,
                    modifier = Modifier.size(46.dp)
                )
            }

            Text(
                text = strings.reportSubmittedTitle,
                style = MaterialTheme.typography.headlineMedium,
                color = colors.textPrimary
            )

            Surface(
                color = colors.weatherCardBackground,
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = strings.trackingCodeLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF94A3B8)
                    )
                    Text(
                        text = confirmation.trackingCode,
                        style = MaterialTheme.typography.headlineMedium,
                        fontFamily = FontFamily.Monospace,
                        color = Color(0xFF34D399)
                    )
                }
            }

            if (ai != null) {
                CivicCard {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = colors.accentPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = strings.instantAiAssessment,
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.textPrimary
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = strings.predictedCategory,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.textSecondary
                                )
                                Text(
                                    text = strings.categoryLabel(ai.predictedCategory),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = colors.textPrimary
                                )
                            }
                            ai.estimatedSeverity?.let { SeverityBadge(severity = it) }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            val pct = (ai.confidence * 100).toInt().coerceIn(0, 100)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = strings.modelConfidence,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.textSecondary
                                )
                                Text(
                                    text = "$pct%",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = colors.accentPrimary
                                )
                            }
                            LinearProgressIndicator(
                                progress = { ai.confidence.toFloat().coerceIn(0f, 1f) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(10.dp)
                                    .clip(RoundedCornerShape(6.dp)),
                                color = colors.accentPrimary,
                                trackColor = colors.surfaceSubtle
                            )
                        }

                        val reasoning = parsedModelResult?.reasoning
                            ?.replace(Regex("""\s*\(Fallback Vision Analyzer[^)]*\)\s*$"""), "")
                            ?.trim()
                        if (!reasoning.isNullOrBlank()) {
                            Surface(
                                color = colors.surfaceSubtle,
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Text(
                                    text = reasoning,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.textPrimary
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Button(
                onClick = onViewReport,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.accentPrimary,
                    contentColor = Color.White
                )
            ) {
                Text(strings.viewFullReport)
            }

            FilledTonalButton(
                onClick = onDone,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = colors.surfaceBlock,
                    contentColor = colors.textPrimary
                )
            ) {
                Text(strings.backToHome)
            }
        }
    }
}
