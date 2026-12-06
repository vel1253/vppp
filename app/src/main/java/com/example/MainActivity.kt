package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.TvNavSection
import com.example.ui.NovaTvUiState
import com.example.ui.NovaTvViewModel
import com.example.ui.TvScreenDestination
import com.example.ui.components.TvRemoteSimulatorDock
import com.example.ui.components.TvSidebarRail
import com.example.ui.screens.TvHomeBrowseScreen
import com.example.ui.screens.TvLiveChannelsScreen
import com.example.ui.screens.TvMediaDetailsScreen
import com.example.ui.screens.TvSearchAndCatalogScreen
import com.example.ui.screens.TvSettingsScreen
import com.example.ui.screens.TvVideoPlayerScreen
import com.example.ui.screens.TvWatchlistScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.TvBackgroundDark

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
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

    BackHandler(
        enabled = uiState.currentDestination !is TvScreenDestination.Browse ||
            uiState.selectedSection != TvNavSection.HOME
    ) {
        viewModel.navigateBack()
    }

    val ambientAccentColor by animateColorAsState(
        targetValue = if (uiState.userSettings.ambientGlowEnabled) {
            uiState.focusedPreviewItem.accentColor.copy(alpha = 0.16f)
        } else {
            Color.Transparent
        },
        animationSpec = tween(durationMillis = 550),
        label = "ambient_tv_glow"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(TvBackgroundDark)
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        ambientAccentColor,
                        TvBackgroundDark
                    ),
                    radius = 1400f
                )
            )
            .onPreviewKeyEvent { keyEvent ->
                if (keyEvent.type == KeyEventType.KeyDown && keyEvent.key == Key.Back) {
                    viewModel.navigateBack()
                } else {
                    false
                }
            }
            .testTag("nova_tv_root")
    ) {
        when (val destination = uiState.currentDestination) {
            is TvScreenDestination.VideoPlayer -> {
                TvVideoPlayerScreen(
                    playerDest = destination,
                    onBack = { finalPosMs ->
                        if (!destination.isLiveStream) {
                            viewModel.savePlaybackPosition(destination.mediaId, finalPosMs)
                        }
                        viewModel.navigateBack()
                    }
                )
            }

            is TvScreenDestination.Details -> {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .windowInsetsPadding(WindowInsets.safeDrawing)
                ) {
                    TvSidebarRail(
                        selectedSection = uiState.selectedSection,
                        watchlistCount = uiState.userSettings.watchlistIds.size,
                        onSelectSection = viewModel::selectNavSection
                    )
                    TvMediaDetailsScreen(
                        mediaItem = destination.mediaItem,
                        isInWatchlist = uiState.userSettings.watchlistIds.contains(destination.mediaItem.id),
                        savedPositionMs = uiState.userSettings.playbackPositionsMs[destination.mediaItem.id] ?: 0L,
                        watchlistIds = uiState.userSettings.watchlistIds,
                        onBack = { viewModel.navigateBack() },
                        onPlayNow = { resume ->
                            viewModel.playMedia(destination.mediaItem, resumeFromSaved = resume)
                        },
                        onToggleWatchlist = {
                            viewModel.toggleWatchlist(destination.mediaItem.id)
                        },
                        onSelectRelatedItem = { related ->
                            viewModel.openMediaDetails(related)
                        },
                        onFocusItem = viewModel::onMediaItemFocused,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            is TvScreenDestination.Browse -> {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .windowInsetsPadding(WindowInsets.safeDrawing)
                ) {
                    TvSidebarRail(
                        selectedSection = uiState.selectedSection,
                        watchlistCount = uiState.userSettings.watchlistIds.size,
                        onSelectSection = viewModel::selectNavSection
                    )

                    Box(modifier = Modifier.weight(1f)) {
                        TvSectionContent(
                            uiState = uiState,
                            viewModel = viewModel
                        )
                    }
                }
            }
        }

        // Interactive TV D-Pad Remote Control Simulator Dock (allows full D-Pad testing on touch screens & emulators)
        if (uiState.currentDestination !is TvScreenDestination.VideoPlayer) {
            TvRemoteSimulatorDock(
                isVisible = uiState.userSettings.showRemoteSimulator,
                onToggleVisibility = {
                    viewModel.setShowRemoteSimulator(!uiState.userSettings.showRemoteSimulator)
                },
                onOkPressed = {
                    when (val dest = uiState.currentDestination) {
                        is TvScreenDestination.Browse -> {
                            if (uiState.selectedSection == TvNavSection.LIVE_TV) {
                                viewModel.playLiveChannel(uiState.selectedLiveChannel)
                            } else {
                                viewModel.openMediaDetails(uiState.focusedPreviewItem)
                            }
                        }
                        is TvScreenDestination.Details -> {
                            viewModel.playMedia(dest.mediaItem, resumeFromSaved = true)
                        }
                        is TvScreenDestination.VideoPlayer -> Unit
                    }
                },
                onBackPressed = { viewModel.navigateBack() },
                onHomePressed = { viewModel.selectNavSection(TvNavSection.HOME) },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(16.dp)
            )
        }
    }
}

@Composable
private fun TvSectionContent(
    uiState: NovaTvUiState,
    viewModel: NovaTvViewModel
) {
    when (uiState.selectedSection) {
        TvNavSection.HOME -> {
            TvHomeBrowseScreen(
                uiState = uiState,
                onSelectHeroIndex = viewModel::updateFeaturedHeroIndex,
                onStepHero = viewModel::stepFeaturedHero,
                onMediaFocused = viewModel::onMediaItemFocused,
                onOpenDetails = viewModel::openMediaDetails,
                onPlayMedia = { viewModel.playMedia(it, resumeFromSaved = true) },
                onToggleWatchlist = { viewModel.toggleWatchlist(it.id) },
                onPlayLiveChannel = viewModel::playLiveChannel
            )
        }

        TvNavSection.MOVIES -> {
            TvSearchAndCatalogScreen(
                uiState = uiState,
                isSearchMode = false,
                onQueryChange = viewModel::updateSearchQuery,
                onAppendChar = viewModel::appendSearchChar,
                onBackspace = viewModel::backspaceSearchQuery,
                onClearQuery = viewModel::clearSearchQuery,
                onSelectCategory = viewModel::selectCategoryFilter,
                onOpenDetails = viewModel::openMediaDetails,
                onMediaFocused = viewModel::onMediaItemFocused
            )
        }

        TvNavSection.LIVE_TV -> {
            TvLiveChannelsScreen(
                uiState = uiState,
                onSelectChannel = viewModel::selectLiveChannelPreview,
                onPlayChannel = viewModel::playLiveChannel
            )
        }

        TvNavSection.WATCHLIST -> {
            TvWatchlistScreen(
                uiState = uiState,
                onOpenDetails = viewModel::openMediaDetails,
                onPlayMedia = { viewModel.playMedia(it, resumeFromSaved = true) },
                onMediaFocused = viewModel::onMediaItemFocused,
                onBrowseHome = { viewModel.selectNavSection(TvNavSection.HOME) }
            )
        }

        TvNavSection.SEARCH -> {
            TvSearchAndCatalogScreen(
                uiState = uiState,
                isSearchMode = true,
                onQueryChange = viewModel::updateSearchQuery,
                onAppendChar = viewModel::appendSearchChar,
                onBackspace = viewModel::backspaceSearchQuery,
                onClearQuery = viewModel::clearSearchQuery,
                onSelectCategory = viewModel::selectCategoryFilter,
                onOpenDetails = viewModel::openMediaDetails,
                onMediaFocused = viewModel::onMediaItemFocused
            )
        }

        TvNavSection.SETTINGS -> {
            TvSettingsScreen(
                uiState = uiState,
                onToggleRemoteSimulator = viewModel::setShowRemoteSimulator,
                onToggleAmbientGlow = viewModel::setAmbientGlow,
                onSelectQuality = viewModel::setPreferredQuality,
                onSelectAudioMode = viewModel::setAudioOutputMode
            )
        }
    }
}
