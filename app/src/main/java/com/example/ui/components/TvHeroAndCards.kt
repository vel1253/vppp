package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BookmarkAdded
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.TvMediaItem
import com.example.ui.theme.TvAmberAccent
import com.example.ui.theme.TvBackgroundDark
import com.example.ui.theme.TvBorderSubtle
import com.example.ui.theme.TvCardBackground
import com.example.ui.theme.TvCyanPrimary
import com.example.ui.theme.TvSurfaceDark
import com.example.ui.theme.TvSurfaceElevated
import com.example.ui.theme.TvTextPrimary
import com.example.ui.theme.TvTextSecondary

@Composable
fun TvFocusableActionButton(
    text: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isPrimary: Boolean = true,
    accentColor: Color = TvCyanPrimary,
    testTagName: String = "tv_action_button"
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isFocused) 1.07f else 1.0f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "button_scale"
    )

    val containerColor by animateColorAsState(
        targetValue = when {
            isFocused && isPrimary -> accentColor
            isPrimary -> accentColor.copy(alpha = 0.88f)
            isFocused -> TvSurfaceElevated
            else -> TvSurfaceDark.copy(alpha = 0.85f)
        },
        label = "button_bg"
    )

    val contentColor = if (isPrimary) Color(0xFF04131A) else TvTextPrimary
    val borderColor = if (isFocused) Color.White else if (isPrimary) Color.Transparent else TvBorderSubtle

    Surface(
        modifier = modifier
            .scale(scale)
            .height(48.dp)
            .clip(RoundedCornerShape(14.dp))
            .border(
                width = if (isFocused) 2.5.dp else 1.dp,
                color = borderColor,
                shape = RoundedCornerShape(14.dp)
            )
            .focusable(interactionSource = interactionSource)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .testTag(testTagName),
        color = containerColor,
        shape = RoundedCornerShape(14.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = text,
                tint = contentColor,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                color = contentColor,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun TvBadgeChip(
    text: String,
    modifier: Modifier = Modifier,
    backgroundColor: Color = TvSurfaceElevated.copy(alpha = 0.88f),
    contentColor: Color = TvTextPrimary,
    borderColor: Color = TvBorderSubtle
) {
    Surface(
        modifier = modifier,
        color = backgroundColor,
        shape = RoundedCornerShape(6.dp),
        border = BorderStroke(1.dp, borderColor)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = contentColor,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

@Composable
fun TvHeroShowcaseBanner(
    featuredItems: List<TvMediaItem>,
    activeIndex: Int,
    isInWatchlist: Boolean,
    savedPositionMs: Long,
    onSelectIndex: (Int) -> Unit,
    onStepHero: (Int) -> Unit,
    onPlayClicked: (TvMediaItem) -> Unit,
    onDetailsClicked: (TvMediaItem) -> Unit,
    onToggleWatchlist: (TvMediaItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val activeItem = featuredItems.getOrElse(activeIndex) { featuredItems.first() }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(320.dp)
            .clip(RoundedCornerShape(24.dp))
            .border(
                width = 1.5.dp,
                brush = Brush.horizontalGradient(
                    listOf(
                        activeItem.accentColor.copy(alpha = 0.7f),
                        TvBorderSubtle.copy(alpha = 0.3f)
                    )
                ),
                shape = RoundedCornerShape(24.dp)
            )
            .testTag("tv_hero_banner")
    ) {
        // Widescreen Key Art Backdrop
        Image(
            painter = painterResource(id = activeItem.artworkRes),
            contentDescription = activeItem.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // Multi-directional Cinema Vignette Gradients for 10-foot legibility
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        0.0f to TvBackgroundDark.copy(alpha = 0.96f),
                        0.48f to TvBackgroundDark.copy(alpha = 0.82f),
                        0.78f to TvBackgroundDark.copy(alpha = 0.35f),
                        1.0f to Color.Transparent
                    )
                )
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to Color.Transparent,
                        0.65f to Color.Transparent,
                        1.0f to TvBackgroundDark.copy(alpha = 0.95f)
                    )
                )
        )

        // Hero Content Column
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(0.75f)
                .padding(start = 28.dp, top = 24.dp, bottom = 22.dp, end = 16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                // Metadata Badges Row
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TvBadgeChip(
                        text = "FEATURED PREMIERE",
                        backgroundColor = activeItem.accentColor.copy(alpha = 0.22f),
                        contentColor = activeItem.accentColor,
                        borderColor = activeItem.accentColor.copy(alpha = 0.6f)
                    )
                    TvBadgeChip(text = activeItem.videoQualityBadge)
                    TvBadgeChip(text = activeItem.audioBadge)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .background(Color(0x33FFC400), RoundedCornerShape(6.dp))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = "IMDb Score",
                            tint = TvAmberAccent,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = activeItem.imdbScore,
                            style = MaterialTheme.typography.labelMedium,
                            color = TvAmberAccent,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = activeItem.title,
                    style = MaterialTheme.typography.displayMedium,
                    color = TvTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = "${activeItem.subtitle} • ${activeItem.year} • ${activeItem.duration} • ${activeItem.rating}",
                    style = MaterialTheme.typography.titleMedium,
                    color = activeItem.accentColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = activeItem.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TvTextSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Action Buttons Row
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                val playLabel = if (savedPositionMs > 5_000L) "Resume" else "Watch Now"
                TvFocusableActionButton(
                    text = playLabel,
                    icon = Icons.Default.PlayArrow,
                    onClick = { onPlayClicked(activeItem) },
                    isPrimary = true,
                    accentColor = activeItem.accentColor,
                    testTagName = "hero_watch_now_button"
                )

                TvFocusableActionButton(
                    text = if (isInWatchlist) "In Watchlist" else "+ Watchlist",
                    icon = if (isInWatchlist) Icons.Default.BookmarkAdded else Icons.Default.BookmarkBorder,
                    onClick = { onToggleWatchlist(activeItem) },
                    isPrimary = false,
                    testTagName = "hero_watchlist_button"
                )

                TvFocusableActionButton(
                    text = "Details",
                    icon = Icons.Default.Info,
                    onClick = { onDetailsClicked(activeItem) },
                    isPrimary = false,
                    testTagName = "hero_details_button"
                )
            }
        }

        // Bottom-Right Carousel Pagination Indicators & Prev/Next controls
        Row(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 20.dp, bottom = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IconButton(
                onClick = { onStepHero(-1) },
                modifier = Modifier
                    .size(36.dp)
                    .background(TvSurfaceDark.copy(alpha = 0.8f), CircleShape)
                    .border(1.dp, TvBorderSubtle, CircleShape)
                    .testTag("hero_prev_button")
            ) {
                Icon(
                    imageVector = Icons.Default.ChevronLeft,
                    contentDescription = "Previous Featured Title",
                    tint = TvTextPrimary
                )
            }

            featuredItems.forEachIndexed { index, item ->
                val isSelected = index == activeIndex
                val dotWidth by animateDpAsState(
                    targetValue = if (isSelected) 26.dp else 10.dp,
                    label = "carousel_dot_width"
                )
                Box(
                    modifier = Modifier
                        .height(10.dp)
                        .width(dotWidth)
                        .clip(CircleShape)
                        .background(
                            if (isSelected) item.accentColor else TvTextSecondary.copy(alpha = 0.4f)
                        )
                        .clickable { onSelectIndex(index) }
                        .testTag("hero_indicator_$index")
                )
            }

            IconButton(
                onClick = { onStepHero(1) },
                modifier = Modifier
                    .size(36.dp)
                    .background(TvSurfaceDark.copy(alpha = 0.8f), CircleShape)
                    .border(1.dp, TvBorderSubtle, CircleShape)
                    .testTag("hero_next_button")
            ) {
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = "Next Featured Title",
                    tint = TvTextPrimary
                )
            }
        }
    }
}

@Composable
fun TvMediaCard(
    item: TvMediaItem,
    onClick: () -> Unit,
    onFocused: () -> Unit,
    modifier: Modifier = Modifier,
    resumeProgressFraction: Float? = null,
    isInWatchlist: Boolean = false
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isFocused) 1.08f else 1.0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "card_focus_scale"
    )

    val borderColor by animateColorAsState(
        targetValue = if (isFocused) item.accentColor else TvBorderSubtle.copy(alpha = 0.5f),
        label = "card_border_color"
    )

    Column(
        modifier = modifier
            .width(240.dp)
            .scale(scale)
            .onFocusChanged { state ->
                if (state.isFocused) {
                    onFocused()
                }
            }
            .focusable(interactionSource = interactionSource)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .testTag("tv_media_card_${item.id}")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .shadow(
                    elevation = if (isFocused) 18.dp else 4.dp,
                    shape = RoundedCornerShape(16.dp),
                    spotColor = item.accentColor
                )
                .clip(RoundedCornerShape(16.dp))
                .background(TvCardBackground)
                .border(
                    width = if (isFocused) 3.dp else 1.dp,
                    color = borderColor,
                    shape = RoundedCornerShape(16.dp)
                )
        ) {
            Image(
                painter = painterResource(id = item.artworkRes),
                contentDescription = item.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            // Bottom gradient scrim
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0.0f to Color.Transparent,
                            0.45f to Color.Transparent,
                            1.0f to TvBackgroundDark.copy(alpha = 0.92f)
                        )
                    )
            )

            // Top Badges
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TvBadgeChip(
                    text = item.videoQualityBadge,
                    backgroundColor = TvBackgroundDark.copy(alpha = 0.78f),
                    contentColor = item.accentColor,
                    borderColor = item.accentColor.copy(alpha = 0.5f)
                )

                if (isInWatchlist) {
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .background(TvBackgroundDark.copy(alpha = 0.8f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.BookmarkAdded,
                            contentDescription = "In Watchlist",
                            tint = TvCyanPrimary,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
            }

            // Bottom Card Info inside 16:9 frame
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = TvTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "${item.year} • ${item.duration}",
                        style = MaterialTheme.typography.labelMedium,
                        color = TvTextSecondary
                    )
                    Text(
                        text = "★ ${item.imdbScore}",
                        style = MaterialTheme.typography.labelMedium,
                        color = TvAmberAccent,
                        fontWeight = FontWeight.Bold
                    )
                }

                if (resumeProgressFraction != null) {
                    Spacer(modifier = Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { resumeProgressFraction.coerceIn(0.05f, 0.95f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .clip(CircleShape),
                        color = item.accentColor,
                        trackColor = Color.White.copy(alpha = 0.25f)
                    )
                }
            }
        }
    }
}
