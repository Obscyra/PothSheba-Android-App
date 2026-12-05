package com.example.pothsheba.ui.screens.map

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.pothsheba.core.util.DateUtils
import com.example.pothsheba.data.model.ReportDto
import com.example.pothsheba.data.model.Severity
import com.example.pothsheba.ui.components.OsmCommunityMap
import com.example.pothsheba.ui.components.ReportEvidenceImage
import com.example.pothsheba.ui.components.SeverityBadge
import com.example.pothsheba.ui.components.StatusBadge
import com.example.pothsheba.ui.components.colors
import com.example.pothsheba.ui.components.rememberOsmMapController
import com.example.pothsheba.ui.theme.PothShebaTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommunityMapScreen(
    uiState: MapUiState,
    onSelectFilter: (MapFilter) -> Unit,
    onSelectReport: (ReportDto?) -> Unit,
    onViewportChanged: (Double, Double, Double) -> Unit,
    onRefresh: () -> Unit,
    onLocateUser: (Boolean, (Double, Double) -> Unit) -> Unit,
    onViewDetails: (Int) -> Unit,
    mapView: org.osmdroid.views.MapView? = null
) {
    val colors = PothShebaTheme.colors
    val strings = PothShebaTheme.strings
    val context = LocalContext.current
    val mapController = rememberOsmMapController()

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { perms ->
        val granted = perms[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            perms[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        onLocateUser(granted) { lat, lng ->
            mapController.animateTo(lat, lng, 15.0)
        }
    }

    fun handleMyLocationClick() {
        val hasPerm = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED

        if (hasPerm) {
            onLocateUser(true) { lat, lng ->
                mapController.animateTo(lat, lng, 15.0)
            }
        } else {
            locationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    Box(modifier = Modifier.fillMaxSize().clipToBounds()) {
        OsmCommunityMap(
            retainedMapView = mapView,
            reports = uiState.filteredReports,
            centerLat = uiState.viewportLat,
            centerLng = uiState.viewportLng,
            zoomLevel = uiState.viewportZoom,
            selectedReportId = uiState.selectedReport?.id,
            userLocation = uiState.userLocation,
            controller = mapController,
            onViewportChanged = onViewportChanged,
            onMarkerClick = { report ->
                onSelectReport(report)
                mapController.animateTo(report.latitude, report.longitude)
            },
            onMapTap = {
                if (uiState.selectedReport != null) {
                    onSelectReport(null)
                }
            },
            modifier = Modifier.fillMaxSize()
        )

        // Top Floating Controls: Slim Status Header + Individual Floating Filter Pills
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .padding(top = 12.dp, start = 12.dp, end = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = colors.surfaceCard.copy(alpha = 0.96f),
                    shadowElevation = 4.dp
                ) {
                    Row(
                        modifier = Modifier
                            .defaultMinSize(minHeight = 44.dp)
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (uiState.isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(13.dp),
                                strokeWidth = 2.dp,
                                color = colors.accentPrimary
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(colors.accentPrimary)
                            )
                        }
                        Text(
                            text = strings.pinsCount(uiState.filteredReports.size),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary
                        )
                        Text(
                            text = "•",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.textMuted
                        )
                        Text(
                            text = strings.dhaka,
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.textSecondary
                        )
                    }
                }

                Surface(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(enabled = !uiState.isLoading, onClick = onRefresh),
                    color = colors.surfaceCard.copy(alpha = 0.96f),
                    shape = RoundedCornerShape(16.dp),
                    shadowElevation = 4.dp
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = strings.refreshMap,
                            tint = if (uiState.isLoading) colors.textMuted else colors.headerAccent,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // Floating Filter Pills Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MapFilter.entries.forEach { filter ->
                    val selected = uiState.selectedFilter == filter
                    val label = when (filter) {
                        MapFilter.ALL -> strings.filterAll
                        MapFilter.CIVIC_ISSUES -> strings.filterCivicIssues
                        MapFilter.ACCIDENTS_HAZARDS -> strings.filterAccidentsHazards
                        MapFilter.HIGH_CRITICAL -> strings.filterHighCritical
                    }
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onSelectFilter(filter) },
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) colors.accentPrimary else colors.surfaceCard.copy(alpha = 0.95f),
                        shadowElevation = if (selected) 4.dp else 2.dp
                    ) {
                        Text(
                            text = label,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                            color = if (selected) Color.White else colors.textPrimary,
                            maxLines = 1
                        )
                    }
                }
            }

            // Error Banner (when offline/error and no cached pins)
            AnimatedVisibility(
                visible = !uiState.errorMessage.isNullOrBlank() && uiState.allReports.isEmpty(),
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = colors.severityCriticalContainer,
                    shadowElevation = 4.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ErrorOutline,
                            contentDescription = null,
                            tint = colors.statusRejected,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = uiState.errorMessage.orEmpty(),
                            modifier = Modifier.weight(1f),
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.statusRejected,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable(onClick = onRefresh),
                            color = colors.statusRejected,
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = strings.retry,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
            }

            // Empty Filter State Banner
            AnimatedVisibility(
                visible = !uiState.isLoading && uiState.errorMessage == null && uiState.filteredReports.isEmpty(),
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = colors.surfaceCard.copy(alpha = 0.96f),
                    shadowElevation = 4.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (uiState.selectedFilter != MapFilter.ALL) {
                                strings.noFilteredMapReports
                            } else {
                                strings.noReportsYet
                            },
                            modifier = Modifier.weight(1f),
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary
                        )
                        if (uiState.selectedFilter != MapFilter.ALL) {
                            Spacer(modifier = Modifier.width(8.dp))
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { onSelectFilter(MapFilter.ALL) },
                                color = colors.accentContainer,
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text(
                                    text = strings.showAllReports,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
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

        // Right-Side Map Controls: Zoom +/- Capsule + My Location (clear above + Report FAB)
        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 12.dp, bottom = 88.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalAlignment = Alignment.End
        ) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = colors.surfaceCard.copy(alpha = 0.96f),
                shadowElevation = 4.dp
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clickable { mapController.zoomIn() }
                            .semantics { contentDescription = strings.zoomIn },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = strings.zoomIn,
                            tint = colors.textPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    HorizontalDivider(
                        modifier = Modifier.width(28.dp),
                        thickness = 1.dp,
                        color = colors.surfaceSubtle
                    )
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clickable { mapController.zoomOut() }
                            .semantics { contentDescription = strings.zoomOut },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Remove,
                            contentDescription = strings.zoomOut,
                            tint = colors.textPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Surface(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .clickable(enabled = !uiState.isLocating, onClick = ::handleMyLocationClick),
                shape = RoundedCornerShape(16.dp),
                color = colors.surfaceCard.copy(alpha = 0.96f),
                shadowElevation = 4.dp
            ) {
                Box(contentAlignment = Alignment.Center) {
                    if (uiState.isLocating) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = colors.accentPrimary
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.MyLocation,
                            contentDescription = strings.myLocation,
                            tint = colors.accentPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        // Bottom-Start Compact Attribution + Severity Legend (clear of + Report FAB on right)
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 12.dp, bottom = 14.dp, end = 142.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = colors.surfaceCard.copy(alpha = 0.88f)
            ) {
                Text(
                    text = strings.osmAttributionShort,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = colors.textSecondary
                )
            }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = colors.surfaceCard.copy(alpha = 0.96f),
                shadowElevation = 4.dp
            ) {
                Row(
                    modifier = Modifier
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 11.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SeverityLegendDot(severity = Severity.LOW, label = strings.legendLow)
                    SeverityLegendDot(severity = Severity.MEDIUM, label = strings.legendMed)
                    SeverityLegendDot(severity = Severity.HIGH, label = strings.legendHigh)
                    SeverityLegendDot(severity = Severity.CRITICAL, label = strings.legendCrit)
                }
            }
        }
    }

    val selected = uiState.selectedReport
    if (selected != null) {
        val relativeTime = remember(selected.submittedAt, strings.language) {
            DateUtils.formatRelativeTime(selected.submittedAt, strings.language)
        }
        val imageRef = selected.media.firstOrNull()?.imageReference

        ModalBottomSheet(
            onDismissRequest = { onSelectReport(null) },
            containerColor = colors.surfaceCard,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (!imageRef.isNullOrBlank()) {
                    ReportEvidenceImage(
                        imageReference = imageRef,
                        contentDescription = selected.category,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(176.dp)
                            .clip(RoundedCornerShape(20.dp))
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            color = colors.accentContainer,
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = selected.trackingCode,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                style = MaterialTheme.typography.labelLarge,
                                fontFamily = FontFamily.Monospace,
                                color = colors.onAccentContainer
                            )
                        }
                        Text(
                            text = relativeTime,
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.textMuted
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        SeverityBadge(severity = selected.severity)
                        StatusBadge(status = selected.currentStatus)
                    }
                }

                Text(
                    text = strings.categoryLabel(selected.category),
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.textPrimary
                )

                Surface(
                    color = colors.surfaceSubtle,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocationOn,
                            contentDescription = null,
                            tint = colors.accentPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = selected.area?.areaName ?: strings.dhaka,
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.textPrimary
                        )
                    }
                }

                if (selected.description.isNotBlank()) {
                    Text(
                        text = selected.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textSecondary,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Button(
                    onClick = {
                        onSelectReport(null)
                        onViewDetails(selected.id)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.accentPrimary,
                        contentColor = Color.White
                    )
                ) {
                    Text(strings.viewFullDetails)
                }

                Spacer(modifier = Modifier.height(10.dp))
            }
        }
    }
}

@Composable
private fun SeverityLegendDot(severity: Severity, label: String) {
    val (fg, _) = severity.colors()
    val colors = PothShebaTheme.colors
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            modifier = Modifier
                .size(9.dp)
                .clip(CircleShape)
                .background(fg)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = colors.textPrimary,
            maxLines = 1
        )
    }
}
