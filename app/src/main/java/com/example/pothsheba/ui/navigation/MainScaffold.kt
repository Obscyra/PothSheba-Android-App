package com.example.pothsheba.ui.navigation

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Assignment
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.pothsheba.ui.theme.PothShebaTheme

enum class MainTab(
    val route: String,
    val icon: ImageVector
) {
    HOME("tab_home", Icons.Rounded.Home),
    MAP("tab_map", Icons.Rounded.Map),
    MY_REPORTS("tab_my_reports", Icons.AutoMirrored.Rounded.Assignment),
    ALERTS("tab_alerts", Icons.Rounded.NotificationsActive)
}

@Composable
fun MainScaffold(
    selectedTab: MainTab?,
    onSelectTab: (MainTab) -> Unit,
    onReportFabClick: () -> Unit,
    content: @Composable (tabModifier: Modifier) -> Unit
) {
    val colors = PothShebaTheme.colors
    val strings = PothShebaTheme.strings

    // Kept so a tab fading out does not jump when the bar is hidden.
    var barPadding by remember { mutableStateOf(0.dp) }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        containerColor = colors.canvasBackground,
        floatingActionButton = {
            if (selectedTab != null) {
            ExtendedFloatingActionButton(
                onClick = onReportFabClick,
                icon = {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = strings.newReportDesc
                    )
                },
                text = {
                    Text(
                        text = strings.fabReport,
                        style = MaterialTheme.typography.labelLarge
                    )
                },
                containerColor = colors.accentPrimary,
                contentColor = Color.White,
                shape = RoundedCornerShape(20.dp),
                elevation = FloatingActionButtonDefaults.elevation(
                    defaultElevation = 2.dp,
                    pressedElevation = 4.dp
                )
            )
            }
        },
        bottomBar = {
            if (selectedTab != null) {
            Surface(
                color = colors.surfaceCard,
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                tonalElevation = 0.dp
            ) {
                NavigationBar(
                    containerColor = Color.Transparent,
                    tonalElevation = 0.dp
                ) {
                    MainTab.entries.forEach { tab ->
                        val isSelected = selectedTab == tab
                        val tabLabel = when (tab) {
                            MainTab.HOME -> strings.tabHome
                            MainTab.MAP -> strings.tabMap
                            MainTab.MY_REPORTS -> strings.tabMyReports
                            MainTab.ALERTS -> strings.tabAlerts
                        }
                        NavigationBarItem(
                            selected = isSelected,
                            onClick = { onSelectTab(tab) },
                            icon = {
                                Icon(
                                    imageVector = tab.icon,
                                    contentDescription = tabLabel
                                )
                            },
                            label = {
                                Text(
                                    text = tabLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = colors.onAccentContainer,
                                selectedTextColor = colors.textPrimary,
                                indicatorColor = colors.accentContainer,
                                unselectedIconColor = colors.textSecondary,
                                unselectedTextColor = colors.textSecondary
                            )
                        )
                    }
                }
            }
            }
        }
    ) { innerPadding ->
        val bottom = innerPadding.calculateBottomPadding()
        SideEffect { if (selectedTab != null) barPadding = bottom }
        content(
            Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(bottom = barPadding)
        )
    }
}
