package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.RadioButtonChecked
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SettingsRemote
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.TvNavSection
import com.example.ui.theme.TvBackgroundDark
import com.example.ui.theme.TvBorderSubtle
import com.example.ui.theme.TvCyanPrimary
import com.example.ui.theme.TvEmeraldLive
import com.example.ui.theme.TvSurfaceDark
import com.example.ui.theme.TvSurfaceElevated
import com.example.ui.theme.TvTextPrimary
import com.example.ui.theme.TvTextSecondary
import com.example.ui.theme.TvVioletSecondary

@Composable
fun TvSidebarRail(
    selectedSection: TvNavSection,
    watchlistCount: Int,
    onSelectSection: (TvNavSection) -> Unit,
    modifier: Modifier = Modifier
) {
    var isRailExpanded by remember { mutableStateOf(false) }
    val railWidth by animateDpAsState(
        targetValue = if (isRailExpanded) 216.dp else 78.dp,
        label = "tv_rail_width"
    )

    Column(
        modifier = modifier
            .fillMaxHeight()
            .width(railWidth)
            .background(
                Brush.verticalGradient(
                    listOf(
                        TvSurfaceDark.copy(alpha = 0.96f),
                        TvBackgroundDark.copy(alpha = 0.98f)
                    )
                )
            )
            .border(
                width = 1.dp,
                color = TvBorderSubtle.copy(alpha = 0.55f)
            )
            .onFocusChanged { focusState ->
                isRailExpanded = focusState.hasFocus
            }
            .padding(vertical = 20.dp, horizontal = 12.dp)
            .testTag("tv_navigation_rail"),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Brand Logo Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .clickable { isRailExpanded = !isRailExpanded }
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(TvCyanPrimary, TvVioletSecondary)
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Tv,
                    contentDescription = "NovaTV Logo",
                    tint = Color(0xFF050B14),
                    modifier = Modifier.size(24.dp)
                )
            }

            if (isRailExpanded) {
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "NovaTV",
                        style = MaterialTheme.typography.titleLarge,
                        color = TvTextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "ANDROID TV 4K",
                        style = MaterialTheme.typography.labelMedium,
                        color = TvCyanPrimary
                    )
                }
            }
        }

        // Main Navigation Destinations
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TvNavSection.entries.forEach { section ->
                val icon = when (section) {
                    TvNavSection.HOME -> Icons.Default.Home
                    TvNavSection.MOVIES -> Icons.Default.Movie
                    TvNavSection.LIVE_TV -> Icons.Default.LiveTv
                    TvNavSection.WATCHLIST -> Icons.Default.Bookmarks
                    TvNavSection.SEARCH -> Icons.Default.Search
                    TvNavSection.SETTINGS -> Icons.Default.Settings
                }
                val badge = when (section) {
                    TvNavSection.LIVE_TV -> "LIVE"
                    TvNavSection.WATCHLIST -> if (watchlistCount > 0) watchlistCount.toString() else null
                    else -> null
                }

                TvNavRailItem(
                    section = section,
                    icon = icon,
                    isSelected = selectedSection == section,
                    isExpanded = isRailExpanded,
                    badgeText = badge,
                    onClick = { onSelectSection(section) }
                )
            }
        }

        // Profile / Status Footer
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(TvSurfaceElevated.copy(alpha = 0.6f))
                .padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(TvEmeraldLive)
            )
            if (isRailExpanded) {
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "HDR10+ Ready",
                    style = MaterialTheme.typography.labelMedium,
                    color = TvTextSecondary
                )
            }
        }
    }
}

@Composable
private fun TvNavRailItem(
    section: TvNavSection,
    icon: ImageVector,
    isSelected: Boolean,
    isExpanded: Boolean,
    badgeText: String?,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()

    val bgColor by animateColorAsState(
        targetValue = when {
            isFocused -> TvCyanPrimary.copy(alpha = 0.24f)
            isSelected -> TvSurfaceElevated
            else -> Color.Transparent
        },
        label = "nav_item_bg"
    )

    val contentColor by animateColorAsState(
        targetValue = when {
            isFocused || isSelected -> TvCyanPrimary
            else -> TvTextSecondary
        },
        label = "nav_item_fg"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(bgColor)
            .border(
                width = if (isFocused) 2.dp else if (isSelected) 1.dp else 0.dp,
                color = if (isFocused) TvCyanPrimary else if (isSelected) TvCyanPrimary.copy(alpha = 0.45f) else Color.Transparent,
                shape = RoundedCornerShape(14.dp)
            )
            .focusable(interactionSource = interactionSource)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 14.dp)
            .testTag("tv_nav_item_${section.name.lowercase()}"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = if (isExpanded) Arrangement.SpaceBetween else Arrangement.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = section.title,
                tint = contentColor,
                modifier = Modifier.size(22.dp)
            )
            if (isExpanded) {
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = section.title,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (isFocused || isSelected) TvTextPrimary else TvTextSecondary,
                    fontWeight = if (isSelected || isFocused) FontWeight.Bold else FontWeight.Medium
                )
            }
        }

        if (isExpanded && badgeText != null) {
            Surface(
                color = if (section == TvNavSection.LIVE_TV) Color(0x33FF1744) else TvCyanPrimary.copy(alpha = 0.2f),
                shape = RoundedCornerShape(6.dp)
            ) {
                Text(
                    text = badgeText,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (section == TvNavSection.LIVE_TV) Color(0xFFFF5252) else TvCyanPrimary,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
        }
    }
}

@Composable
fun TvRemoteSimulatorDock(
    isVisible: Boolean,
    onToggleVisibility: () -> Unit,
    onOkPressed: () -> Unit,
    onBackPressed: () -> Unit,
    onHomePressed: () -> Unit,
    modifier: Modifier = Modifier
) {
    val focusManager = LocalFocusManager.current

    Box(modifier = modifier) {
        // Minimized pill when collapsed
        AnimatedVisibility(
            visible = !isVisible,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.BottomEnd)
        ) {
            Surface(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .clickable { onToggleVisibility() }
                    .border(1.dp, TvCyanPrimary.copy(alpha = 0.6f), RoundedCornerShape(50))
                    .testTag("open_tv_remote_button"),
                color = TvSurfaceDark.copy(alpha = 0.92f)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.SettingsRemote,
                        contentDescription = "Open TV Remote Simulator",
                        tint = TvCyanPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "TV Remote",
                        style = MaterialTheme.typography.labelLarge,
                        color = TvTextPrimary
                    )
                }
            }
        }

        // Expanded Interactive D-Pad Remote Simulator
        AnimatedVisibility(
            visible = isVisible,
            enter = fadeIn() + slideInVertically { it / 2 },
            exit = fadeOut() + slideOutVertically { it / 2 },
            modifier = Modifier.align(Alignment.BottomEnd)
        ) {
            Surface(
                modifier = Modifier
                    .clip(RoundedCornerShape(22.dp))
                    .border(
                        width = 1.5.dp,
                        color = TvCyanPrimary.copy(alpha = 0.55f),
                        shape = RoundedCornerShape(22.dp)
                    )
                    .testTag("tv_remote_simulator_panel"),
                color = TvSurfaceDark.copy(alpha = 0.95f),
                tonalElevation = 12.dp
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Header row
                    Row(
                        modifier = Modifier.width(164.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.SettingsRemote,
                                contentDescription = null,
                                tint = TvCyanPrimary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "D-Pad Remote",
                                style = MaterialTheme.typography.labelMedium,
                                color = TvTextPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        IconButton(
                            onClick = onToggleVisibility,
                            modifier = Modifier
                                .size(24.dp)
                                .testTag("close_tv_remote_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Minimize Remote",
                                tint = TvTextSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // D-Pad Cross Layout
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        RemoteKeyButton(
                            icon = Icons.Default.KeyboardArrowUp,
                            contentDescription = "D-Pad Up",
                            onClick = { focusManager.moveFocus(FocusDirection.Up) },
                            testTagName = "dpad_up_button"
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            RemoteKeyButton(
                                icon = Icons.Default.KeyboardArrowLeft,
                                contentDescription = "D-Pad Left",
                                onClick = { focusManager.moveFocus(FocusDirection.Left) },
                                testTagName = "dpad_left_button"
                            )
                            // Center OK / Select Button
                            Surface(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .clickable { onOkPressed() }
                                    .border(1.5.dp, TvCyanPrimary, CircleShape)
                                    .testTag("dpad_ok_button"),
                                color = TvCyanPrimary.copy(alpha = 0.22f)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = "OK",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = TvCyanPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            RemoteKeyButton(
                                icon = Icons.Default.KeyboardArrowRight,
                                contentDescription = "D-Pad Right",
                                onClick = { focusManager.moveFocus(FocusDirection.Right) },
                                testTagName = "dpad_right_button"
                            )
                        }
                        RemoteKeyButton(
                            icon = Icons.Default.KeyboardArrowDown,
                            contentDescription = "D-Pad Down",
                            onClick = { focusManager.moveFocus(FocusDirection.Down) },
                            testTagName = "dpad_down_button"
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Bottom Back & Home shortcut keys
                    Row(
                        modifier = Modifier.width(164.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onBackPressed() }
                                .border(1.dp, TvBorderSubtle, RoundedCornerShape(10.dp))
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                                .testTag("dpad_back_button"),
                            color = TvSurfaceElevated
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "TV Back",
                                    tint = TvTextPrimary,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Back",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TvTextPrimary
                                )
                            }
                        }

                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onHomePressed() }
                                .border(1.dp, TvBorderSubtle, RoundedCornerShape(10.dp))
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                                .testTag("dpad_home_button"),
                            color = TvSurfaceElevated
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.RadioButtonChecked,
                                    contentDescription = "TV Home",
                                    tint = TvCyanPrimary,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Home",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TvTextPrimary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RemoteKeyButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    testTagName: String
) {
    Surface(
        modifier = Modifier
            .size(38.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .border(1.dp, TvBorderSubtle, RoundedCornerShape(10.dp))
            .testTag(testTagName),
        color = TvSurfaceElevated
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = TvTextPrimary,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}
