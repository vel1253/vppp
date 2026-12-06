package com.example.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Backspace
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Label
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SettingsRemote
import androidx.compose.material.icons.filled.Wallpaper
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.GlassThemeCatalog
import com.example.data.InstalledTvApp
import com.example.ui.NovaTvUiState
import com.example.ui.components.GlassPanel
import com.example.ui.components.TvBadgeChip
import com.example.ui.components.TvFocusableActionButton
import com.example.ui.components.liquidGlass
import com.example.ui.theme.TvAmberAccent
import com.example.ui.theme.TvCyanPrimary
import com.example.ui.theme.TvEmeraldLive
import com.example.ui.theme.TvTextPrimary
import com.example.ui.theme.TvTextSecondary
import com.example.ui.theme.TvVioletSecondary
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun TvTopGlassHeaderBar(
    sectionTitle: String,
    installedAppsCount: Int,
    statusNotice: String?,
    onRefreshApps: () -> Unit,
    onOpenSystemSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            delay(15_000L)
        }
    }

    val timeText = remember(nowMillis) {
        SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date(nowMillis))
    }
    val dateText = remember(nowMillis) {
        SimpleDateFormat("EEE, MMM d", Locale.getDefault()).format(Date(nowMillis))
    }

    GlassPanel(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 18.dp, end = 20.dp, top = 16.dp),
        shape = RoundedCornerShape(22.dp),
        accentColor = TvCyanPrimary,
        glassAlpha = 0.16f,
        cornerRadiusDp = 22.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Left: Section Title + Installed App Counter
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = sectionTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    color = TvTextPrimary
                )
                TvBadgeChip(
                    text = "$installedAppsCount APPS",
                    contentColor = TvCyanPrimary
                )
                if (!statusNotice.isNullOrBlank()) {
                    TvBadgeChip(
                        text = statusNotice,
                        backgroundColor = TvEmeraldLive.copy(alpha = 0.24f),
                        contentColor = TvEmeraldLive,
                        borderColor = TvEmeraldLive.copy(alpha = 0.65f)
                    )
                }
            }

            // Right: Refresh, Android System Settings, and Live Clock
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .liquidGlass(
                            shape = CircleShape,
                            glassAlpha = 0.16f,
                            cornerRadiusDp = 20.dp
                        )
                        .clickable(onClick = onRefreshApps)
                        .testTag("header_refresh_apps_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Refresh Installed Apps",
                        tint = TvTextPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .liquidGlass(
                            shape = CircleShape,
                            glassAlpha = 0.16f,
                            cornerRadiusDp = 20.dp
                        )
                        .clickable(onClick = onOpenSystemSettings)
                        .testTag("header_system_settings_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = "Android Device Settings",
                        tint = TvTextPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = timeText,
                        style = MaterialTheme.typography.titleLarge,
                        color = TvTextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = dateText,
                        style = MaterialTheme.typography.labelMedium,
                        color = TvTextSecondary
                    )
                }
            }
        }
    }
}

@Composable
fun TvAppsLauncherHomeScreen(
    uiState: NovaTvUiState,
    onLaunchApp: (InstalledTvApp) -> Unit,
    onFocusApp: (InstalledTvApp) -> Unit,
    onTogglePin: (InstalledTvApp) -> Unit,
    onOpenAppInfo: (InstalledTvApp) -> Unit,
    onRefreshApps: () -> Unit,
    modifier: Modifier = Modifier
) {
    val allApps = uiState.sortedInstalledApps
    val pinnedApps = uiState.pinnedApps
    val pinnedSet = remember(uiState.userSettings.pinnedPackageNames) {
        uiState.userSettings.pinnedPackageNames.toSet()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(start = 18.dp, end = 20.dp, top = 14.dp, bottom = 14.dp)
            .testTag("tv_apps_launcher_home"),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (uiState.isLoadingApps) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                GlassPanel(
                    shape = RoundedCornerShape(24.dp),
                    accentColor = TvCyanPrimary,
                    glassAlpha = 0.18f
                ) {
                    Column(
                        modifier = Modifier.padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        CircularProgressIndicator(color = TvCyanPrimary)
                        Text(
                            text = "Loading Installed Apps...",
                            style = MaterialTheme.typography.titleMedium,
                            color = TvTextPrimary
                        )
                    }
                }
            }
        } else if (allApps.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                GlassPanel(
                    shape = RoundedCornerShape(24.dp),
                    accentColor = TvCyanPrimary,
                    glassAlpha = 0.18f
                ) {
                    Column(
                        modifier = Modifier.padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Apps,
                            contentDescription = null,
                            tint = TvCyanPrimary,
                            modifier = Modifier.size(44.dp)
                        )
                        Text(
                            text = "No Other Launchable Apps Detected",
                            style = MaterialTheme.typography.headlineMedium,
                            color = TvTextPrimary
                        )
                        Text(
                            text = "Install apps on your Android TV device and tap Refresh to display them here.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TvTextSecondary,
                            textAlign = TextAlign.Center
                        )
                        TvFocusableActionButton(
                            text = "Refresh Apps",
                            icon = Icons.Default.Refresh,
                            onClick = onRefreshApps,
                            testTagName = "empty_refresh_apps_button"
                        )
                    }
                }
            }
        } else {
            // Responsive Fixed-Column Aligned Grid so every app row is crisp, symmetrical, and evenly aligned
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                val maxSafeCols = ((maxWidth.value / 138f).toInt()).coerceIn(2, 6)
                val effectiveColumns = uiState.userSettings.gridColumns.coerceIn(2, maxSafeCols)

                LazyVerticalGrid(
                    columns = GridCells.Fixed(effectiveColumns),
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    contentPadding = PaddingValues(top = 4.dp, bottom = 12.dp)
                ) {
                    // Pinned Favorites Row (when apps are pinned)
                    if (pinnedApps.isNotEmpty()) {
                        item(
                            key = "pinned_section_header",
                            span = { GridItemSpan(effectiveColumns) }
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.PushPin,
                                        contentDescription = null,
                                        tint = TvAmberAccent,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = "Pinned Favorites",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = TvTextPrimary
                                    )
                                }

                                LazyRow(
                                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                                    contentPadding = PaddingValues(vertical = 2.dp)
                                ) {
                                    items(pinnedApps, key = { "pinned_${it.packageName}" }) { app ->
                                        GlassInstalledAppTile(
                                            app = app,
                                            isPinned = true,
                                            showLabel = uiState.userSettings.showAppLabels,
                                            onClick = { onLaunchApp(app) },
                                            onFocused = { onFocusApp(app) },
                                            onTogglePin = { onTogglePin(app) },
                                            modifier = Modifier.width(136.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(6.dp))

                                Text(
                                    text = "All Installed Apps",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = TvTextPrimary
                                )
                            }
                        }
                    }

                    // Uniform Symmetrically Aligned App Tiles
                    items(allApps, key = { "app_${it.packageName}" }) { app ->
                        GlassInstalledAppTile(
                            app = app,
                            isPinned = pinnedSet.contains(app.packageName),
                            showLabel = uiState.userSettings.showAppLabels,
                            onClick = { onLaunchApp(app) },
                            onFocused = { onFocusApp(app) },
                            onTogglePin = { onTogglePin(app) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            // Focused App Aligned Quick-Action Dock at Bottom
            uiState.focusedApp?.let { focused ->
                val isPinned = pinnedSet.contains(focused.packageName)
                GlassPanel(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    accentColor = focused.accentColor,
                    glassAlpha = 0.18f,
                    cornerRadiusDp = 20.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            GlassAppIconBadge(app = focused, sizeDp = 42)
                            Column {
                                Text(
                                    text = focused.label,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TvTextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = if (focused.isLeanbackApp) "Android TV App • ${focused.packageName}" else focused.packageName,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TvTextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            TvFocusableActionButton(
                                text = "Open",
                                icon = Icons.AutoMirrored.Filled.OpenInNew,
                                onClick = { onLaunchApp(focused) },
                                isPrimary = true,
                                accentColor = focused.accentColor,
                                testTagName = "focused_app_open_button"
                            )
                            TvFocusableActionButton(
                                text = if (isPinned) "Unpin" else "Pin",
                                icon = if (isPinned) Icons.Default.PushPin else Icons.Outlined.PushPin,
                                onClick = { onTogglePin(focused) },
                                isPrimary = false,
                                accentColor = TvAmberAccent,
                                testTagName = "focused_app_pin_button"
                            )
                            TvFocusableActionButton(
                                text = "Info",
                                icon = Icons.Default.Info,
                                onClick = { onOpenAppInfo(focused) },
                                isPrimary = false,
                                testTagName = "focused_app_info_button"
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun GlassInstalledAppTile(
    app: InstalledTvApp,
    isPinned: Boolean,
    showLabel: Boolean,
    onClick: () -> Unit,
    onFocused: () -> Unit,
    onTogglePin: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isFocused) 1.07f else 1.0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "app_tile_scale"
    )

    Box(
        modifier = modifier
            .aspectRatio(1.0f)
            .scale(scale)
            .liquidGlass(
                shape = RoundedCornerShape(22.dp),
                accentColor = app.accentColor,
                isFocused = isFocused,
                isSelected = isPinned,
                glassAlpha = if (isFocused) 0.24f else 0.14f,
                borderWidth = if (isFocused) 2.4.dp else 1.2.dp,
                cornerRadiusDp = 22.dp
            )
            .onFocusChanged { if (it.isFocused) onFocused() }
            .focusable(interactionSource = interactionSource)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(12.dp)
            .testTag("installed_app_tile_${app.packageName}")
    ) {
        // Quick Pin Icon in top-right corner
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .size(28.dp)
                .clip(CircleShape)
                .background(
                    if (isPinned) TvAmberAccent.copy(alpha = 0.26f) else Color.White.copy(alpha = 0.08f)
                )
                .border(
                    1.dp,
                    if (isPinned) TvAmberAccent.copy(alpha = 0.7f) else Color.White.copy(alpha = 0.2f),
                    CircleShape
                )
                .clickable(onClick = onTogglePin)
                .testTag("pin_app_${app.packageName}"),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (isPinned) Icons.Default.PushPin else Icons.Outlined.PushPin,
                contentDescription = if (isPinned) "Unpin ${app.label}" else "Pin ${app.label}",
                tint = if (isPinned) TvAmberAccent else TvTextSecondary,
                modifier = Modifier.size(14.dp)
            )
        }

        // Perfectly Centered App Icon + Aligned Label
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            GlassAppIconBadge(app = app, sizeDp = 58)

            if (showLabel) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = app.label,
                    style = MaterialTheme.typography.labelLarge,
                    color = TvTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun GlassAppIconBadge(
    app: InstalledTvApp,
    sizeDp: Int
) {
    Box(
        modifier = Modifier
            .size(sizeDp.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.linearGradient(
                    listOf(
                        Color.White.copy(alpha = 0.20f),
                        Color.White.copy(alpha = 0.06f)
                    )
                )
            )
            .border(1.dp, Color.White.copy(alpha = 0.35f), RoundedCornerShape(16.dp)),
        contentAlignment = Alignment.Center
    ) {
        if (app.iconBitmap != null) {
            Image(
                bitmap = app.iconBitmap,
                contentDescription = app.label,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(5.dp)
                    .clip(RoundedCornerShape(12.dp))
            )
        } else {
            Icon(
                imageVector = Icons.Default.Apps,
                contentDescription = app.label,
                tint = app.accentColor,
                modifier = Modifier.size((sizeDp * 0.55f).dp)
            )
        }
    }
}

@Composable
fun TvFavoritesAlignedScreen(
    uiState: NovaTvUiState,
    onLaunchApp: (InstalledTvApp) -> Unit,
    onFocusApp: (InstalledTvApp) -> Unit,
    onTogglePin: (InstalledTvApp) -> Unit,
    onMovePinned: (String, Int) -> Unit,
    onBrowseAllApps: () -> Unit,
    modifier: Modifier = Modifier
) {
    val pinned = uiState.pinnedApps

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(start = 18.dp, end = 20.dp, top = 14.dp, bottom = 16.dp)
            .testTag("tv_favorites_screen"),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (pinned.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                GlassPanel(
                    modifier = Modifier.width(460.dp),
                    shape = RoundedCornerShape(26.dp),
                    accentColor = TvAmberAccent,
                    glassAlpha = 0.17f
                ) {
                    Column(
                        modifier = Modifier.padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.PushPin,
                            contentDescription = null,
                            tint = TvAmberAccent,
                            modifier = Modifier.size(44.dp)
                        )
                        Text(
                            text = "No Pinned Apps Yet",
                            style = MaterialTheme.typography.headlineMedium,
                            color = TvTextPrimary
                        )
                        Text(
                            text = "Pin any installed app from the Apps grid to arrange and align your personal TV dock in any order.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TvTextSecondary,
                            textAlign = TextAlign.Center
                        )
                        TvFocusableActionButton(
                            text = "Go to All Apps",
                            icon = Icons.Default.Apps,
                            onClick = onBrowseAllApps,
                            testTagName = "go_to_all_apps_button"
                        )
                    }
                }
            }
        } else {
            Text(
                text = "Use arrows on each glass card to align your favorite apps in your preferred order.",
                style = MaterialTheme.typography.bodyMedium,
                color = TvTextSecondary
            )

            BoxWithConstraints(modifier = Modifier.weight(1f)) {
                val maxSafeCols = ((maxWidth.value / 172f).toInt()).coerceIn(2, 5)
                val cols = uiState.userSettings.gridColumns.coerceIn(2, maxSafeCols)

                LazyVerticalGrid(
                    columns = GridCells.Fixed(cols),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    items(pinned, key = { "fav_${it.packageName}" }) { app ->
                        val index = pinned.indexOf(app)
                        GlassPanel(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onLaunchApp(app) }
                                .onFocusChanged { if (it.isFocused) onFocusApp(app) }
                                .focusable(),
                            shape = RoundedCornerShape(22.dp),
                            accentColor = app.accentColor,
                            isSelected = true,
                            glassAlpha = 0.17f
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                GlassAppIconBadge(app = app, sizeDp = 56)
                                Text(
                                    text = app.label,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TvTextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.Center
                                )
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    IconButton(
                                        onClick = { onMovePinned(app.packageName, -1) },
                                        enabled = index > 0,
                                        modifier = Modifier.size(34.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.ChevronLeft,
                                            contentDescription = "Align Left",
                                            tint = if (index > 0) TvCyanPrimary else TvTextSecondary.copy(alpha = 0.35f)
                                        )
                                    }
                                    IconButton(
                                        onClick = { onTogglePin(app) },
                                        modifier = Modifier.size(34.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.PushPin,
                                            contentDescription = "Unpin ${app.label}",
                                            tint = TvAmberAccent,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    IconButton(
                                        onClick = { onMovePinned(app.packageName, 1) },
                                        enabled = index < pinned.lastIndex,
                                        modifier = Modifier.size(34.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.ChevronRight,
                                            contentDescription = "Align Right",
                                            tint = if (index < pinned.lastIndex) TvCyanPrimary else TvTextSecondary.copy(alpha = 0.35f)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TvSearchAppsScreen(
    uiState: NovaTvUiState,
    onQueryChange: (String) -> Unit,
    onAppendChar: (String) -> Unit,
    onBackspace: () -> Unit,
    onClearQuery: () -> Unit,
    onLaunchApp: (InstalledTvApp) -> Unit,
    onFocusApp: (InstalledTvApp) -> Unit,
    onTogglePin: (InstalledTvApp) -> Unit,
    modifier: Modifier = Modifier
) {
    val quickKeys = listOf("A", "B", "C", "D", "E", "G", "H", "M", "N", "P", "S", "T", "V", "Y")
    val pinnedSet = remember(uiState.userSettings.pinnedPackageNames) {
        uiState.userSettings.pinnedPackageNames.toSet()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(start = 18.dp, end = 20.dp, top = 14.dp, bottom = 16.dp)
            .testTag("tv_search_apps_screen"),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        GlassPanel(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            accentColor = TvCyanPrimary,
            glassAlpha = 0.16f
        ) {
            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = onQueryChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("tv_search_input"),
                placeholder = {
                    Text(
                        text = "Search your installed apps by name...",
                        color = TvTextSecondary
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search Apps",
                        tint = TvCyanPrimary
                    )
                },
                trailingIcon = {
                    if (uiState.searchQuery.isNotEmpty()) {
                        Icon(
                            imageVector = Icons.Default.Clear,
                            contentDescription = "Clear Search",
                            tint = TvTextPrimary,
                            modifier = Modifier.clickable { onClearQuery() }
                        )
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color.Transparent,
                    unfocusedBorderColor = Color.Transparent,
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    focusedTextColor = TvTextPrimary,
                    unfocusedTextColor = TvTextPrimary
                )
            )
        }

        // Frosted Glass D-Pad Keyboard Strip
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            items(quickKeys) { keyChar ->
                Box(
                    modifier = Modifier
                        .liquidGlass(
                            shape = RoundedCornerShape(10.dp),
                            glassAlpha = 0.16f,
                            cornerRadiusDp = 10.dp
                        )
                        .clickable { onAppendChar(keyChar) }
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = keyChar,
                        style = MaterialTheme.typography.labelLarge,
                        color = TvTextPrimary
                    )
                }
            }
            item {
                Box(
                    modifier = Modifier
                        .liquidGlass(
                            shape = RoundedCornerShape(10.dp),
                            accentColor = TvAmberAccent,
                            glassAlpha = 0.18f,
                            cornerRadiusDp = 10.dp
                        )
                        .clickable { onBackspace() }
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Backspace,
                        contentDescription = "Backspace",
                        tint = TvAmberAccent,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        BoxWithConstraints(modifier = Modifier.weight(1f)) {
            val maxSafeCols = ((maxWidth.value / 138f).toInt()).coerceIn(2, 6)
            val cols = uiState.userSettings.gridColumns.coerceIn(2, maxSafeCols)

            LazyVerticalGrid(
                columns = GridCells.Fixed(cols),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                items(uiState.filteredSearchApps, key = { "search_${it.packageName}" }) { app ->
                    GlassInstalledAppTile(
                        app = app,
                        isPinned = pinnedSet.contains(app.packageName),
                        showLabel = uiState.userSettings.showAppLabels,
                        onClick = { onLaunchApp(app) },
                        onFocused = { onFocusApp(app) },
                        onTogglePin = { onTogglePin(app) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
fun TvLauncherSettingsScreen(
    uiState: NovaTvUiState,
    onSelectGridColumns: (Int) -> Unit,
    onToggleSortAlphabetical: (Boolean) -> Unit,
    onToggleShowLabels: (Boolean) -> Unit,
    onSelectBackdropTheme: (Int) -> Unit,
    onToggleAmbientGlow: (Boolean) -> Unit,
    onToggleRemoteSimulator: (Boolean) -> Unit,
    onOpenSystemSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val settings = uiState.userSettings
    val columnOptions = listOf(3, 4, 5, 6)

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("tv_settings_screen"),
        contentPadding = PaddingValues(start = 18.dp, end = 20.dp, top = 14.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Grid Alignment Columns Selector
        item {
            GlassPanel(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                accentColor = TvCyanPrimary,
                glassAlpha = 0.16f
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.GridView,
                            contentDescription = null,
                            tint = TvCyanPrimary,
                            modifier = Modifier.size(26.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "App Grid Alignment (Columns per Row)",
                                style = MaterialTheme.typography.titleMedium,
                                color = TvTextPrimary
                            )
                            Text(
                                text = "Choose how many glass app tiles align cleanly across each row.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TvTextSecondary
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        columnOptions.forEach { cols ->
                            val isSelected = settings.gridColumns == cols
                            Box(
                                modifier = Modifier
                                    .liquidGlass(
                                        shape = RoundedCornerShape(12.dp),
                                        accentColor = TvCyanPrimary,
                                        isSelected = isSelected,
                                        glassAlpha = if (isSelected) 0.28f else 0.12f,
                                        cornerRadiusDp = 12.dp
                                    )
                                    .clickable { onSelectGridColumns(cols) }
                                    .padding(horizontal = 18.dp, vertical = 10.dp)
                                    .testTag("grid_cols_$cols")
                            ) {
                                Text(
                                    text = "$cols Columns",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (isSelected) Color.White else TvTextPrimary
                                )
                            }
                        }
                    }
                }
            }
        }

        // 2. Liquid Glass Backdrop Theme Picker
        item {
            GlassPanel(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                accentColor = TvVioletSecondary,
                glassAlpha = 0.16f
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Wallpaper,
                            contentDescription = null,
                            tint = TvVioletSecondary,
                            modifier = Modifier.size(26.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "Frosted Glass Aurora Theme",
                            style = MaterialTheme.typography.titleMedium,
                            color = TvTextPrimary
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(GlassThemeCatalog.themes) { theme ->
                            val isSelected = settings.backdropThemeIndex == theme.id
                            Box(
                                modifier = Modifier
                                    .liquidGlass(
                                        shape = RoundedCornerShape(14.dp),
                                        accentColor = theme.accentColor,
                                        isSelected = isSelected,
                                        glassAlpha = if (isSelected) 0.28f else 0.12f,
                                        cornerRadiusDp = 14.dp
                                    )
                                    .clickable { onSelectBackdropTheme(theme.id) }
                                    .padding(horizontal = 16.dp, vertical = 10.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (isSelected) {
                                        Icon(
                                            imageVector = Icons.Default.CheckCircle,
                                            contentDescription = null,
                                            tint = theme.accentColor,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                    }
                                    Text(
                                        text = theme.name,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = TvTextPrimary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 3. Toggles Row (Sort, Labels, Glow, Remote)
        item {
            GlassSettingSwitchCard(
                icon = Icons.AutoMirrored.Filled.Sort,
                tint = TvCyanPrimary,
                title = "Sort Apps Alphabetically (A–Z)",
                subtitle = "Disable to prioritize native Android TV Leanback apps first.",
                checked = settings.sortAlphabetical,
                onCheckedChange = onToggleSortAlphabetical
            )
        }

        item {
            GlassSettingSwitchCard(
                icon = Icons.Default.Label,
                tint = TvAmberAccent,
                title = "Show App Names Under Icons",
                subtitle = "Keep labels visible or switch to a minimalist glass icon-only layout.",
                checked = settings.showAppLabels,
                onCheckedChange = onToggleShowLabels
            )
        }

        item {
            GlassSettingSwitchCard(
                icon = Icons.Default.Wallpaper,
                tint = TvEmeraldLive,
                title = "Dynamic Glass Aurora Refraction",
                subtitle = "Projects luminous blurred light behind all frosted glass tiles.",
                checked = settings.ambientGlowEnabled,
                onCheckedChange = onToggleAmbientGlow
            )
        }

        item {
            GlassSettingSwitchCard(
                icon = Icons.Default.SettingsRemote,
                tint = TvVioletSecondary,
                title = "On-Screen Glass D-Pad Remote",
                subtitle = "Show floating D-Pad remote controls for touch-screen navigation.",
                checked = settings.showRemoteSimulator,
                onCheckedChange = onToggleRemoteSimulator
            )
        }

        item {
            TvFocusableActionButton(
                text = "Open Android System Settings",
                icon = Icons.Default.Settings,
                onClick = onOpenSystemSettings,
                isPrimary = true,
                accentColor = TvCyanPrimary,
                testTagName = "open_android_system_settings_btn"
            )
        }
    }
}

@Composable
private fun GlassSettingSwitchCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    GlassPanel(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        accentColor = tint,
        glassAlpha = 0.15f
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(26.dp)
                )
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = TvTextPrimary
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TvTextSecondary
                    )
                }
            }
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = SwitchDefaults.colors(checkedThumbColor = tint)
            )
        }
    }
}
