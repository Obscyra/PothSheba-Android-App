package com.example.pothsheba.ui.screens.reports

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Assignment
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.pothsheba.ui.components.EmptyStateCard
import com.example.pothsheba.ui.components.ErrorStateCard
import com.example.pothsheba.ui.components.ReportCard
import com.example.pothsheba.ui.theme.PothShebaTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyReportsScreen(
    uiState: MyReportsUiState,
    onSelectFilter: (MyReportsFilter) -> Unit,
    onRefresh: () -> Unit,
    onReportClick: (Int) -> Unit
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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = strings.myReportsTitle,
                        style = MaterialTheme.typography.headlineMedium,
                        color = colors.textPrimary
                    )
                    Surface(
                        color = colors.accentContainer,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = strings.submittedCount(uiState.reports.size),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = colors.onAccentContainer
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MyReportsFilter.entries.forEach { filter ->
                        val label = when (filter) {
                            MyReportsFilter.ALL -> strings.filterAll
                            MyReportsFilter.PENDING -> strings.pending
                            MyReportsFilter.IN_REVIEW -> strings.inReview
                            MyReportsFilter.RESOLVED -> strings.resolved
                            MyReportsFilter.REJECTED -> strings.rejected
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
                !uiState.errorMessage.isNullOrBlank() && uiState.reports.isEmpty() -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp)
                    ) {
                        ErrorStateCard(message = uiState.errorMessage, onRetry = onRefresh)
                    }
                }
                uiState.filteredReports.isEmpty() -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp)
                    ) {
                        item {
                            EmptyStateCard(
                                icon = Icons.Rounded.Assignment,
                                title = strings.noMatchingReports,
                                subtitle = strings.noMatchingReportsSubtitle
                            )
                        }
                    }
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        items(
                            items = uiState.filteredReports,
                            key = { it.id }
                        ) { report ->
                            ReportCard(
                                report = report,
                                onClick = { onReportClick(report.id) }
                            )
                        }
                        item { Spacer(modifier = Modifier.height(76.dp)) }
                    }
                }
            }
        }
    }
}
