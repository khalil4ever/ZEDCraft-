package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.theme.ZedTheme
import com.example.ui.components.ZedButton as Button
import com.example.ui.components.ZedCard as Card

/**
 * ZEDCraft Unified Polished Glass Layout System:
 * - One consistent frosted glass card style (ZedCleanCard: 22dp radius, diagonal glass rim, 16dp padding).
 * - One consistent liquid-glass primary CTA (ZedPrimaryPill: 48dp height, capsule radius, spring motion).
 * - One consistent smooth animated editorial tab bar (ZedEditorialTabs).
 * - One consistent hairline-divided frosted glass grouped list (ZedGroupedListCard + ZedGroupedListRow).
 */

object ZedLayout {
    val ScreenHorizontal = 20.dp
    val SectionGap = 22.dp
    val ItemGap = 12.dp
    val CardPadding = 16.dp
    val CardRadius = 22.dp
}

@Composable
fun ZedCleanCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(ZedLayout.CardPadding),
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = ZedTheme.colors
    val shape = RoundedCornerShape(ZedLayout.CardRadius)
    val border = BorderStroke(1.dp, colors.border)
    val cardColors = CardDefaults.cardColors(containerColor = colors.card)

    if (onClick != null) {
        Card(
            onClick = onClick,
            modifier = modifier.fillMaxWidth(),
            shape = shape,
            colors = cardColors,
            border = border
        ) {
            Column(modifier = Modifier.padding(contentPadding), content = content)
        }
    } else {
        Card(
            modifier = modifier.fillMaxWidth(),
            shape = shape,
            colors = cardColors,
            border = border
        ) {
            Column(modifier = Modifier.padding(contentPadding), content = content)
        }
    }
}

@Composable
fun ZedPrimaryPill(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    isLoading: Boolean = false
) {
    val colors = ZedTheme.colors
    val shape = RoundedCornerShape(50)
    Button(
        onClick = onClick,
        enabled = enabled && !isLoading,
        modifier = modifier
            .height(48.dp)
            .shadow(
                elevation = if (enabled) (if (colors.isDark) 10.dp else 6.dp) else 0.dp,
                shape = shape,
                ambientColor = colors.accentPrimary.copy(alpha = 0.28f),
                spotColor = colors.accentPrimary.copy(alpha = 0.34f)
            ),
        shape = shape,
        colors = ButtonDefaults.buttonColors(
            containerColor = colors.accentPrimary,
            contentColor = colors.onAccentPrimary,
            disabledContainerColor = colors.elevated,
            disabledContentColor = colors.textMuted
        ),
        contentPadding = PaddingValues(horizontal = 20.dp)
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(16.dp),
                strokeWidth = 2.dp,
                color = colors.onAccentPrimary
            )
            Spacer(modifier = Modifier.width(8.dp))
        } else if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Clean minimal section heading — optional single text action on the right, generous top breathing room.
 */
@Composable
fun ZedMinimalSectionTitle(
    title: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    val colors = ZedTheme.colors
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = colors.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        if (actionLabel != null && onAction != null) {
            Text(
                text = actionLabel,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = colors.accentPrimary,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(onClick = onAction)
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }
    }
}

/**
 * Smooth animated underlined editorial tab bar replacing boxy chip rows across Optimize & Research.
 */
@Composable
fun <T> ZedEditorialTabBar(
    tabs: List<T>,
    selectedTab: T,
    labelOf: (T) -> String,
    testTagOf: (T) -> String,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = ZedTheme.colors
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = ZedLayout.ScreenHorizontal),
            horizontalArrangement = Arrangement.spacedBy(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            tabs.forEach { tab ->
                val isSelected = tab == selectedTab
                val textColor by animateColorAsState(
                    targetValue = if (isSelected) colors.textPrimary else colors.textMuted,
                    animationSpec = tween(200, easing = ZedEaseOut),
                    label = "tab_text_color"
                )
                val barWidth by animateDpAsState(
                    targetValue = if (isSelected) 28.dp else 0.dp,
                    animationSpec = spring(dampingRatio = 0.72f, stiffness = 460f),
                    label = "tab_bar_width"
                )
                Column(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onSelect(tab) }
                        .padding(top = 10.dp)
                        .testTag(testTagOf(tab)),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = labelOf(tab),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = textColor,
                        maxLines = 1
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Box(
                        modifier = Modifier
                            .width(barWidth)
                            .height(2.5.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(colors.accentPrimary)
                    )
                }
            }
        }
        HorizontalDivider(color = colors.border.copy(alpha = 0.55f), thickness = 1.dp)
    }
}

/**
 * Clean grouped glass list container (single frosted surface with subtle hairline dividers between rows).
 */
@Composable
fun ZedGroupedListCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    ZedCleanCard(
        modifier = modifier,
        contentPadding = PaddingValues(0.dp),
        content = content
    )
}

/** Reusable circular frosted icon badge used across grouped rows and toggles. */
@Composable
fun ZedGlassIconBadge(
    icon: ImageVector,
    modifier: Modifier = Modifier,
    tint: Color = ZedTheme.colors.textPrimary
) {
    val colors = ZedTheme.colors
    val badgeFill = if (colors.isDark) Color.White.copy(alpha = 0.06f) else Color.Black.copy(alpha = 0.045f)
    Box(
        modifier = modifier
            .size(34.dp)
            .zedGlassSurface(
                shape = CircleShape,
                fill = badgeFill,
                isDark = colors.isDark,
                sheenStrength = 0.65f
            )
            .clip(CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
fun ZedGroupedListRow(
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    icon: ImageVector? = null,
    trailingText: String? = null,
    trailingColor: Color? = null,
    showDivider: Boolean = true,
    showChevron: Boolean = true
) {
    val colors = ZedTheme.colors
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.985f else 1f,
        animationSpec = if (pressed) tween(100, easing = ZedEaseOut) else spring(dampingRatio = 0.6f, stiffness = 500f),
        label = "row_press_scale"
    )
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer { scaleX = scale; scaleY = scale }
                .clickable(
                    interactionSource = interactionSource,
                    indication = androidx.compose.foundation.LocalIndication.current,
                    onClick = onClick
                )
                .padding(horizontal = 16.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (icon != null) {
                ZedGlassIconBadge(icon = icon, tint = colors.textSecondary)
                Spacer(modifier = Modifier.width(12.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium,
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!subtitle.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            if (!trailingText.isNullOrBlank()) {
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = trailingText,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = trailingColor ?: colors.textSecondary,
                    maxLines = 1
                )
            }
            if (showChevron) {
                Spacer(modifier = Modifier.width(6.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = colors.textMuted,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
        if (showDivider) {
            HorizontalDivider(
                color = colors.border.copy(alpha = 0.45f),
                thickness = 0.75.dp,
                modifier = Modifier.padding(start = if (icon != null) 62.dp else 16.dp)
            )
        }
    }
}
