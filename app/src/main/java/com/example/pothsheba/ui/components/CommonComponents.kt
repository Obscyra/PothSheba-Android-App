package com.example.pothsheba.ui.components

import androidx.compose.foundation.Image
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.graphics.luminance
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.BrokenImage
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Thunderstorm
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.pothsheba.R
import com.example.pothsheba.core.config.ApiConfig
import com.example.pothsheba.core.storage.AppLanguage
import com.example.pothsheba.core.util.DateUtils
import com.example.pothsheba.data.model.AdvisoryLevel
import com.example.pothsheba.data.model.AlertType
import com.example.pothsheba.data.model.ReportDto
import com.example.pothsheba.data.model.ReportStatus
import com.example.pothsheba.data.model.ReportType
import com.example.pothsheba.data.model.Severity
import com.example.pothsheba.data.model.WeatherDto
import com.example.pothsheba.ui.screens.auth.ServerConnectionStatus
import com.example.pothsheba.ui.theme.BrandBlueDeep
import com.example.pothsheba.ui.theme.PothShebaTheme

@Composable
fun Severity.colors(): Pair<Color, Color> {
    val c = PothShebaTheme.colors
    return when (this) {
        Severity.LOW -> c.severityLow to c.severityLowContainer
        Severity.MEDIUM -> c.severityMedium to c.severityMediumContainer
        Severity.HIGH -> c.severityHigh to c.severityHighContainer
        Severity.CRITICAL -> c.severityCritical to c.severityCriticalContainer
    }
}

@Composable
fun ReportStatus.colors(): Pair<Color, Color> {
    val c = PothShebaTheme.colors
    return when (this) {
        ReportStatus.PENDING -> c.statusPending to c.statusPendingContainer
        ReportStatus.IN_REVIEW -> c.statusInReview to c.statusInReviewContainer
        ReportStatus.RESOLVED -> c.statusResolved to c.statusResolvedContainer
        ReportStatus.REJECTED -> c.statusRejected to c.statusRejectedContainer
    }
}

@Composable
fun AlertType.accentColor(): Color {
    val c = PothShebaTheme.colors
    return when (this) {
        AlertType.ACCIDENT -> c.severityCritical
        AlertType.HAZARD -> c.severityHigh
        AlertType.WEATHER -> c.statusInReview
    }
}

private val BrandFontFamily = FontFamily(Font(R.font.ubuntu_bold, FontWeight.Bold))

/** Two-tone wordmark shown with the logo: "Poth" + "Sheba" (পথ + সেবা). */
@Composable
fun PothShebaWordmark(modifier: Modifier = Modifier) {
    val colors = PothShebaTheme.colors
    val name = PothShebaTheme.strings.appName
    val split = if (name.startsWith("পথ")) "পথ".length else "Poth".length
    val brandBlue =
        if (colors.canvasBackground.luminance() < 0.5f) Color(0xFF5B82FF) else Color(0xFF2F54EB)

    Text(
        text = buildAnnotatedString {
            append(name.take(split))
            withStyle(SpanStyle(color = brandBlue)) { append(name.drop(split)) }
        },
        style = MaterialTheme.typography.headlineLarge.copy(
            fontFamily = BrandFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 30.sp,
            lineHeight = 36.sp
        ),
        color = colors.textPrimary,
        modifier = modifier
    )
}

@Composable
fun PothShebaLogoMark(
    size: Dp = 44.dp,
    cornerRadius: Dp = 14.dp,
    modifier: Modifier = Modifier
) {
    Image(
        painter = painterResource(id = R.drawable.pothsheba_logo),
        contentDescription = PothShebaTheme.strings.appName,
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(cornerRadius)),
        contentScale = ContentScale.Fit
    )
}

/**
 * Solid, borderless Material 3 block container.
 * Uses strong surface contrast and rounded block geometry with zero borders.
 */
@Composable
fun CivicCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    containerColor: Color = PothShebaTheme.colors.surfaceCard,
    cornerRadius: Dp = 24.dp,
    content: @Composable () -> Unit
) {
    if (onClick != null) {
        Card(
            onClick = onClick,
            modifier = modifier.fillMaxWidth(),
            shape = RoundedCornerShape(cornerRadius),
            colors = CardDefaults.cardColors(containerColor = containerColor),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            content()
        }
    } else {
        Card(
            modifier = modifier.fillMaxWidth(),
            shape = RoundedCornerShape(cornerRadius),
            colors = CardDefaults.cardColors(containerColor = containerColor),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            content()
        }
    }
}

/**
 * Borderless solid tonal text field replacing outlined inputs across the app.
 */
@Composable
fun SolidTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    placeholder: String? = null,
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
    readOnly: Boolean = false,
    singleLine: Boolean = true,
    minLines: Int = 1,
    maxLines: Int = if (singleLine) 1 else 6,
    isError: Boolean = false,
    errorMessage: String? = null,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    containerColor: Color = PothShebaTheme.colors.surfaceSubtle
) {
    val colors = PothShebaTheme.colors
    TextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        readOnly = readOnly,
        singleLine = singleLine,
        minLines = minLines,
        maxLines = maxLines,
        isError = isError,
        label = label?.let { { Text(it) } },
        placeholder = placeholder?.let { { Text(it, color = colors.textMuted) } },
        leadingIcon = leadingIcon,
        trailingIcon = trailingIcon,
        supportingText = errorMessage?.let { { Text(it, color = colors.statusRejected) } },
        visualTransformation = visualTransformation,
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        shape = RoundedCornerShape(16.dp),
        colors = TextFieldDefaults.colors(
            focusedContainerColor = containerColor,
            unfocusedContainerColor = containerColor,
            disabledContainerColor = containerColor,
            errorContainerColor = colors.severityCriticalContainer,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            disabledIndicatorColor = Color.Transparent,
            errorIndicatorColor = Color.Transparent,
            focusedTextColor = colors.textPrimary,
            unfocusedTextColor = colors.textPrimary,
            focusedLabelColor = colors.accentPrimary,
            unfocusedLabelColor = colors.textSecondary,
            cursorColor = colors.accentPrimary
        )
    )
}

@Composable
fun SeverityBadge(severity: Severity, modifier: Modifier = Modifier) {
    val (fg, bg) = severity.colors()
    val strings = PothShebaTheme.strings
    Surface(
        modifier = modifier,
        color = bg,
        shape = RoundedCornerShape(10.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(fg)
            )
            Text(
                text = strings.severityLabel(severity).uppercase(),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.ExtraBold,
                color = fg
            )
        }
    }
}

@Composable
fun StatusBadge(status: ReportStatus, modifier: Modifier = Modifier) {
    val (fg, bg) = status.colors()
    val strings = PothShebaTheme.strings
    Surface(
        modifier = modifier,
        color = bg,
        shape = RoundedCornerShape(10.dp)
    ) {
        Text(
            text = strings.statusLabel(status),
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = fg
        )
    }
}

@Composable
fun ReportTypePill(reportType: ReportType, modifier: Modifier = Modifier) {
    val colors = PothShebaTheme.colors
    val strings = PothShebaTheme.strings
    Surface(
        modifier = modifier,
        color = colors.surfaceBlock,
        shape = RoundedCornerShape(10.dp)
    ) {
        Text(
            text = strings.reportTypeLabel(reportType),
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = colors.textPrimary
        )
    }
}

@Composable
fun ServerStatusPill(
    status: ServerConnectionStatus,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    darkSurfaceContext: Boolean = false
) {
    val colors = PothShebaTheme.colors
    val strings = PothShebaTheme.strings

    val (bg, fg, label) = when (status) {
        ServerConnectionStatus.Idle, ServerConnectionStatus.Checking -> Triple(
            if (darkSurfaceContext) Color.White.copy(alpha = 0.14f) else colors.surfaceBlock,
            if (darkSurfaceContext) Color.White else colors.textSecondary,
            strings.testingConnection
        )
        is ServerConnectionStatus.Connected -> Triple(
            if (darkSurfaceContext) Color(0xFF2A4396) else colors.accentContainer,
            if (darkSurfaceContext) Color(0xFFDCE4FF) else colors.onAccentContainer,
            strings.serverConnectedMs(status.latencyMs)
        )
        is ServerConnectionStatus.Unreachable -> Triple(
            if (darkSurfaceContext) Color(0xFF7F1D1D) else colors.severityCriticalContainer,
            if (darkSurfaceContext) Color(0xFFFECACA) else colors.statusRejected,
            strings.serverOffline
        )
    }

    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(999.dp))
            .clickable(onClick = onClick),
        color = bg,
        shape = RoundedCornerShape(999.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            when (status) {
                ServerConnectionStatus.Idle, ServerConnectionStatus.Checking -> {
                    CircularProgressIndicator(
                        modifier = Modifier.size(12.dp),
                        strokeWidth = 2.dp,
                        color = fg
                    )
                }
                is ServerConnectionStatus.Connected -> {
                    Icon(
                        imageVector = Icons.Rounded.CloudDone,
                        contentDescription = null,
                        tint = fg,
                        modifier = Modifier.size(14.dp)
                    )
                }
                is ServerConnectionStatus.Unreachable -> {
                    Icon(
                        imageVector = Icons.Rounded.CloudOff,
                        contentDescription = null,
                        tint = fg,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = fg,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun ReportEvidenceImage(
    imageReference: String?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    val colors = PothShebaTheme.colors
    val context = LocalContext.current
    val resolvedModel = remember(imageReference) {
        imageReference?.trim()?.takeIf { it.isNotEmpty() }?.let { raw ->
            if (raw.startsWith("/")) {
                "${ApiConfig.currentBaseUrl.trimEnd('/')}$raw"
            } else {
                raw
            }
        }
    }

    if (resolvedModel == null) {
        Box(
            modifier = modifier.background(colors.surfaceBlock),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.BrokenImage,
                contentDescription = contentDescription,
                tint = colors.textSecondary,
                modifier = Modifier.size(28.dp)
            )
        }
    } else {
        val request = remember(resolvedModel, context) {
            ImageRequest.Builder(context)
                .data(resolvedModel)
                .crossfade(150)
                .build()
        }
        var showError by remember(resolvedModel) { mutableStateOf(false) }

        Box(modifier = modifier.background(colors.surfaceBlock)) {
            AsyncImage(
                model = request,
                contentDescription = contentDescription,
                modifier = Modifier.fillMaxSize(),
                contentScale = contentScale,
                onLoading = { showError = false },
                onSuccess = { showError = false },
                onError = { showError = true }
            )
            if (showError) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.BrokenImage,
                        contentDescription = null,
                        tint = colors.textSecondary
                    )
                }
            }
        }
    }
}

@Composable
fun ReportCard(
    report: ReportDto,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = PothShebaTheme.colors
    val strings = PothShebaTheme.strings
    val relativeTime = remember(report.submittedAt, strings.language) {
        DateUtils.formatRelativeTime(report.submittedAt, strings.language)
    }

    CivicCard(onClick = onClick, modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.Top
            ) {
                ReportEvidenceImage(
                    imageReference = report.media.firstOrNull()?.imageReference,
                    contentDescription = report.category,
                    modifier = Modifier
                        .size(94.dp)
                        .clip(RoundedCornerShape(18.dp))
                )

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = colors.accentContainer,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = report.trackingCode,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                style = MaterialTheme.typography.labelSmall,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = colors.onAccentContainer
                            )
                        }
                        Text(
                            text = relativeTime,
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.textSecondary
                        )
                    }

                    Text(
                        text = strings.categoryLabel(report.category),
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Text(
                        text = report.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SeverityBadge(severity = report.severity)
                    StatusBadge(status = report.currentStatus)
                }

                Spacer(modifier = Modifier.width(8.dp))

                Surface(
                    modifier = Modifier.weight(1f, fill = false),
                    color = colors.surfaceSubtle,
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocationOn,
                            contentDescription = null,
                            tint = colors.accentPrimary,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = report.area?.areaName ?: strings.dhakaZone,
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CompactWeatherStrip(
    weather: WeatherDto,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val colors = PothShebaTheme.colors
    val strings = PothShebaTheme.strings
    val conditionText = if (strings.language == AppLanguage.BENGALI) {
        weather.conditionLabelBn?.takeIf { it.isNotBlank() } ?: weather.conditionLabel
    } else {
        weather.conditionLabel
    }
    val advisoryText = if (strings.language == AppLanguage.BENGALI) {
        weather.roadAdvisoryBn?.takeIf { it.isNotBlank() } ?: weather.roadAdvisory
    } else {
        weather.roadAdvisory
    }

    val (advisoryFg, advisoryBg) = when (weather.advisoryLevel) {
        AdvisoryLevel.NORMAL -> colors.severityLow to colors.severityLowContainer
        AdvisoryLevel.CAUTION -> colors.severityMedium to colors.severityMediumContainer
        AdvisoryLevel.WARNING -> colors.severityCritical to colors.severityCriticalContainer
    }
    val weatherIcon = when {
        weather.weatherCode >= 95 -> Icons.Rounded.Thunderstorm
        weather.precipitationMm > 0.2 || weather.weatherCode >= 51 -> Icons.Rounded.WaterDrop
        weather.weatherCode in 1..3 -> Icons.Rounded.Cloud
        else -> Icons.Rounded.WbSunny
    }

    CivicCard(
        modifier = modifier,
        onClick = onClick,
        cornerRadius = 20.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(colors.accentContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = weatherIcon,
                        contentDescription = conditionText,
                        tint = colors.onAccentContainer,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = if (weather.source == "fallback") strings.dhakaRoadWeather else "${weather.temperatureC.toInt()}°C • $conditionText",
                        style = MaterialTheme.typography.titleSmall,
                        color = colors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = advisoryText,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Surface(
                color = advisoryBg,
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(
                    text = strings.advisoryLabel(weather.advisoryLevel).uppercase(),
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    style = MaterialTheme.typography.labelSmall,
                    color = advisoryFg,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
    }
}

@Composable
fun WeatherAdvisoryCard(
    weather: WeatherDto,
    modifier: Modifier = Modifier
) {
    val colors = PothShebaTheme.colors
    val strings = PothShebaTheme.strings
    val conditionText = if (strings.language == AppLanguage.BENGALI) {
        weather.conditionLabelBn?.takeIf { it.isNotBlank() } ?: weather.conditionLabel
    } else {
        weather.conditionLabel
    }
    val advisoryText = if (strings.language == AppLanguage.BENGALI) {
        weather.roadAdvisoryBn?.takeIf { it.isNotBlank() } ?: weather.roadAdvisory
    } else {
        weather.roadAdvisory
    }

    val advisoryColor = when (weather.advisoryLevel) {
        AdvisoryLevel.NORMAL -> Color(0xFF34D399)
        AdvisoryLevel.CAUTION -> Color(0xFFFBBF24)
        AdvisoryLevel.WARNING -> Color(0xFFF87171)
    }
    val weatherIcon = when {
        weather.weatherCode >= 95 -> Icons.Rounded.Thunderstorm
        weather.precipitationMm > 0.2 || weather.weatherCode >= 51 -> Icons.Rounded.WaterDrop
        weather.weatherCode in 1..3 -> Icons.Rounded.Cloud
        else -> Icons.Rounded.WbSunny
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = colors.weatherCardBackground),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (weather.source != "fallback") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = strings.dhakaRoadWeather,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF94A3B8),
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${weather.temperatureC.toInt()}°C",
                        style = MaterialTheme.typography.displaySmall,
                        color = Color.White
                    )
                    Text(
                        text = conditionText,
                        style = MaterialTheme.typography.titleSmall,
                        color = Color(0xFFCBD5E1)
                    )
                }

                Box(
                    modifier = Modifier
                        .size(58.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(BrandBlueDeep),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = weatherIcon,
                        contentDescription = conditionText,
                        tint = Color(0xFF9DB4FF),
                        modifier = Modifier.size(30.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                WeatherStatTile(
                    icon = Icons.Rounded.WaterDrop,
                    label = strings.humidityLabel(weather.humidityPercent),
                    modifier = Modifier.weight(1f)
                )
                WeatherStatTile(
                    icon = Icons.Rounded.Air,
                    label = strings.windLabel(weather.windSpeedKmh),
                    modifier = Modifier.weight(1f)
                )
                Surface(
                    color = advisoryColor.copy(alpha = 0.22f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = strings.advisoryLabel(weather.advisoryLevel).uppercase(),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = advisoryColor,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
            }

            Surface(
                color = colors.weatherCardSubtle,
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(
                    text = advisoryText,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFE2E8F0)
                )
            }
        }
    }
}

@Composable
private fun WeatherStatTile(
    icon: ImageVector,
    label: String,
    modifier: Modifier = Modifier
) {
    val colors = PothShebaTheme.colors
    Surface(
        modifier = modifier,
        color = colors.weatherCardSubtle,
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color(0xFF94A3B8),
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFFE2E8F0),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun ErrorStateCard(
    message: String,
    onRetry: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val colors = PothShebaTheme.colors
    val strings = PothShebaTheme.strings

    CivicCard(modifier = modifier, containerColor = colors.severityCriticalContainer) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(colors.statusRejected.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.ErrorOutline,
                    contentDescription = null,
                    tint = colors.statusRejected,
                    modifier = Modifier.size(26.dp)
                )
            }
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.statusRejected,
                textAlign = TextAlign.Center
            )
            if (onRetry != null) {
                Button(
                    onClick = onRetry,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.statusRejected,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(strings.retry)
                }
            }
        }
    }
}

@Composable
fun EmptyStateCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    val colors = PothShebaTheme.colors

    CivicCard(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(58.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(colors.surfaceBlock),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = colors.textSecondary,
                    modifier = Modifier.size(28.dp)
                )
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = colors.textPrimary,
                textAlign = TextAlign.Center
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = colors.textSecondary,
                textAlign = TextAlign.Center
            )
        }
    }
}
