package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.BookmarkAdded
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Forward10
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Replay10
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Subtitles
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import com.example.data.TvCatalogRepository
import com.example.data.TvMediaItem
import com.example.ui.TvScreenDestination
import com.example.ui.components.TvBadgeChip
import com.example.ui.components.TvFocusableActionButton
import com.example.ui.components.TvMediaCard
import com.example.ui.theme.TvAmberAccent
import com.example.ui.theme.TvBackgroundDark
import com.example.ui.theme.TvBorderSubtle
import com.example.ui.theme.TvCrimsonLive
import com.example.ui.theme.TvCyanPrimary
import com.example.ui.theme.TvSurfaceDark
import com.example.ui.theme.TvSurfaceElevated
import com.example.ui.theme.TvTextPrimary
import com.example.ui.theme.TvTextSecondary
import kotlinx.coroutines.delay
import java.util.Locale

@Composable
fun TvMediaDetailsScreen(
    mediaItem: TvMediaItem,
    isInWatchlist: Boolean,
    savedPositionMs: Long,
    watchlistIds: Set<String>,
    onBack: () -> Unit,
    onPlayNow: (Boolean) -> Unit,
    onToggleWatchlist: () -> Unit,
    onSelectRelatedItem: (TvMediaItem) -> Unit,
    onFocusItem: (TvMediaItem) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val relatedItems = remember(mediaItem.id) {
        TvCatalogRepository.allMediaItems.filter { it.id != mediaItem.id }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("tv_details_screen"),
        contentPadding = PaddingValues(bottom = 96.dp)
    ) {
        item(key = "details_hero_banner") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(380.dp)
            ) {
                Image(
                    painter = painterResource(id = mediaItem.artworkRes),
                    contentDescription = mediaItem.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                // Dark Cinema Scrims
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                0.0f to TvBackgroundDark.copy(alpha = 0.96f),
                                0.55f to TvBackgroundDark.copy(alpha = 0.84f),
                                1.0f to TvBackgroundDark.copy(alpha = 0.25f)
                            )
                        )
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                0.0f to TvBackgroundDark.copy(alpha = 0.4f),
                                0.65f to Color.Transparent,
                                1.0f to TvBackgroundDark
                            )
                        )
                )

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 28.dp, vertical = 24.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    // Top Back Button
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        TvFocusableActionButton(
                            text = "Back to Browse",
                            icon = Icons.AutoMirrored.Filled.ArrowBack,
                            onClick = onBack,
                            isPrimary = false,
                            testTagName = "details_back_button"
                        )
                    }

                    // Title & Specifications
                    Column(modifier = Modifier.fillMaxWidth(0.82f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            TvBadgeChip(
                                text = mediaItem.category.uppercase(),
                                backgroundColor = mediaItem.accentColor.copy(alpha = 0.22f),
                                contentColor = mediaItem.accentColor,
                                borderColor = mediaItem.accentColor
                            )
                            TvBadgeChip(text = mediaItem.videoQualityBadge)
                            TvBadgeChip(text = mediaItem.audioBadge)
                            TvBadgeChip(text = mediaItem.rating)
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .background(Color(0x33FFC400), RoundedCornerShape(6.dp))
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = null,
                                    tint = TvAmberAccent,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "${mediaItem.imdbScore} IMDb",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TvAmberAccent,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = mediaItem.title,
                            style = MaterialTheme.typography.displayMedium,
                            color = TvTextPrimary
                        )

                        Text(
                            text = "${mediaItem.subtitle} • ${mediaItem.year} • ${mediaItem.duration}",
                            style = MaterialTheme.typography.titleMedium,
                            color = mediaItem.accentColor
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = mediaItem.description,
                            style = MaterialTheme.typography.bodyLarge,
                            color = TvTextSecondary,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis
                        )

                        Spacer(modifier = Modifier.height(18.dp))

                        // Action Buttons Row
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            if (savedPositionMs > 5_000L) {
                                TvFocusableActionButton(
                                    text = "Resume (${formatDurationMs(savedPositionMs)})",
                                    icon = Icons.Default.PlayArrow,
                                    onClick = { onPlayNow(true) },
                                    isPrimary = true,
                                    accentColor = mediaItem.accentColor,
                                    testTagName = "details_resume_button"
                                )
                                TvFocusableActionButton(
                                    text = "Start Over",
                                    icon = Icons.Default.Replay,
                                    onClick = { onPlayNow(false) },
                                    isPrimary = false,
                                    testTagName = "details_start_over_button"
                                )
                            } else {
                                TvFocusableActionButton(
                                    text = "Play in 4K HDR",
                                    icon = Icons.Default.PlayArrow,
                                    onClick = { onPlayNow(false) },
                                    isPrimary = true,
                                    accentColor = mediaItem.accentColor,
                                    testTagName = "details_play_button"
                                )
                            }

                            TvFocusableActionButton(
                                text = if (isInWatchlist) "In Watchlist" else "+ Watchlist",
                                icon = if (isInWatchlist) Icons.Default.BookmarkAdded else Icons.Default.BookmarkBorder,
                                onClick = onToggleWatchlist,
                                isPrimary = false,
                                testTagName = "details_watchlist_button"
                            )
                        }
                    }
                }
            }
        }

        // Cast, Crew & Technical Specs Row
        item(key = "details_cast_specs") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 28.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .border(1.dp, TvBorderSubtle, RoundedCornerShape(16.dp)),
                    color = TvSurfaceDark
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            text = "DIRECTOR & STARRING CAST",
                            style = MaterialTheme.typography.labelMedium,
                            color = mediaItem.accentColor,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Directed by ${mediaItem.director}",
                            style = MaterialTheme.typography.titleMedium,
                            color = TvTextPrimary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Featuring: ${mediaItem.cast.joinToString(" • ")}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TvTextSecondary
                        )
                    }
                }

                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .border(1.dp, TvBorderSubtle, RoundedCornerShape(16.dp)),
                    color = TvSurfaceDark
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            text = "ANDROID TV PLAYBACK TELEMETRY",
                            style = MaterialTheme.typography.labelMedium,
                            color = TvCyanPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Video: ${mediaItem.videoQualityBadge} • 24fps Cinema Cadence",
                            style = MaterialTheme.typography.titleMedium,
                            color = TvTextPrimary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Audio: ${mediaItem.audioBadge} • Subtitles: English, Español, 日本語",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TvTextSecondary
                        )
                    }
                }
            }
        }

        // More Like This Row
        item(key = "details_related_row") {
            Column(modifier = Modifier.padding(horizontal = 28.dp, vertical = 14.dp)) {
                Text(
                    text = "More Like This on NovaTV",
                    style = MaterialTheme.typography.headlineMedium,
                    color = TvTextPrimary,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                    items(relatedItems, key = { "related_${it.id}" }) { related ->
                        TvMediaCard(
                            item = related,
                            onClick = { onSelectRelatedItem(related) },
                            onFocused = { onFocusItem(related) },
                            isInWatchlist = watchlistIds.contains(related.id)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TvVideoPlayerScreen(
    playerDest: TvScreenDestination.VideoPlayer,
    onBack: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var isPlaying by remember { mutableStateOf(true) }
    var isBuffering by remember { mutableStateOf(true) }
    var currentPositionMs by remember { mutableLongStateOf(playerDest.initialPositionMs) }
    var durationMs by remember { mutableLongStateOf(1L) }
    var showOsdControls by remember { mutableStateOf(true) }
    var subtitlesEnabled by remember { mutableStateOf(true) }

    val exoPlayer = remember(playerDest.streamUrl) {
        ExoPlayer.Builder(context).build().apply {
            val mediaItem = MediaItem.fromUri(playerDest.streamUrl)
            setMediaItem(mediaItem)
            prepare()
            if (playerDest.initialPositionMs > 0L) {
                seekTo(playerDest.initialPositionMs)
            }
            playWhenReady = true
        }
    }

    DisposableEffect(exoPlayer) {
        val listener = object : Player.Listener {
            override fun onIsPlayingChanged(playing: Boolean) {
                isPlaying = playing
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                isBuffering = playbackState == Player.STATE_BUFFERING
                if (playbackState == Player.STATE_READY) {
                    durationMs = exoPlayer.duration.coerceAtLeast(1L)
                }
            }
        }
        exoPlayer.addListener(listener)

        onDispose {
            val finalPos = exoPlayer.currentPosition
            exoPlayer.removeListener(listener)
            exoPlayer.release()
            onBack(finalPos)
        }
    }

    // Poll playback position for the 10-foot OSD scrubber
    LaunchedEffect(exoPlayer, isPlaying) {
        while (true) {
            currentPositionMs = exoPlayer.currentPosition.coerceAtLeast(0L)
            val d = exoPlayer.duration
            if (d > 0L) {
                durationMs = d
            }
            delay(500L)
        }
    }

    BackHandler {
        onBack(exoPlayer.currentPosition)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
            .clickable { showOsdControls = !showOsdControls }
            .testTag("tv_video_player_screen")
    ) {
        // Real Media3 ExoPlayer Surface
        AndroidView(
            factory = { ctx ->
                PlayerView(ctx).apply {
                    useController = false
                    player = exoPlayer
                }
            },
            update = { view ->
                view.player = exoPlayer
            },
            modifier = Modifier.fillMaxSize()
        )

        if (isBuffering) {
            CircularProgressIndicator(
                color = TvCyanPrimary,
                modifier = Modifier
                    .size(56.dp)
                    .align(Alignment.Center)
            )
        }

        // Simulated Closed Captions Pill when enabled
        if (subtitlesEnabled) {
            Surface(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = if (showOsdControls) 148.dp else 36.dp),
                color = Color.Black.copy(alpha = 0.78f),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = "♪ [Atmospheric Dolby Atmos Cinema Score Playing] ♪",
                    style = MaterialTheme.typography.titleMedium,
                    color = TvTextPrimary,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                )
            }
        }

        // 10-Foot TV On-Screen Display (OSD) Transport Overlay
        if (showOsdControls) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0.0f to TvBackgroundDark.copy(alpha = 0.85f),
                            0.25f to Color.Transparent,
                            0.65f to Color.Transparent,
                            1.0f to TvBackgroundDark.copy(alpha = 0.94f)
                        )
                    )
            ) {
                // Top OSD Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 28.dp, vertical = 22.dp)
                        .align(Alignment.TopStart),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        TvFocusableActionButton(
                            text = "Exit Player",
                            icon = Icons.AutoMirrored.Filled.ArrowBack,
                            onClick = { onBack(exoPlayer.currentPosition) },
                            isPrimary = false,
                            testTagName = "player_exit_button"
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text(
                                text = playerDest.title,
                                style = MaterialTheme.typography.headlineMedium,
                                color = TvTextPrimary
                            )
                            Text(
                                text = playerDest.subtitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TvCyanPrimary
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (playerDest.isLiveStream) {
                            TvBadgeChip(
                                text = "● LIVE STREAM",
                                backgroundColor = TvCrimsonLive.copy(alpha = 0.25f),
                                contentColor = TvCrimsonLive,
                                borderColor = TvCrimsonLive
                            )
                        }
                        TvBadgeChip(
                            text = "DIRECT PLAY 4K",
                            contentColor = TvCyanPrimary
                        )
                    }
                }

                // Bottom OSD Transport Deck
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                        .padding(horizontal = 28.dp, vertical = 22.dp)
                ) {
                    // Timeline Scrubber
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = formatDurationMs(currentPositionMs),
                            style = MaterialTheme.typography.labelLarge,
                            color = TvTextPrimary
                        )

                        Slider(
                            value = (currentPositionMs.toFloat() / durationMs.coerceAtLeast(1L).toFloat()).coerceIn(0f, 1f),
                            onValueChange = { fraction ->
                                val target = (fraction * durationMs).toLong()
                                exoPlayer.seekTo(target)
                                currentPositionMs = target
                            },
                            modifier = Modifier.weight(1f),
                            colors = SliderDefaults.colors(
                                thumbColor = TvCyanPrimary,
                                activeTrackColor = TvCyanPrimary,
                                inactiveTrackColor = TvBorderSubtle
                            )
                        )

                        Text(
                            text = formatDurationMs(durationMs),
                            style = MaterialTheme.typography.labelLarge,
                            color = TvTextSecondary
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // D-Pad Transport Buttons Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TvFocusableActionButton(
                                text = "-10s",
                                icon = Icons.Default.Replay10,
                                onClick = {
                                    val target = (exoPlayer.currentPosition - 10_000L).coerceAtLeast(0L)
                                    exoPlayer.seekTo(target)
                                    currentPositionMs = target
                                },
                                isPrimary = false,
                                testTagName = "player_rewind_button"
                            )

                            TvFocusableActionButton(
                                text = if (isPlaying) "Pause" else "Play",
                                icon = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                onClick = {
                                    if (exoPlayer.isPlaying) {
                                        exoPlayer.pause()
                                    } else {
                                        exoPlayer.play()
                                    }
                                },
                                isPrimary = true,
                                testTagName = "player_play_pause_button"
                            )

                            TvFocusableActionButton(
                                text = "+10s",
                                icon = Icons.Default.Forward10,
                                onClick = {
                                    val target = (exoPlayer.currentPosition + 10_000L).coerceAtMost(durationMs)
                                    exoPlayer.seekTo(target)
                                    currentPositionMs = target
                                },
                                isPrimary = false,
                                testTagName = "player_forward_button"
                            )
                        }

                        TvFocusableActionButton(
                            text = if (subtitlesEnabled) "CC: On" else "CC: Off",
                            icon = Icons.Default.Subtitles,
                            onClick = { subtitlesEnabled = !subtitlesEnabled },
                            isPrimary = false,
                            testTagName = "player_cc_button"
                        )
                    }
                }
            }
        }
    }
}

private fun formatDurationMs(ms: Long): String {
    val totalSeconds = (ms / 1000L).coerceAtLeast(0L)
    val minutes = totalSeconds / 60L
    val seconds = totalSeconds % 60L
    return String.format(Locale.US, "%02d:%02d", minutes, seconds)
}
