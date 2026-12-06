package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ai.configureAppCheck
import com.example.data.TvNavSection
import com.example.ui.NovaTvUiState
import com.example.ui.NovaTvViewModel
import com.example.ui.components.LiquidGlassAuroraBackdrop
import com.example.ui.components.TvRemoteSimulatorDock
import com.example.ui.components.TvSidebarRail
import com.example.ui.screens.TvAppsLauncherHomeScreen
import com.example.ui.screens.TvFavoritesAlignedScreen
import com.example.ui.screens.TvGeminiAssistantScreen
import com.example.ui.screens.TvLauncherSettingsScreen
import com.example.ui.screens.TvSearchAppsScreen
import com.example.ui.screens.TvTopGlassHeaderBar
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure Firebase App Check with launch intent BEFORE UI, ViewModels, or Firebase operations
        configureAppCheck(this, intent)

        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                NovaTvApp()
            }
        }
    }
}

@Composable
fun NovaTvApp(
    viewModel: NovaTvViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    BackHandler(enabled = uiState.selectedSection != TvNavSection.APPS) {
        viewModel.navigateBack()
    }

    val backdropTheme = uiState.activeBackdropTheme
    val activeAccent = uiState.focusedApp?.accentColor ?: backdropTheme.accentColor

    Box(
        modifier = Modifier
            .fillMaxSize()
            .onPreviewKeyEvent { keyEvent ->
                if (keyEvent.type == KeyEventType.KeyDown && keyEvent.key == Key.Back) {
                    viewModel.navigateBack()
                } else {
                    false
                }
            }
            .testTag("nova_tv_root")
    ) {
        // Full-Screen Frosted Liquid Glass Aurora Backdrop
        LiquidGlassAuroraBackdrop(
            artworkRes = backdropTheme.artworkRes,
            accentColor = activeAccent,
            ambientGlowEnabled = uiState.userSettings.ambientGlowEnabled
        )

        Row(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {
            // Left Floating Frosted Glass Sidebar Rail
            TvSidebarRail(
                selectedSection = uiState.selectedSection,
                installedCount = uiState.installedApps.size,
                pinnedCount = uiState.pinnedApps.size,
                onSelectSection = viewModel::selectNavSection
            )

            // Right Aligned Content Area: Top Glass Header Bar + Active Screen
            Column(modifier = Modifier.weight(1f)) {
                TvTopGlassHeaderBar(
                    sectionTitle = uiState.selectedSection.title,
                    installedAppsCount = uiState.installedApps.size,
                    statusNotice = uiState.statusNotice,
                    onRefreshApps = viewModel::refreshInstalledApps,
                    onOpenSystemSettings = viewModel::openSystemSettings
                )

                Box(modifier = Modifier.weight(1f)) {
                    TvLauncherSectionContent(
                        uiState = uiState,
                        viewModel = viewModel
                    )
                }
            }
        }

        // Unobtrusive Collapsible Glass D-Pad Remote Control Dock
        TvRemoteSimulatorDock(
            isVisible = uiState.userSettings.showRemoteSimulator,
            onToggleVisibility = {
                viewModel.setShowRemoteSimulator(!uiState.userSettings.showRemoteSimulator)
            },
            onOkPressed = {
                when (uiState.selectedSection) {
                    TvNavSection.AI_ASSISTANT -> viewModel.sendAiPrompt(null)
                    else -> uiState.focusedApp?.let { viewModel.launchApp(it) }
                }
            },
            onBackPressed = { viewModel.navigateBack() },
            onHomePressed = { viewModel.selectNavSection(TvNavSection.APPS) },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(16.dp)
        )
    }
}

@Composable
private fun TvLauncherSectionContent(
    uiState: NovaTvUiState,
    viewModel: NovaTvViewModel
) {
    when (uiState.selectedSection) {
        TvNavSection.APPS -> {
            TvAppsLauncherHomeScreen(
                uiState = uiState,
                onLaunchApp = viewModel::launchApp,
                onFocusApp = viewModel::onAppFocused,
                onTogglePin = viewModel::togglePinApp,
                onOpenAppInfo = viewModel::openAppInfo,
                onRefreshApps = viewModel::refreshInstalledApps
            )
        }

        TvNavSection.FAVORITES -> {
            TvFavoritesAlignedScreen(
                uiState = uiState,
                onLaunchApp = viewModel::launchApp,
                onFocusApp = viewModel::onAppFocused,
                onTogglePin = viewModel::togglePinApp,
                onMovePinned = viewModel::movePinnedApp,
                onBrowseAllApps = { viewModel.selectNavSection(TvNavSection.APPS) }
            )
        }

        TvNavSection.AI_ASSISTANT -> {
            TvGeminiAssistantScreen(
                uiState = uiState,
                onInputChange = viewModel::updateAiInputQuery,
                onSendPrompt = viewModel::sendAiPrompt,
                onClearChat = viewModel::clearAiChat
            )
        }

        TvNavSection.SEARCH -> {
            TvSearchAppsScreen(
                uiState = uiState,
                onQueryChange = viewModel::updateSearchQuery,
                onAppendChar = viewModel::appendSearchChar,
                onBackspace = viewModel::backspaceSearchQuery,
                onClearQuery = viewModel::clearSearchQuery,
                onLaunchApp = viewModel::launchApp,
                onFocusApp = viewModel::onAppFocused,
                onTogglePin = viewModel::togglePinApp
            )
        }

        TvNavSection.SETTINGS -> {
            TvLauncherSettingsScreen(
                uiState = uiState,
                onSelectGridColumns = viewModel::setGridColumns,
                onToggleSortAlphabetical = viewModel::setSortAlphabetical,
                onToggleShowLabels = viewModel::setShowAppLabels,
                onSelectBackdropTheme = viewModel::setBackdropThemeIndex,
                onToggleAmbientGlow = viewModel::setAmbientGlow,
                onToggleRemoteSimulator = viewModel::setShowRemoteSimulator,
                onOpenSystemSettings = viewModel::openSystemSettings
            )
        }
    }
}
