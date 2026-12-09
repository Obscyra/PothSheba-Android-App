package com.example.pothsheba.ui.screens.reports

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.PendingActions
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.pothsheba.core.util.DateUtils
import com.example.pothsheba.data.model.StatusHistoryDto
import com.example.pothsheba.data.model.parseModelResult
import com.example.pothsheba.ui.components.CivicCard
import com.example.pothsheba.ui.components.ErrorStateCard
import com.example.pothsheba.ui.components.ReportEvidenceImage
import com.example.pothsheba.ui.components.ReportTypePill
import com.example.pothsheba.ui.components.SeverityBadge
import com.example.pothsheba.ui.components.StatusBadge
import com.example.pothsheba.ui.components.colors
import com.example.pothsheba.ui.theme.PothShebaTheme
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportDetailScreen(
    uiState: ReportDetailUiState,
    onRetry: () -> Unit,
    onRefresh: () -> Unit,
    onBack: () -> Unit
) {
    val colors = PothShebaTheme.colors
    val strings = PothShebaTheme.strings

    Scaffold(
        containerColor = colors.canvasBackground,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = uiState.report?.trackingCode ?: strings.reportDetails,
                        style = MaterialTheme.typography.titleLarge,
                        fontFamily = if (uiState.report != null) FontFamily.Monospace else FontFamily.SansSerif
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
        when {
            uiState.isLoading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = colors.accentPrimary)
                }
            }
            !uiState.errorMessage.isNullOrBlank() || uiState.report == null -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(16.dp)
                ) {
                    ErrorStateCard(
                        message = uiState.errorMessage ?: strings.reportNotFound,
                        onRetry = onRetry
                    )
                }
            }
            else -> {
                val report = uiState.report
                val latestAi = report.aiAssessments.firstOrNull()
                val parsedAi = latestAi?.parseModelResult()

                PullToRefreshBox(
                    isRefreshing = uiState.isRefreshing,
                    onRefresh = onRefresh,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .navigationBarsPadding()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Full-width borderless evidence image block
                        ReportEvidenceImage(
                            imageReference = report.media.firstOrNull()?.imageReference,
                            contentDescription = report.category,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(240.dp)
                                .clip(RoundedCornerShape(24.dp))
                        )

                        // Overview Block
                        CivicCard {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        color = colors.accentContainer,
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Text(
                                            text = report.trackingCode,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                            style = MaterialTheme.typography.titleSmall,
                                            fontFamily = FontFamily.Monospace,
                                            color = colors.onAccentContainer
                                        )
                                    }
                                    ReportTypePill(reportType = report.reportType)
                                }

                                Text(
                                    text = strings.categoryLabel(report.category),
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = colors.textPrimary
                                )

                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    SeverityBadge(severity = report.severity)
                                    StatusBadge(status = report.currentStatus)
                                }

                                Text(
                                    text = report.description,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = colors.textPrimary
                                )

                                Surface(
                                    color = colors.surfaceSubtle,
                                    shape = RoundedCornerShape(16.dp)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(38.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(colors.accentContainer),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.LocationOn,
                                                contentDescription = null,
                                                tint = colors.onAccentContainer,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                        Column {
                                            Text(
                                                text = report.area?.areaName ?: strings.dhakaZone,
                                                style = MaterialTheme.typography.titleSmall,
                                                color = colors.textPrimary
                                            )
                                            Text(
                                                text = String.format(
                                                    Locale.US,
                                                    "%.5f, %.5f • %s",
                                                    report.latitude,
                                                    report.longitude,
                                                    DateUtils.formatDateTime(report.submittedAt, strings.language)
                                                ),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = colors.textSecondary
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // AI Assessment Block
                        if (latestAi != null) {
                            CivicCard {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(20.dp),
                                    verticalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            modifier = Modifier.weight(1f).padding(end = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(34.dp)
                                                    .clip(RoundedCornerShape(10.dp))
                                                    .background(colors.accentContainer),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.AutoAwesome,
                                                    contentDescription = null,
                                                    tint = colors.onAccentContainer,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                            Text(
                                                text = strings.aiVisionAssessment,
                                                style = MaterialTheme.typography.titleMedium,
                                                color = colors.textPrimary
                                            )
                                        }

                                        val reviewed = latestAi.reviewedByAdmin
                                        Surface(
                                            color = if (reviewed) colors.accentContainer else colors.severityMediumContainer,
                                            shape = RoundedCornerShape(10.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Icon(
                                                    imageVector = if (reviewed) Icons.Rounded.Verified else Icons.Rounded.PendingActions,
                                                    contentDescription = null,
                                                    tint = if (reviewed) colors.onAccentContainer else colors.severityMedium,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                                Text(
                                                    text = if (reviewed) strings.adminVerified else strings.aiEstimate,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (reviewed) colors.onAccentContainer else colors.severityMedium
                                                )
                                            }
                                        }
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
                                                text = strings.categoryLabel(latestAi.predictedCategory),
                                                style = MaterialTheme.typography.titleMedium,
                                                color = colors.textPrimary
                                            )
                                        }
                                        latestAi.estimatedSeverity?.let { SeverityBadge(severity = it) }
                                    }

                                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        val pct = (latestAi.confidence * 100).toInt().coerceIn(0, 100)
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = strings.confidenceScore,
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
                                            progress = { latestAi.confidence.toFloat().coerceIn(0f, 1f) },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(10.dp)
                                                .clip(RoundedCornerShape(6.dp)),
                                            color = colors.accentPrimary,
                                            trackColor = colors.surfaceSubtle
                                        )
                                    }

                                    val reasoning = parsedAi?.reasoning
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

                                    if (!latestAi.adminOverrideNote.isNullOrBlank()) {
                                        Surface(
                                            color = colors.accentContainer,
                                            shape = RoundedCornerShape(14.dp)
                                        ) {
                                            Column(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(14.dp),
                                                verticalArrangement = Arrangement.spacedBy(3.dp)
                                            ) {
                                                Text(
                                                    text = strings.adminNote,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = colors.onAccentContainer
                                                )
                                                Text(
                                                    text = latestAi.adminOverrideNote,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = colors.onAccentContainer
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Vertical Status History Timeline Block
                        val history = report.statusHistory.orEmpty()
                        if (history.isNotEmpty()) {
                            CivicCard {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(20.dp),
                                    verticalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    Text(
                                        text = strings.statusHistoryTimeline,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = colors.textPrimary
                                    )

                                    history.forEachIndexed { index, entry ->
                                        TimelineStepRow(
                                            entry = entry,
                                            isLast = index == history.lastIndex
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun TimelineStepRow(
    entry: StatusHistoryDto,
    isLast: Boolean
) {
    val colors = PothShebaTheme.colors
    val strings = PothShebaTheme.strings
    val (fg, _) = entry.status.colors()

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.width(20.dp)
        ) {
            Box(
                modifier = Modifier
                    .padding(top = 4.dp)
                    .size(12.dp)
                    .clip(CircleShape)
                    .background(fg)
            )
            if (!isLast) {
                Box(
                    modifier = Modifier
                        .width(3.dp)
                        .height(54.dp)
                        .background(colors.surfaceBlock)
                )
            }
        }

        Surface(
            modifier = Modifier
                .weight(1f)
                .padding(bottom = if (isLast) 0.dp else 10.dp),
            color = colors.surfaceSubtle,
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatusBadge(status = entry.status)
                    Text(
                        text = DateUtils.formatDateTime(entry.changedAt, strings.language),
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.textSecondary
                    )
                }

                Text(
                    text = entry.note,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textPrimary
                )

                val staffLabel = buildString {
                    append(entry.changedBy?.name ?: strings.systemUser)
                    entry.changedBy?.adminLevel?.takeIf { it.isNotBlank() }?.let {
                        append(" • $it")
                    } ?: entry.changedBy?.role?.let {
                        append(" • ${it.apiValue.replaceFirstChar(Char::uppercase)}")
                    }
                }
                Text(
                    text = staffLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.textSecondary
                )
            }
        }
    }
}
