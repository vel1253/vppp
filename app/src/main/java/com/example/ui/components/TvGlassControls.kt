package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.theme.TvCyanPrimary
import com.example.ui.theme.TvTextPrimary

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
        targetValue = if (isFocused) 1.06f else 1.0f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "button_scale"
    )

    val contentColor = if (isPrimary && isFocused) Color(0xFF04131A) else TvTextPrimary

    Box(
        modifier = modifier
            .scale(scale)
            .height(48.dp)
            .then(
                if (isPrimary) {
                    Modifier
                        .shadow(
                            elevation = if (isFocused) 20.dp else 10.dp,
                            shape = RoundedCornerShape(16.dp),
                            ambientColor = accentColor.copy(alpha = 0.6f),
                            spotColor = accentColor.copy(alpha = 0.8f)
                        )
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            Brush.linearGradient(
                                if (isFocused) {
                                    listOf(Color.White.copy(alpha = 0.94f), accentColor)
                                } else {
                                    listOf(
                                        accentColor.copy(alpha = 0.52f),
                                        accentColor.copy(alpha = 0.26f)
                                    )
                                }
                            )
                        )
                        .border(
                            width = if (isFocused) 2.2.dp else 1.4.dp,
                            brush = Brush.linearGradient(
                                listOf(
                                    Color.White.copy(alpha = 0.85f),
                                    accentColor.copy(alpha = 0.85f),
                                    Color.White.copy(alpha = 0.35f)
                                )
                            ),
                            shape = RoundedCornerShape(16.dp)
                        )
                } else {
                    Modifier.liquidGlass(
                        shape = RoundedCornerShape(16.dp),
                        accentColor = accentColor,
                        isFocused = isFocused,
                        glassAlpha = 0.16f,
                        cornerRadiusDp = 16.dp
                    )
                }
            )
            .focusable(interactionSource = interactionSource)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .testTag(testTagName),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = text,
                tint = if (isPrimary && !isFocused) Color.White else contentColor,
                modifier = Modifier.size(19.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                color = if (isPrimary && !isFocused) Color.White else contentColor,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun TvBadgeChip(
    text: String,
    modifier: Modifier = Modifier,
    backgroundColor: Color = Color.White.copy(alpha = 0.14f),
    contentColor: Color = TvTextPrimary,
    borderColor: Color = Color.White.copy(alpha = 0.32f)
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(
                Brush.linearGradient(
                    listOf(
                        backgroundColor,
                        backgroundColor.copy(alpha = (backgroundColor.alpha * 0.55f).coerceAtLeast(0.06f))
                    )
                )
            )
            .border(1.dp, borderColor, RoundedCornerShape(8.dp))
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = contentColor,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
        )
    }
}
