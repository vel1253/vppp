package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Backspace
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.HighQuality
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SettingsRemote
import androidx.compose.material.icons.filled.SurroundSound
import androidx.compose.material.icons.filled.Wallpaper
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.LiveTvChannel
import com.example.data.TvCatalogRepository
import com.example.data.TvMediaItem
import com.example.data.TvNavSection
import com.example.ui.NovaTvUiState
import com.example.ui.components.TvBadgeChip
import com.example.ui.components.TvFocusableActionButton
import com.example.ui.components.TvHeroShowcaseBanner
import com.example.ui.components.TvMediaCard
import com.example.ui.theme.TvAmberAccent
import com.example.ui.theme.TvBackgroundDark
import com.example.ui.theme.TvBorderSubtle
import com.example.ui.theme.TvCrimsonLive
import com.example.ui.theme.TvCyanPrimary
import com.example.ui.theme.TvEmeraldLive
import com.example.ui.theme.TvSurfaceDark
import com.example.ui.theme.TvSurfaceElevated
import com.example.ui.theme.TvTextPrimary
import com.example.ui.theme.TvTextSecondary

@Composable
fun TvHomeBrowseScreen(
    uiState: NovaTvUiState,
    onSelectHeroIndex: (Int) -> Unit,
    onStepHero: (Int) -> Unit,
    onMediaFocused: (TvMediaItem) -> Unit,
    onOpenDetails: (TvMediaItem) -> Unit,
    onPlayMedia: (TvMediaItem) -> Unit,
    onToggleWatchlist: (TvMediaItem) -> Unit,
    onPlayLiveChannel: (LiveTvChannel) -> Unit,
    modifier: Modifier = Modifier
) {
    val activeHero = uiState.featuredMedia.getOrElse(uiState.featuredHeroIndex) {
        uiState.featuredMedia.first()
    }
    val categorized = remember(uiState.allMedia) { TvCatalogRepository.getItemsByCategory() }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("tv_home_browse_list"),
        contentPadding = PaddingValues(top = 20.dp, bottom = 96.dp, start = 24.dp, end = 24.dp),
        verticalArrangement = Arrangement.spacedBy(26.dp)
    ) {
        // 1. Top Featured Hero Banner
        item(key = "hero_showcase") {
            TvHeroShowcaseBanner(
                featuredItems = uiState.featuredMedia,
                activeIndex = uiState.featuredHeroIndex,
                isInWatchlist = uiState.userSettings.watchlistIds.contains(activeHero.id),
                savedPositionMs = uiState.userSettings.playbackPositionsMs[activeHero.id] ?: 0L,
                onSelectIndex = onSelectHeroIndex,
                onStepHero = onStepHero,
                onPlayClicked = onPlayMedia,
                onDetailsClicked = onOpenDetails,
                onToggleWatchlist = { onToggleWatchlist(it) }
            )
        }

        // 2. Focused Item Dynamic Telemetry Bar (10-Foot Quick Inspector)
        item(key = "focused_preview_strip") {
            FocusedItemTelemetryStrip(
                item = uiState.focusedPreviewItem,
                onPlay = { onPlayMedia(uiState.focusedPreviewItem) },
                onDetails = { onOpenDetails(uiState.focusedPreviewItem) }
            )
        }

        // 3. Continue Watching Row (if any saved positions exist)
        if (uiState.continueWatchingItems.isNotEmpty()) {
            item(key = "continue_watching_row") {
                TvMediaRowSection(
                    rowTitle = "Continue Watching",
                    rowBadge = "RESUME",
                    items = uiState.continueWatchingItems.map { it.first },
                    watchlistIds = uiState.userSettings.watchlistIds,
                    progressMap = uiState.userSettings.playbackPositionsMs,
                    onItemClick = onPlayMedia,
                    onItemFocused = onMediaFocused
                )
            }
        }

        // 4. Live Now on NovaTV Row
        item(key = "live_channels_strip") {
            Column {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.padding(bottom = 12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(TvCrimsonLive)
                    )
                    Text(
                        text = "Live 4K Broadcast Channels",
                        style = MaterialTheme.typography.headlineMedium,
                        color = TvTextPrimary
                    )
                    TvBadgeChip(
                        text = "ON AIR",
                        backgroundColor = TvCrimsonLive.copy(alpha = 0.2f),
                        contentColor = TvCrimsonLive,
                        borderColor = TvCrimsonLive.copy(alpha = 0.5f)
                    )
                }

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    contentPadding = PaddingValues(vertical = 4.dp)
                ) {
                    items(uiState.liveChannels, key = { it.id }) { channel ->
                        LiveChannelCompactCard(
                            channel = channel,
                            onClick = { onPlayLiveChannel(channel) }
                        )
                    }
                }
            }
        }

        // 5. Categorized 4K Cinema Rows
        categorized.forEach { (categoryName, categoryItems) ->
            item(key = "category_$categoryName") {
                TvMediaRowSection(
                    rowTitle = categoryName,
                    rowBadge = "4K HDR",
                    items = categoryItems,
                    watchlistIds = uiState.userSettings.watchlistIds,
                    progressMap = uiState.userSettings.playbackPositionsMs,
                    onItemClick = onOpenDetails,
                    onItemFocused = onMediaFocused
                )
            }
        }
    }
}

@Composable
private fun FocusedItemTelemetryStrip(
    item: TvMediaItem,
    onPlay: () -> Unit,
    onDetails: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .border(1.dp, item.accentColor.copy(alpha = 0.4f), RoundedCornerShape(16.dp)),
        color = TvSurfaceDark.copy(alpha = 0.88f)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "FOCUSED TITLE:",
                        style = MaterialTheme.typography.labelMedium,
                        color = item.accentColor,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = TvTextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    TvBadgeChip(text = item.videoQualityBadge)
                    TvBadgeChip(text = item.audioBadge)
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Director: ${item.director} • Cast: ${item.cast.joinToString(", ")}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TvTextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onPlay)
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    color = item.accentColor.copy(alpha = 0.2f)
                ) {
                    Text(
                        text = "Instant Play",
                        style = MaterialTheme.typography.labelMedium,
                        color = item.accentColor,
                        fontWeight = FontWeight.Bold
                    )
                }
                Surface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onDetails)
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    color = TvSurfaceElevated
                ) {
                    Text(
                        text = "Inspect",
                        style = MaterialTheme.typography.labelMedium,
                        color = TvTextPrimary
                    )
                }
            }
        }
    }
}

@Composable
fun TvMediaRowSection(
    rowTitle: String,
    rowBadge: String,
    items: List<TvMediaItem>,
    watchlistIds: Set<String>,
    progressMap: Map<String, Long>,
    onItemClick: (TvMediaItem) -> Unit,
    onItemFocused: (TvMediaItem) -> Unit
) {
    Column {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(bottom = 12.dp)
        ) {
            Text(
                text = rowTitle,
                style = MaterialTheme.typography.headlineMedium,
                color = TvTextPrimary
            )
            TvBadgeChip(
                text = rowBadge,
                backgroundColor = TvSurfaceElevated,
                contentColor = TvCyanPrimary
            )
        }

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(18.dp),
            contentPadding = PaddingValues(vertical = 6.dp)
        ) {
            items(items, key = { "${rowTitle}_${it.id}" }) { mediaItem ->
                val savedPos = progressMap[mediaItem.id]
                val progressFraction = if (savedPos != null && savedPos > 0L) {
                    (savedPos.toFloat() / 300_000f).coerceIn(0.08f, 0.92f)
                } else null

                TvMediaCard(
                    item = mediaItem,
                    onClick = { onItemClick(mediaItem) },
                    onFocused = { onItemFocused(mediaItem) },
                    resumeProgressFraction = progressFraction,
                    isInWatchlist = watchlistIds.contains(mediaItem.id)
                )
            }
        }
    }
}

@Composable
private fun LiveChannelCompactCard(
    channel: LiveTvChannel,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()

    Surface(
        modifier = Modifier
            .width(275.dp)
            .clip(RoundedCornerShape(16.dp))
            .border(
                width = if (isFocused) 2.5.dp else 1.dp,
                color = if (isFocused) channel.accentColor else TvBorderSubtle,
                shape = RoundedCornerShape(16.dp)
            )
            .focusable(interactionSource = interactionSource)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .testTag("live_channel_card_${channel.id}"),
        color = TvSurfaceDark
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TvBadgeChip(
                        text = channel.channelNumber,
                        backgroundColor = channel.accentColor.copy(alpha = 0.2f),
                        contentColor = channel.accentColor,
                        borderColor = channel.accentColor.copy(alpha = 0.5f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = channel.channelName,
                        style = MaterialTheme.typography.labelLarge,
                        color = TvTextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }

                Text(
                    text = "LIVE",
                    style = MaterialTheme.typography.labelMedium,
                    color = TvCrimsonLive,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = channel.currentProgramTitle,
                style = MaterialTheme.typography.titleMedium,
                color = TvTextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = "${channel.timeSlot} • ${channel.viewersCount}",
                style = MaterialTheme.typography.labelMedium,
                color = TvTextSecondary
            )

            Spacer(modifier = Modifier.height(8.dp))

            LinearProgressIndicator(
                progress = { channel.progressFraction },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(CircleShape),
                color = channel.accentColor,
                trackColor = TvBorderSubtle
            )
        }
    }
}

@Composable
fun TvLiveChannelsScreen(
    uiState: NovaTvUiState,
    onSelectChannel: (LiveTvChannel) -> Unit,
    onPlayChannel: (LiveTvChannel) -> Unit,
    modifier: Modifier = Modifier
) {
    val activeChannel = uiState.selectedLiveChannel

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("tv_live_epg_screen"),
        contentPadding = PaddingValues(24.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp)
    ) {
        // Featured Live EPG Preview Header
        item(key = "live_epg_hero") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(250.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .border(1.5.dp, activeChannel.accentColor.copy(alpha = 0.7f), RoundedCornerShape(22.dp))
            ) {
                Image(
                    painter = painterResource(id = activeChannel.artworkRes),
                    contentDescription = activeChannel.channelName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                0.0f to TvBackgroundDark.copy(alpha = 0.95f),
                                0.6f to TvBackgroundDark.copy(alpha = 0.8f),
                                1.0f to TvBackgroundDark.copy(alpha = 0.3f)
                            )
                        )
                )

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            TvBadgeChip(
                                text = "● LIVE BROADCAST",
                                backgroundColor = TvCrimsonLive.copy(alpha = 0.22f),
                                contentColor = TvCrimsonLive,
                                borderColor = TvCrimsonLive
                            )
                            TvBadgeChip(
                                text = "${activeChannel.channelNumber} • ${activeChannel.channelName}",
                                contentColor = activeChannel.accentColor
                            )
                            TvBadgeChip(text = activeChannel.viewersCount)
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = activeChannel.currentProgramTitle,
                            style = MaterialTheme.typography.headlineLarge,
                            color = TvTextPrimary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${activeChannel.timeSlot}  |  ${activeChannel.nextProgramTitle}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TvTextSecondary
                        )
                    }

                    TvFocusableActionButton(
                        text = "Tune In Live (Full Screen)",
                        icon = Icons.Default.PlayArrow,
                        onClick = { onPlayChannel(activeChannel) },
                        accentColor = activeChannel.accentColor,
                        testTagName = "tune_in_live_button"
                    )
                }
            }
        }

        item(key = "epg_guide_title") {
            Text(
                text = "Electronic Program Guide (EPG)",
                style = MaterialTheme.typography.headlineMedium,
                color = TvTextPrimary
            )
        }

        items(uiState.liveChannels, key = { "epg_row_${it.id}" }) { channel ->
            val isSelected = channel.id == activeChannel.id
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .border(
                        width = if (isSelected) 2.dp else 1.dp,
                        color = if (isSelected) channel.accentColor else TvBorderSubtle,
                        shape = RoundedCornerShape(16.dp)
                    )
                    .clickable {
                        if (isSelected) {
                            onPlayChannel(channel)
                        } else {
                            onSelectChannel(channel)
                        }
                    }
                    .testTag("epg_channel_row_${channel.id}"),
                color = if (isSelected) TvSurfaceElevated else TvSurfaceDark
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(
                            modifier = Modifier
                                .width(92.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(channel.accentColor.copy(alpha = 0.16f))
                                .padding(vertical = 10.dp, horizontal = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = channel.channelNumber,
                                style = MaterialTheme.typography.labelLarge,
                                color = channel.accentColor,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = channel.category.split(" ").first(),
                                style = MaterialTheme.typography.labelMedium,
                                color = TvTextSecondary
                            )
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${channel.channelName} — ${channel.currentProgramTitle}",
                                style = MaterialTheme.typography.titleMedium,
                                color = TvTextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "${channel.timeSlot} • ${channel.nextProgramTitle}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TvTextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            LinearProgressIndicator(
                                progress = { channel.progressFraction },
                                modifier = Modifier
                                    .fillMaxWidth(0.85f)
                                    .height(5.dp)
                                    .clip(CircleShape),
                                color = channel.accentColor,
                                trackColor = TvBackgroundDark
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    TvFocusableActionButton(
                        text = "Watch Live",
                        icon = Icons.Default.LiveTv,
                        onClick = { onPlayChannel(channel) },
                        isPrimary = isSelected,
                        accentColor = channel.accentColor,
                        testTagName = "watch_live_${channel.id}"
                    )
                }
            }
        }
    }
}

@Composable
fun TvSearchAndCatalogScreen(
    uiState: NovaTvUiState,
    isSearchMode: Boolean,
    onQueryChange: (String) -> Unit,
    onAppendChar: (String) -> Unit,
    onBackspace: () -> Unit,
    onClearQuery: () -> Unit,
    onSelectCategory: (String) -> Unit,
    onOpenDetails: (TvMediaItem) -> Unit,
    onMediaFocused: (TvMediaItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val categories = listOf("All", "Sci-Fi & Cyberpunk", "Action & Thrillers", "4K Nature & Docs")
    val quickTvKeys = listOf("A", "B", "C", "D", "E", "F", "G", "H", "I", "L", "M", "N", "O", "P", "R", "S", "T", "V", "2026", "4K")

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 20.dp)
            .testTag(if (isSearchMode) "tv_search_screen" else "tv_movies_catalog_screen")
    ) {
        Text(
            text = if (isSearchMode) "10-Foot Voice & D-Pad Search" else "4K Ultra HD Cinema Catalog",
            style = MaterialTheme.typography.headlineLarge,
            color = TvTextPrimary
        )

        Spacer(modifier = Modifier.height(14.dp))

        if (isSearchMode) {
            // Search Input + On-screen D-Pad Key Strip
            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = onQueryChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("tv_search_input"),
                placeholder = {
                    Text(
                        text = "Search titles, directors, sci-fi, nature, 4K...",
                        color = TvTextSecondary
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search",
                        tint = TvCyanPrimary
                    )
                },
                trailingIcon = {
                    if (uiState.searchQuery.isNotEmpty()) {
                        Icon(
                            imageVector = Icons.Default.Clear,
                            contentDescription = "Clear Search",
                            tint = TvTextSecondary,
                            modifier = Modifier.clickable { onClearQuery() }
                        )
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = TvCyanPrimary,
                    unfocusedBorderColor = TvBorderSubtle,
                    focusedContainerColor = TvSurfaceDark,
                    unfocusedContainerColor = TvSurfaceDark,
                    focusedTextColor = TvTextPrimary,
                    unfocusedTextColor = TvTextPrimary
                )
            )

            Spacer(modifier = Modifier.height(10.dp))

            // D-Pad On-Screen Remote Keyboard Bar
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                items(quickTvKeys) { keyLabel ->
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onAppendChar(keyLabel) }
                            .border(1.dp, TvBorderSubtle, RoundedCornerShape(10.dp)),
                        color = TvSurfaceElevated
                    ) {
                        Text(
                            text = keyLabel,
                            style = MaterialTheme.typography.labelLarge,
                            color = TvTextPrimary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }
                item {
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onAppendChar(" ") }
                            .border(1.dp, TvBorderSubtle, RoundedCornerShape(10.dp)),
                        color = TvSurfaceElevated
                    ) {
                        Text(
                            text = "SPACE",
                            style = MaterialTheme.typography.labelLarge,
                            color = TvCyanPrimary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }
                item {
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onBackspace() }
                            .border(1.dp, TvBorderSubtle, RoundedCornerShape(10.dp)),
                        color = TvSurfaceElevated
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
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
            }

            Spacer(modifier = Modifier.height(14.dp))
        }

        // Category Filter Pills
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(bottom = 16.dp)
        ) {
            items(categories) { category ->
                val isSelected = uiState.selectedCategoryFilter == category
                val bgColor by animateColorAsState(
                    targetValue = if (isSelected) TvCyanPrimary else TvSurfaceElevated,
                    label = "filter_chip_bg"
                )
                Surface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable { onSelectCategory(category) }
                        .testTag("category_chip_${category.lowercase()}"),
                    color = bgColor
                ) {
                    Text(
                        text = category,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (isSelected) Color(0xFF04131A) else TvTextPrimary,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 9.dp)
                    )
                }
            }
        }

        // Results Grid
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 230.dp),
            horizontalArrangement = Arrangement.spacedBy(18.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
            contentPadding = PaddingValues(bottom = 90.dp)
        ) {
            items(uiState.filteredSearchResults, key = { "grid_${it.id}" }) { item ->
                TvMediaCard(
                    item = item,
                    onClick = { onOpenDetails(item) },
                    onFocused = { onMediaFocused(item) },
                    isInWatchlist = uiState.userSettings.watchlistIds.contains(item.id)
                )
            }
        }
    }
}

@Composable
fun TvWatchlistScreen(
    uiState: NovaTvUiState,
    onOpenDetails: (TvMediaItem) -> Unit,
    onPlayMedia: (TvMediaItem) -> Unit,
    onMediaFocused: (TvMediaItem) -> Unit,
    onBrowseHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    val watchlist = uiState.watchlistItems

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 20.dp)
            .testTag("tv_watchlist_screen")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "My Cinema Watchlist",
                style = MaterialTheme.typography.headlineLarge,
                color = TvTextPrimary
            )
            TvBadgeChip(
                text = "${watchlist.size} SAVED",
                contentColor = TvCyanPrimary
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        if (watchlist.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    modifier = Modifier
                        .width(460.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .border(1.dp, TvBorderSubtle, RoundedCornerShape(24.dp)),
                    color = TvSurfaceDark
                ) {
                    Column(
                        modifier = Modifier.padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.BookmarkBorder,
                            contentDescription = null,
                            tint = TvCyanPrimary,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Your Watchlist is Empty",
                            style = MaterialTheme.typography.headlineMedium,
                            color = TvTextPrimary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Select any 4K movie or documentary with your D-Pad remote and press '+ Watchlist' to save it here.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TvTextSecondary
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                        TvFocusableActionButton(
                            text = "Explore Featured Titles",
                            icon = Icons.Default.PlayArrow,
                            onClick = onBrowseHome,
                            testTagName = "explore_from_empty_watchlist"
                        )
                    }
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 230.dp),
                horizontalArrangement = Arrangement.spacedBy(18.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp),
                contentPadding = PaddingValues(bottom = 90.dp)
            ) {
                items(watchlist, key = { "watchlist_${it.id}" }) { item ->
                    TvMediaCard(
                        item = item,
                        onClick = { onOpenDetails(item) },
                        onFocused = { onMediaFocused(item) },
                        isInWatchlist = true
                    )
                }
            }
        }
    }
}

@Composable
fun TvSettingsScreen(
    uiState: NovaTvUiState,
    onToggleRemoteSimulator: (Boolean) -> Unit,
    onToggleAmbientGlow: (Boolean) -> Unit,
    onSelectQuality: (String) -> Unit,
    onSelectAudioMode: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val settings = uiState.userSettings
    val qualityOptions = listOf("4K HDR10+", "IMAX 4K", "1080p 60FPS", "Auto Adaptive")
    val audioOptions = listOf("Dolby Atmos Pass-Through", "DTS:X Surround", "5.1 PCM", "TV Stereo Night Mode")

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("tv_settings_screen"),
        contentPadding = PaddingValues(24.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            Text(
                text = "Android TV Display, Audio & Remote Settings",
                style = MaterialTheme.typography.headlineLarge,
                color = TvTextPrimary
            )
            Text(
                text = "Configure 10-foot overscan, D-Pad remote overlay, HDR streaming profiles, and spatial audio pass-through.",
                style = MaterialTheme.typography.bodyMedium,
                color = TvTextSecondary
            )
        }

        // 1. On-screen D-Pad Remote Simulator Toggle
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .border(1.dp, TvBorderSubtle, RoundedCornerShape(18.dp)),
                color = TvSurfaceDark
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.SettingsRemote,
                            contentDescription = null,
                            tint = TvCyanPrimary,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text(
                                text = "On-Screen TV D-Pad Remote Simulator",
                                style = MaterialTheme.typography.titleMedium,
                                color = TvTextPrimary
                            )
                            Text(
                                text = "Displays an interactive directional remote dock for testing TV focus navigation on touch devices.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TvTextSecondary
                            )
                        }
                    }
                    Switch(
                        checked = settings.showRemoteSimulator,
                        onCheckedChange = onToggleRemoteSimulator,
                        colors = SwitchDefaults.colors(checkedThumbColor = TvCyanPrimary)
                    )
                }
            }
        }

        // 2. Ambient Cinema Backdrop Glow Toggle
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .border(1.dp, TvBorderSubtle, RoundedCornerShape(18.dp)),
                color = TvSurfaceDark
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Wallpaper,
                            contentDescription = null,
                            tint = TvEmeraldLive,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text(
                                text = "Dynamic Ambient Bias Lighting Glow",
                                style = MaterialTheme.typography.titleMedium,
                                color = TvTextPrimary
                            )
                            Text(
                                text = "Projects the focused movie's key art color palette across the living room TV background.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TvTextSecondary
                            )
                        }
                    }
                    Switch(
                        checked = settings.ambientGlowEnabled,
                        onCheckedChange = onToggleAmbientGlow,
                        colors = SwitchDefaults.colors(checkedThumbColor = TvEmeraldLive)
                    )
                }
            }
        }

        // 3. Video Resolution & HDR Profile
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .border(1.dp, TvBorderSubtle, RoundedCornerShape(18.dp)),
                color = TvSurfaceDark
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.HighQuality,
                            contentDescription = null,
                            tint = TvCyanPrimary,
                            modifier = Modifier.size(26.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "Preferred Video Stream Profile",
                            style = MaterialTheme.typography.titleMedium,
                            color = TvTextPrimary
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(qualityOptions) { option ->
                            val isSelected = settings.preferredQuality == option
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onSelectQuality(option) },
                                color = if (isSelected) TvCyanPrimary.copy(alpha = 0.22f) else TvSurfaceElevated,
                                border = BorderStroke(
                                    1.dp,
                                    if (isSelected) TvCyanPrimary else TvBorderSubtle
                                )
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (isSelected) {
                                        Icon(
                                            imageVector = Icons.Default.CheckCircle,
                                            contentDescription = null,
                                            tint = TvCyanPrimary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                    }
                                    Text(
                                        text = option,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (isSelected) TvCyanPrimary else TvTextPrimary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 4. Audio Pass-Through Output
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .border(1.dp, TvBorderSubtle, RoundedCornerShape(18.dp)),
                color = TvSurfaceDark
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.SurroundSound,
                            contentDescription = null,
                            tint = TvAmberAccent,
                            modifier = Modifier.size(26.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "HDMI eARC / Surround Audio Output",
                            style = MaterialTheme.typography.titleMedium,
                            color = TvTextPrimary
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(audioOptions) { option ->
                            val isSelected = settings.audioOutputMode == option
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onSelectAudioMode(option) },
                                color = if (isSelected) TvAmberAccent.copy(alpha = 0.2f) else TvSurfaceElevated,
                                border = BorderStroke(
                                    1.dp,
                                    if (isSelected) TvAmberAccent else TvBorderSubtle
                                )
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (isSelected) {
                                        Icon(
                                            imageVector = Icons.Default.CheckCircle,
                                            contentDescription = null,
                                            tint = TvAmberAccent,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                    }
                                    Text(
                                        text = option,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (isSelected) TvAmberAccent else TvTextPrimary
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
