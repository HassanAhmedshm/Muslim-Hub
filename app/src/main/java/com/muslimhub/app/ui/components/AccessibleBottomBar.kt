package com.muslimhub.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBarDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.abs
import com.muslimhub.app.data.model.FontBounds
import com.muslimhub.app.data.model.UserSettings

data class AccessibleNavTab(
    val route: String,
    val icon: ImageVector,
    val label: String
)

enum class BottomBarLayoutMode {
    SINGLE_ROW,
    TWO_ROW_HORIZONTAL,
    TWO_ROW_STACKED
}

data class BottomBarMetrics(
    val mode: BottomBarLayoutMode,
    val labelFontSp: Float,
    val iconSizeDp: Float
)

object BottomBarLayoutPolicy {
    fun resolve(
        screenWidthDp: Int,
        uiFontScale: Float,
        systemFontScale: Float,
        tabCount: Int = 5,
        maxLabelChars: Int = 7
    ): BottomBarMetrics {
        val isTablet = screenWidthDp >= 600
        val safeSystemScale = systemFontScale.coerceIn(0.85f, 2.5f)
        val safeUiScale = uiFontScale.coerceIn(
            FontBounds.MIN_UI_FONT_SCALE,
            FontBounds.MAX_UI_FONT_SCALE
        )

        val maxEffectiveDp = if (isTablet) 32f else 26f
        val rawSp = (if (isTablet) 14f else 13f) * safeUiScale
        val labelSp = rawSp.coerceAtMost(maxEffectiveDp / safeSystemScale).coerceAtLeast(12f)
        val effectiveLabelDp = labelSp * safeSystemScale

        val effectiveScale = (safeUiScale * safeSystemScale).coerceIn(1f, 2.5f)
        val iconDp = (
            if (isTablet) {
                26f + (effectiveScale - 1f) * 6f
            } else {
                22f + (effectiveScale - 1f) * 5f
            }
            ).coerceIn(22f, if (isTablet) 34f else 30f)

        val estimatedLabelWidthDp = maxLabelChars * effectiveLabelDp * 0.56f
        val safeTabCount = tabCount.coerceAtLeast(1)
        val singleRowSlotDp = (screenWidthDp - 16f - (safeTabCount - 1) * 4f) / safeTabCount

        val mode = if (estimatedLabelWidthDp + 8f <= singleRowSlotDp) {
            BottomBarLayoutMode.SINGLE_ROW
        } else {
            val firstRowCount = ((safeTabCount + 1) / 2).coerceAtLeast(1)
            val twoRowSlotDp = (screenWidthDp - 16f - (firstRowCount - 1) * 6f) / firstRowCount
            if (iconDp + 6f + estimatedLabelWidthDp + 16f <= twoRowSlotDp) {
                BottomBarLayoutMode.TWO_ROW_HORIZONTAL
            } else {
                BottomBarLayoutMode.TWO_ROW_STACKED
            }
        }

        return BottomBarMetrics(
            mode = mode,
            labelFontSp = labelSp,
            iconSizeDp = iconDp
        )
    }
}

@Composable
fun MuslimHubBottomBar(
    tabs: List<AccessibleNavTab>,
    selectedRoute: String?,
    settings: UserSettings,
    onSelectTab: (String) -> Unit,
    modifier: Modifier = Modifier,
    pageOffsetProvider: (() -> Float)? = null
) {
    val config = LocalConfiguration.current
    val systemFontScale = LocalDensity.current.fontScale
    val maxLabelChars = remember(tabs) { tabs.maxOfOrNull { it.label.length } ?: 7 }
    val metrics = remember(config.screenWidthDp, settings.uiFontScale, systemFontScale, tabs.size, maxLabelChars) {
        BottomBarLayoutPolicy.resolve(
            screenWidthDp = config.screenWidthDp,
            uiFontScale = settings.uiFontScale,
            systemFontScale = systemFontScale,
            tabCount = tabs.size,
            maxLabelChars = maxLabelChars
        )
    }

    Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 4.dp,
        shadowElevation = 6.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(NavigationBarDefaults.windowInsets)
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                when (metrics.mode) {
                    BottomBarLayoutMode.SINGLE_ROW -> {
                        val indicatorFill = MaterialTheme.colorScheme.primaryContainer
                        val indicatorStroke = MaterialTheme.colorScheme.primary
                        val itemGap = 4.dp
                        val hasSlidingIndicator = pageOffsetProvider != null && tabs.isNotEmpty()

                        Row(
                            modifier = Modifier
                                .widthIn(max = 960.dp)
                                .fillMaxWidth()
                                .then(
                                    if (hasSlidingIndicator) {
                                        Modifier.drawBehind {
                                            val count = tabs.size
                                            val gapPx = itemGap.toPx()
                                            val totalGaps = gapPx * (count - 1)
                                            val slotWidth = (size.width - totalGaps) / count
                                            val rawOffset = pageOffsetProvider()
                                                .coerceIn(0f, (count - 1).toFloat())
                                            val visualIndex = if (layoutDirection == LayoutDirection.Rtl) {
                                                (count - 1) - rawOffset
                                            } else {
                                                rawOffset
                                            }
                                            val left = visualIndex * (slotWidth + gapPx)
                                            val radius = CornerRadius(14.dp.toPx(), 14.dp.toPx())
                                            val strokeWidth = 1.5.dp.toPx()
                                            val inset = strokeWidth / 2f

                                            drawRoundRect(
                                                color = indicatorFill,
                                                topLeft = Offset(left, 0f),
                                                size = Size(slotWidth, size.height),
                                                cornerRadius = radius
                                            )
                                            drawRoundRect(
                                                color = indicatorStroke,
                                                topLeft = Offset(left + inset, inset),
                                                size = Size(
                                                    (slotWidth - strokeWidth).coerceAtLeast(0f),
                                                    (size.height - strokeWidth).coerceAtLeast(0f)
                                                ),
                                                cornerRadius = radius,
                                                style = Stroke(width = strokeWidth)
                                            )
                                        }
                                    } else {
                                        Modifier
                                    }
                                ),
                            horizontalArrangement = Arrangement.spacedBy(itemGap),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            tabs.forEachIndexed { index, tab ->
                                val selectionFraction by remember(index, pageOffsetProvider) {
                                    derivedStateOf {
                                        if (pageOffsetProvider != null) {
                                            (1f - abs(pageOffsetProvider() - index)).coerceIn(0f, 1f)
                                        } else if (selectedRoute == tab.route) {
                                            1f
                                        } else {
                                            0f
                                        }
                                    }
                                }
                                BottomBarTabItem(
                                    tab = tab,
                                    isSelected = selectedRoute == tab.route,
                                    selectionFraction = selectionFraction,
                                    drawOwnIndicator = !hasSlidingIndicator,
                                    metrics = metrics,
                                    uiFontBold = settings.uiFontBold,
                                    onClick = { onSelectTab(tab.route) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    BottomBarLayoutMode.TWO_ROW_HORIZONTAL,
                    BottomBarLayoutMode.TWO_ROW_STACKED -> {
                        val splitIndex = (tabs.size + 1) / 2
                        val topTabs = tabs.take(splitIndex)
                        val bottomTabs = tabs.drop(splitIndex)

                        Column(
                            modifier = Modifier
                                .widthIn(max = 960.dp)
                                .fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                topTabs.forEach { tab ->
                                    BottomBarTabItem(
                                        tab = tab,
                                        isSelected = selectedRoute == tab.route,
                                        metrics = metrics,
                                        uiFontBold = settings.uiFontBold,
                                        onClick = { onSelectTab(tab.route) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                            if (bottomTabs.isNotEmpty()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    bottomTabs.forEach { tab ->
                                        BottomBarTabItem(
                                            tab = tab,
                                            isSelected = selectedRoute == tab.route,
                                            metrics = metrics,
                                            uiFontBold = settings.uiFontBold,
                                            onClick = { onSelectTab(tab.route) },
                                            modifier = Modifier.weight(1f)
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
private fun BottomBarTabItem(
    tab: AccessibleNavTab,
    isSelected: Boolean,
    metrics: BottomBarMetrics,
    uiFontBold: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    selectionFraction: Float = if (isSelected) 1f else 0f,
    drawOwnIndicator: Boolean = true
) {
    val containerColor = when {
        !drawOwnIndicator -> Color.Transparent
        isSelected -> MaterialTheme.colorScheme.primaryContainer
        metrics.mode == BottomBarLayoutMode.SINGLE_ROW -> Color.Transparent
        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
    }
    val border = if (drawOwnIndicator && isSelected) {
        BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
    } else {
        null
    }
    val contentColor = lerp(
        MaterialTheme.colorScheme.onSurfaceVariant,
        MaterialTheme.colorScheme.onPrimaryContainer,
        selectionFraction
    )
    val iconTint = lerp(
        MaterialTheme.colorScheme.onSurfaceVariant,
        MaterialTheme.colorScheme.primary,
        selectionFraction
    )
    val fontWeight = when {
        selectionFraction > 0.5f || uiFontBold -> FontWeight.Bold
        else -> FontWeight.Medium
    }
    val iconScale = 1f + (0.06f * selectionFraction)

    val shape = RoundedCornerShape(14.dp)

    Surface(
        shape = shape,
        color = containerColor,
        border = border,
        modifier = modifier
            .heightIn(min = 50.dp)
            .clip(shape)
            .semantics {
                selected = isSelected
                role = Role.Tab
            }
            .clickable(onClick = onClick)
    ) {
        when (metrics.mode) {
            BottomBarLayoutMode.TWO_ROW_HORIZONTAL -> {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = tab.icon,
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier
                            .size(metrics.iconSizeDp.dp)
                            .graphicsLayer {
                                scaleX = iconScale
                                scaleY = iconScale
                            }
                    )
                    Spacer(Modifier.width(6.dp))
                    AutoFitNavText(
                        text = tab.label,
                        targetFontSp = metrics.labelFontSp,
                        mode = metrics.mode,
                        fontWeight = fontWeight,
                        color = contentColor
                    )
                }
            }

            BottomBarLayoutMode.SINGLE_ROW,
            BottomBarLayoutMode.TWO_ROW_STACKED -> {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp, vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = tab.icon,
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier
                            .size(metrics.iconSizeDp.dp)
                            .graphicsLayer {
                                scaleX = iconScale
                                scaleY = iconScale
                            }
                    )
                    Spacer(Modifier.height(3.dp))
                    AutoFitNavText(
                        text = tab.label,
                        targetFontSp = metrics.labelFontSp,
                        mode = metrics.mode,
                        fontWeight = fontWeight,
                        color = contentColor
                    )
                }
            }
        }
    }
}

@Composable
private fun AutoFitNavText(
    text: String,
    targetFontSp: Float,
    mode: BottomBarLayoutMode,
    fontWeight: FontWeight,
    color: Color
) {
    var currentSp by remember(text, targetFontSp, mode) {
        mutableFloatStateOf(targetFontSp)
    }

    Text(
        text = text,
        color = color,
        style = MaterialTheme.typography.labelMedium.copy(
            fontSize = currentSp.sp,
            lineHeight = (currentSp * 1.25f).sp,
            fontWeight = fontWeight
        ),
        textAlign = TextAlign.Center,
        maxLines = 1,
        softWrap = false,
        onTextLayout = { result ->
            if (result.didOverflowWidth && currentSp > 11f) {
                currentSp = (currentSp - 1f).coerceAtLeast(11f)
            }
        }
    )
}
