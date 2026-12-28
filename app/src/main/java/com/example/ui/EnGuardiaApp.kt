package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.CenterFocusWeak
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.ScanScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.AmberGold
import com.example.ui.theme.PetroleumBgDark
import com.example.ui.theme.PetroleumBgLight
import com.example.ui.theme.SafeSurface
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun EnGuardiaApp(viewModel: EnGuardiaViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.snackbarMessage) {
        val msg = uiState.snackbarMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.consumeSnackbar()
        }
    }

    if (!uiState.onboardingLoaded) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(PetroleumBgDark)
        )
        return
    }

    if (uiState.showOnboarding) {
        OnboardingScreen(
            onFinish = { viewModel.completeOnboarding() },
            canExitOnBack = uiState.activeTab == MainTab.TUTORIAL
        )
        return
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(PetroleumBgDark, PetroleumBgLight, PetroleumBgDark)
                )
            )
    ) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = {
                SnackbarHost(hostState = snackbarHostState) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = SurfaceElevated,
                        contentColor = TextPrimary
                    )
                }
            },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        containerColor = SurfaceCard,
                        contentColor = TextPrimary,
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        MainTab.entries.forEach { tab ->
                            val selected = uiState.activeTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(tab) },
                                modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}"),
                                icon = {
                                    Icon(
                                        imageVector = tabIcon(tab),
                                        contentDescription = tab.labelEs
                                    )
                                },
                                label = {
                                    Text(
                                        text = tab.labelEs,
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = AmberGold,
                                    selectedTextColor = AmberGold,
                                    indicatorColor = SafeSurface,
                                    unselectedIconColor = TextSecondary,
                                    unselectedTextColor = TextSecondary
                                )
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(
                        modifier = Modifier
                            .fillMaxHeight()
                            .windowInsetsPadding(WindowInsets.navigationBars),
                        containerColor = SurfaceCard,
                        contentColor = TextPrimary
                    ) {
                        MainTab.entries.forEach { tab ->
                            val selected = uiState.activeTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(tab) },
                                modifier = Modifier.testTag("rail_tab_${tab.name.lowercase()}"),
                                icon = {
                                    Icon(
                                        imageVector = tabIcon(tab),
                                        contentDescription = tab.labelEs
                                    )
                                },
                                label = {
                                    Text(
                                        text = tab.labelEs,
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = AmberGold,
                                    selectedTextColor = AmberGold,
                                    indicatorColor = SafeSurface,
                                    unselectedIconColor = TextSecondary,
                                    unselectedTextColor = TextSecondary
                                )
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    when (uiState.activeTab) {
                        MainTab.SCAN -> ScanScreen(
                            inputText = uiState.inputText,
                            result = uiState.currentResult,
                            selectedAnomaly = uiState.selectedAnomaly,
                            onInputChange = viewModel::updateInputText,
                            onAnalyze = viewModel::analyzeCurrentInput,
                            onClear = viewModel::clearInput,
                            onPresetClick = viewModel::applySamplePreset,
                            onSelectAnomaly = viewModel::selectAnomaly,
                            onCopiedSkeleton = viewModel::showMessage,
                            onOpenTutorial = { viewModel.selectTab(MainTab.TUTORIAL) }
                        )
                        MainTab.HISTORY -> HistoryScreen(
                            items = uiState.historyItems,
                            totalCount = uiState.totalHistoryCount,
                            activeFilter = uiState.historyFilter,
                            searchQuery = uiState.historyQuery,
                            onFilterChange = viewModel::setHistoryFilter,
                            onSearchQueryChange = viewModel::setHistoryQuery,
                            onInspectItem = viewModel::inspectHistoryItem,
                            onDeleteItem = viewModel::deleteHistoryItem,
                            onClearAll = viewModel::clearAllHistory,
                            onBackToScan = { viewModel.selectTab(MainTab.SCAN) }
                        )
                        MainTab.SETTINGS -> SettingsScreen(
                            totalScans = uiState.totalHistoryCount,
                            highRiskScans = uiState.highRiskCount,
                            onOpenTutorial = { viewModel.selectTab(MainTab.TUTORIAL) },
                            onClearHistory = viewModel::clearAllHistory,
                            onBackToScan = { viewModel.selectTab(MainTab.SCAN) }
                        )
                        MainTab.TUTORIAL -> {
                            // Handled above by uiState.showOnboarding
                        }
                    }
                }
            }
        }
    }
}

private fun tabIcon(tab: MainTab): ImageVector = when (tab) {
    MainTab.SCAN -> Icons.Rounded.CenterFocusWeak
    MainTab.HISTORY -> Icons.Rounded.History
    MainTab.TUTORIAL -> Icons.AutoMirrored.Rounded.MenuBook
    MainTab.SETTINGS -> Icons.Rounded.Settings
}
