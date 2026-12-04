package com.example.pothsheba.ui.screens.alerts

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CarCrash
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.Thunderstorm
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.pothsheba.core.util.DateUtils
import com.example.pothsheba.data.model.AlertDto
import com.example.pothsheba.data.model.AlertType
import com.example.pothsheba.ui.components.EmptyStateCard
import com.example.pothsheba.ui.components.ErrorStateCard
import com.example.pothsheba.ui.components.WeatherAdvisoryCard
import com.example.pothsheba.ui.components.accentColor
import com.example.pothsheba.ui.theme.PothShebaTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlertsScreen(
    uiState: AlertsUiState,
    onSelectFilter: (AlertFilter) -> Unit,
    onRefresh: () -> Unit,
    onRelatedReportClick: (Int) -> Unit
) {
    val colors = PothShebaTheme.colors
    val strings = PothShebaTheme.strings

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.canvasBackground)
    ) {
        Surface(
            color = colors.surfaceCard,
            shape = RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = strings.alertsAndWeather,
                    style = MaterialTheme.typography.headlineMedium,
                    color = colors.textPrimary
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AlertFilter.entries.forEach { filter ->
                        val label = when (filter) {
                            AlertFilter.ALL -> strings.filterAll
                            AlertFilter.ACCIDENT -> strings.filterAccidents
                            AlertFilter.HAZARD -> strings.filterHazards
                            AlertFilter.WEATHER -> strings.filterWeather
                        }
                        FilterChip(
                            selected = uiState.selectedFilter == filter,
                            onClick = { onSelectFilter(filter) },
                            label = { Text(label, style = MaterialTheme.typography.labelMedium) },
                            border = null,
                            shape = RoundedCornerShape(14.dp),
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = colors.surfaceSubtle,
                                selectedContainerColor = colors.accentPrimary,
                                selectedLabelColor = Color.White,
                                labelColor = colors.textPrimary
                            )
                        )
                    }
                }
            }
        }

        PullToRefreshBox(
            isRefreshing = uiState.isRefreshing,
            onRefresh = onRefresh,
            modifier = Modifier.fillMaxSize()
        ) {
            when {
                uiState.isLoading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = colors.accentPrimary)
                    }
                }
                !uiState.errorMessage.isNullOrBlank() && uiState.alerts.isEmpty() && uiState.weather == null -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp)
                    ) {
                        ErrorStateCard(message = uiState.errorMessage, onRetry = onRefresh)
                    }
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        if (uiState.weather != null) {
                            item {
                                WeatherAdvisoryCard(weather = uiState.weather)
                            }
                        }

                        if (uiState.filteredAlerts.isEmpty()) {
                            item {
                                EmptyStateCard(
                                    icon = Icons.Rounded.NotificationsNone,
                                    title = strings.noActiveAlerts,
                                    subtitle = strings.noActiveAlertsSubtitle
                                )
                            }
                        } else {
                            items(
                                items = uiState.filteredAlerts,
                                key = { it.id }
                            ) { alert ->
                                AlertCard(
                                    alert = alert,
                                    onClick = {
                                        alert.relatedReportId?.let(onRelatedReportClick)
                                    }
                                )
                            }
                        }

                        item { Spacer(modifier = Modifier.height(76.dp)) }
                    }
                }
            }
        }
    }
}

@Composable
private fun AlertCard(
    alert: AlertDto,
    onClick: () -> Unit
) {
    val colors = PothShebaTheme.colors
    val strings = PothShebaTheme.strings
    val accent = alert.alertType.accentColor()
    val icon = when (alert.alertType) {
        AlertType.ACCIDENT -> Icons.Rounded.CarCrash
        AlertType.HAZARD -> Icons.Rounded.WarningAmber
        AlertType.WEATHER -> Icons.Rounded.Thunderstorm
    }
    val typeLabel = strings.alertTypeLabel(alert.alertType)

    Card(
        onClick = onClick,
        enabled = alert.relatedReportId != null,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = colors.surfaceCard,
            disabledContainerColor = colors.surfaceCard
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
        ) {
            Box(
                modifier = Modifier
                    .width(8.dp)
                    .fillMaxHeight()
                    .background(accent)
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(accent.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = typeLabel,
                                tint = accent,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Text(
                            text = typeLabel.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = accent
                        )
                    }

                    Text(
                        text = DateUtils.formatRelativeTime(alert.sentAt, strings.language),
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.textSecondary
                    )
                }

                Text(
                    text = alert.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.textPrimary
                )

                Text(
                    text = alert.message,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = colors.surfaceSubtle,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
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
                                text = alert.area?.areaName ?: strings.allDhaka,
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.textPrimary
                            )
                        }
                    }

                    if (!alert.weatherInfo.isNullOrBlank()) {
                        Surface(
                            color = colors.surfaceSubtle,
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = alert.weatherInfo,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.textSecondary
                            )
                        }
                    }

                    if (alert.relatedReport != null) {
                        Surface(
                            color = colors.accentContainer,
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = alert.relatedReport.trackingCode,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                style = MaterialTheme.typography.labelSmall,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = colors.onAccentContainer
                            )
                        }
                    }
                }
            }
        }
    }
}
