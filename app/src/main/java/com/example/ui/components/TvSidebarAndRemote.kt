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
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.RadioButtonChecked
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SettingsRemote
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import com.example.ui.theme.TvCyanPrimary
import com.example.ui.theme.TvEmeraldLive
import com.example.ui.theme.TvTextPrimary
import com.example.ui.theme.TvTextSecondary
import com.example.ui.theme.TvVioletSecondary

@Composable
fun TvSidebarRail(
    selectedSection: TvNavSection,
    installedCount: Int,
    pinnedCount: Int,
    onSelectSection: (TvNavSection) -> Unit,
    modifier: Modifier = Modifier
) {
    var isRailExpanded by remember { mutableStateOf(false) }
    val railWidth by animateDpAsState(
        targetValue = if (isRailExpanded) 216.dp else 76.dp,
        label = "tv_rail_width"
    )

    GlassPanel(
        modifier = modifier
            .padding(start = 16.dp, top = 16.dp, bottom = 16.dp)
            .fillMaxHeight()
            .width(railWidth)
            .onFocusChanged { focusState ->
                isRailExpanded = focusState.hasFocus
            }
            .testTag("tv_navigation_rail"),
        shape = RoundedCornerShape(26.dp),
        accentColor = if (selectedSection == TvNavSection.AI_ASSISTANT) TvVioletSecondary else TvCyanPrimary,
        isSelected = isRailExpanded,
        glassAlpha = 0.16f,
        cornerRadiusDp = 26.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .padding(vertical = 18.dp, horizontal = 10.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Brand Logo Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { isRailExpanded = !isRailExpanded }
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(TvCyanPrimary, TvVioletSecondary)
                            )
                        )
                        .border(1.dp, Color.White.copy(alpha = 0.7f), RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Tv,
                        contentDescription = "NovaTV Launcher",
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
                            text = "GLASS LAUNCHER",
                            style = MaterialTheme.typography.labelMedium,
                            color = TvCyanPrimary
                        )
                    }
                }
            }

            // Navigation Items (Pure App Launcher + Gemini AI)
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TvNavSection.entries.forEach { section ->
                    val icon = when (section) {
                        TvNavSection.APPS -> Icons.Default.Apps
                        TvNavSection.FAVORITES -> Icons.Default.PushPin
                        TvNavSection.AI_ASSISTANT -> Icons.Default.AutoAwesome
                        TvNavSection.SEARCH -> Icons.Default.Search
                        TvNavSection.SETTINGS -> Icons.Default.Settings
                    }
                    val badge = when (section) {
                        TvNavSection.APPS -> if (installedCount > 0) installedCount.toString() else null
                        TvNavSection.FAVORITES -> if (pinnedCount > 0) pinnedCount.toString() else null
                        TvNavSection.AI_ASSISTANT -> "AI"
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

            // Status Footer
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color.White.copy(alpha = 0.08f))
                    .border(1.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(14.dp))
                    .padding(horizontal = 10.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = if (isRailExpanded) Arrangement.Start else Arrangement.Center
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
                        text = "$installedCount Apps Ready",
                        style = MaterialTheme.typography.labelMedium,
                        color = TvTextPrimary
                    )
                }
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

    val itemAccent = if (section == TvNavSection.AI_ASSISTANT) TvVioletSecondary else TvCyanPrimary

    val contentColor by animateColorAsState(
        targetValue = when {
            isFocused -> Color.White
            isSelected -> itemAccent
            else -> TvTextSecondary
        },
        label = "nav_item_fg"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .then(
                if (isFocused || isSelected) {
                    Modifier.liquidGlass(
                        shape = RoundedCornerShape(16.dp),
                        accentColor = itemAccent,
                        isFocused = isFocused,
                        isSelected = isSelected,
                        glassAlpha = if (isFocused) 0.26f else 0.16f,
                        cornerRadiusDp = 16.dp
                    )
                } else {
                    Modifier.clip(RoundedCornerShape(16.dp))
                }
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
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(
                        if (section == TvNavSection.AI_ASSISTANT) {
                            TvVioletSecondary.copy(alpha = 0.35f)
                        } else {
                            TvCyanPrimary.copy(alpha = 0.25f)
                        }
                    )
                    .border(
                        1.dp,
                        if (section == TvNavSection.AI_ASSISTANT) Color(0xFFD8C4FF) else TvCyanPrimary.copy(alpha = 0.6f),
                        RoundedCornerShape(8.dp)
                    )
            ) {
                Text(
                    text = badgeText,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (section == TvNavSection.AI_ASSISTANT) Color(0xFFEAE0FF) else TvCyanPrimary,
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
        AnimatedVisibility(
            visible = !isVisible,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.BottomEnd)
        ) {
            GlassPanel(
                modifier = Modifier
                    .clickable { onToggleVisibility() }
                    .testTag("open_tv_remote_button"),
                shape = RoundedCornerShape(50),
                accentColor = TvCyanPrimary,
                glassAlpha = 0.22f,
                cornerRadiusDp = 50.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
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
                        text = "Remote",
                        style = MaterialTheme.typography.labelLarge,
                        color = TvTextPrimary
                    )
                }
            }
        }

        AnimatedVisibility(
            visible = isVisible,
            enter = fadeIn() + slideInVertically { it / 2 },
            exit = fadeOut() + slideOutVertically { it / 2 },
            modifier = Modifier.align(Alignment.BottomEnd)
        ) {
            GlassPanel(
                modifier = Modifier.testTag("tv_remote_simulator_panel"),
                shape = RoundedCornerShape(26.dp),
                accentColor = TvCyanPrimary,
                isSelected = true,
                glassAlpha = 0.22f,
                cornerRadiusDp = 26.dp
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.width(166.dp),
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
                                text = "Glass Remote",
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
                                tint = TvTextPrimary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        RemoteKeyButton(
                            icon = Icons.Default.KeyboardArrowUp,
                            contentDescription = "D-Pad Up",
                            onClick = { focusManager.moveFocus(FocusDirection.Up) },
                            testTagName = "dpad_up_button"
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            RemoteKeyButton(
                                icon = Icons.Default.KeyboardArrowLeft,
                                contentDescription = "D-Pad Left",
                                onClick = { focusManager.moveFocus(FocusDirection.Left) },
                                testTagName = "dpad_left_button"
                            )
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .liquidGlass(
                                        shape = CircleShape,
                                        accentColor = TvCyanPrimary,
                                        isSelected = true,
                                        glassAlpha = 0.28f,
                                        cornerRadiusDp = 23.dp
                                    )
                                    .clickable { onOkPressed() }
                                    .testTag("dpad_ok_button"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "OK",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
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

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.width(166.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        Box(
                            modifier = Modifier
                                .liquidGlass(
                                    shape = RoundedCornerShape(12.dp),
                                    glassAlpha = 0.16f,
                                    cornerRadiusDp = 12.dp
                                )
                                .clickable { onBackPressed() }
                                .padding(horizontal = 12.dp, vertical = 7.dp)
                                .testTag("dpad_back_button")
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

                        Box(
                            modifier = Modifier
                                .liquidGlass(
                                    shape = RoundedCornerShape(12.dp),
                                    accentColor = TvCyanPrimary,
                                    glassAlpha = 0.16f,
                                    cornerRadiusDp = 12.dp
                                )
                                .clickable { onHomePressed() }
                                .padding(horizontal = 12.dp, vertical = 7.dp)
                                .testTag("dpad_home_button")
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.RadioButtonChecked,
                                    contentDescription = "TV Apps Home",
                                    tint = TvCyanPrimary,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Apps",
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
    Box(
        modifier = Modifier
            .size(38.dp)
            .liquidGlass(
                shape = RoundedCornerShape(12.dp),
                glassAlpha = 0.18f,
                cornerRadiusDp = 12.dp
            )
            .clickable(onClick = onClick)
            .testTag(testTagName),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = TvTextPrimary,
            modifier = Modifier.size(22.dp)
        )
    }
}
