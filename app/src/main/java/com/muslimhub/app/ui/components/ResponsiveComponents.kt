@file:OptIn(ExperimentalLayoutApi::class)

package com.muslimhub.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.muslimhub.app.core.quran.TajweedRenderer
import com.muslimhub.app.core.quran.TajweedRule
import com.muslimhub.app.core.theme.LocalAppLanguage
import com.muslimhub.app.core.theme.LocalAppStrings
import com.muslimhub.app.core.theme.LocalIsDarkTheme
import com.muslimhub.app.core.theme.LocalUserSettings
import com.muslimhub.app.core.theme.arabicFontFamily
import com.muslimhub.app.core.theme.quranFontFamily
import com.muslimhub.app.core.theme.quranFontFromArabic
import com.muslimhub.app.data.model.ArabicFontType
import com.muslimhub.app.data.model.ControlStyle
import com.muslimhub.app.data.model.FontBounds
import com.muslimhub.app.data.model.QuranFontType
import com.muslimhub.app.data.model.UserSettings
import com.muslimhub.app.data.preferences.UserPreferencesRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/**
 * Adaptive margin & 680dp readable width cap inspired by Noor: Minimalist Quran,
 * preventing cramped edges on small/zoomed phones and overly wide lines on tablets.
 */
@Composable
fun adaptiveHorizontalMarginDp(): Dp {
    val config = LocalConfiguration.current
    val fontScale = LocalDensity.current.fontScale
    return if (config.screenWidthDp <= 360 || fontScale >= 1.3f) 10.dp else 16.dp
}

@Composable
fun ResponsiveScreenContainer(
    modifier: Modifier = Modifier,
    horizontalPadding: Dp = adaptiveHorizontalMarginDp(),
    content: @Composable ColumnScope.() -> Unit
) {
    val userSettings = LocalUserSettings.current
    val maxContentWidth = when {
        userSettings.uiFontScale > 1.6f ||
            userSettings.arabicFontSizeSp > 48 ||
            userSettings.quranFontSizeSp > 60 -> 960.dp
        userSettings.uiFontScale > 1.25f ||
            userSettings.arabicFontSizeSp > 32 ||
            userSettings.quranFontSizeSp > 40 -> 800.dp
        else -> 680.dp
    }
    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = maxContentWidth)
                .fillMaxWidth()
                .padding(horizontal = horizontalPadding),
            content = content
        )
    }
}

/**
 * Accessible control button that adapts to Noor's ControlStyle (Clear Words vs Compact Icons)
 * and keeps >= 48dp touch targets.
 */
@Composable
fun AdaptiveActionButton(
    label: String,
    icon: ImageVector,
    controlStyle: ControlStyle,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surfaceVariant,
    contentColor: Color = MaterialTheme.colorScheme.primary
) {
    Surface(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .semantics { contentDescription = label },
        shape = RoundedCornerShape(12.dp),
        color = containerColor
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = if (controlStyle == ControlStyle.WORDS) 12.dp else 10.dp,
                vertical = 8.dp
            ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(18.dp)
            )
            if (controlStyle == ControlStyle.WORDS) {
                Spacer(Modifier.width(6.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    color = contentColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/**
 * Noor-inspired Mushaf card for Qur'an passages in Azkhar:
 * - Honors dedicated Quran font type, font size, bold weight, Tajweed letter colors,
 *   double-ruled Mushaf border frame, and optional Light Paper card in Dark Mode.
 */
@Composable
fun MushafFramedQuranCard(
    text: String,
    tajweedSpans: String,
    label: String?,
    settings: UserSettings,
    modifier: Modifier = Modifier
) {
    val appDark = LocalIsDarkTheme.current
    val useCustom = settings.useCustomQuranSettingsInAzkar
    val isCardDark = appDark && !(useCustom && settings.lightQuranCardsInDarkMode)

    val cardBg = if (isCardDark) {
        Color(0xFF121613)
    } else {
        Color(0xFFF5F7F3)
    }
    val inkColor = if (isCardDark) Color(0xFFECEFE9) else Color(0xFF20251F)
    val outerBorderColor = if (isCardDark) Color(0xFF2B372F) else Color(0xFFD1D9CE)
    val innerBorderColor = if (isCardDark) Color(0xFF3D4E42) else Color(0xFFAEBBAC)

    val fontType = if (useCustom) settings.quranFontType else quranFontFromArabic(settings.arabicFontType)
    val fontSizeSp = if (useCustom) settings.quranFontSizeSp else settings.arabicFontSizeSp
    val isBold = if (useCustom) settings.quranFontBold else settings.arabicFontBold
    val useTajweedColors = if (useCustom) settings.quranTajweedColored else false
    val showFrame = if (useCustom) settings.showMushafFrame else false

    val rendered = if (tajweedSpans.isNotBlank()) {
        TajweedRenderer.buildTajweedAnnotatedString(text, tajweedSpans, useTajweedColors, isCardDark)
    } else {
        TajweedRenderer.buildHeuristicQuranTajweed(text, useTajweedColors, isCardDark)
    }

    val outerModifier = if (showFrame) {
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(cardBg)
            .border(1.dp, outerBorderColor, RoundedCornerShape(14.dp))
            .padding(4.dp)
            .border(1.dp, innerBorderColor, RoundedCornerShape(10.dp))
            .padding(horizontal = 14.dp, vertical = 12.dp)
    } else {
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(cardBg)
            .padding(horizontal = 14.dp, vertical = 10.dp)
    }

    Column(modifier = outerModifier) {
        if (!label.isNullOrBlank()) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (isCardDark) Color(0xFF68B98D) else Color(0xFF24533F),
                modifier = Modifier.padding(bottom = 6.dp)
            )
        }
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Text(
                text = rendered,
                fontFamily = quranFontFamily(fontType),
                fontSize = fontSizeSp.sp,
                lineHeight = (fontSizeSp * 1.65f).sp,
                fontWeight = if (isBold) FontWeight.Bold else FontWeight.Normal,
                color = inkColor,
                textAlign = TextAlign.Start,
                style = MaterialTheme.typography.bodyLarge.copy(
                    textDirection = TextDirection.Rtl
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun FontStepperRow(
    title: String,
    valueText: String,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit,
    canDecrease: Boolean,
    canIncrease: Boolean
) {
    val strings = LocalAppStrings.current
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(Modifier.height(8.dp))
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            itemVerticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedButton(
                onClick = onDecrease,
                enabled = canDecrease,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .semantics { contentDescription = strings.decreaseFontDesc }
            ) {
                Text("أ−", style = MaterialTheme.typography.titleMedium)
            }
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Text(
                    text = valueText,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )
            }
            OutlinedButton(
                onClick = onIncrease,
                enabled = canIncrease,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .semantics { contentDescription = strings.increaseFontDesc }
            ) {
                Text("أ+", style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}

@Composable
fun TajweedLegendGrid(isDarkSurface: Boolean) {
    val lang = LocalAppLanguage.current
    val strings = LocalAppStrings.current
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = strings.tajweedLegendTitle,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(8.dp))
            TajweedRule.entries.forEach { rule ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(14.dp)
                            .clip(CircleShape)
                            .background(rule.colorFor(isDarkSurface))
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = rule.localizedLabel(lang),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

/**
 * In-reader typography & Noor Quran display sheet usable directly inside Azkhar Detail & Hadith Detail.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickTypographySheet(
    settings: UserSettings,
    prefs: UserPreferencesRepository,
    scope: CoroutineScope,
    includeQuranControls: Boolean,
    onDismiss: () -> Unit
) {
    val strings = LocalAppStrings.current
    val lang = LocalAppLanguage.current
    val isDark = LocalIsDarkTheme.current

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = strings.fontDisplaySettings,
                    style = MaterialTheme.typography.headlineSmall
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = strings.cancel)
                }
            }

            // General Arabic Size + Bold + Font Family
            FontStepperRow(
                title = strings.arabicFontSizeLabel,
                valueText = "${settings.arabicFontSizeSp} sp",
                canDecrease = settings.arabicFontSizeSp > FontBounds.MIN_ARABIC_FONT_SP,
                canIncrease = settings.arabicFontSizeSp < FontBounds.MAX_ARABIC_FONT_SP,
                onDecrease = {
                    scope.launch {
                        prefs.setArabicFontSizeSp(FontBounds.stepArabicFontSize(settings.arabicFontSizeSp, increase = false))
                    }
                },
                onIncrease = {
                    scope.launch {
                        prefs.setArabicFontSizeSp(FontBounds.stepArabicFontSize(settings.arabicFontSizeSp, increase = true))
                    }
                }
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(strings.arabicBoldLabel, style = MaterialTheme.typography.bodyLarge)
                Switch(
                    checked = settings.arabicFontBold,
                    onCheckedChange = { scope.launch { prefs.setArabicFontBold(it) } }
                )
            }

            Text(strings.arabicFontTypeLabel, style = MaterialTheme.typography.titleSmall)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ArabicFontType.entries.forEach { font ->
                    FilterChip(
                        selected = settings.arabicFontType == font,
                        onClick = { scope.launch { prefs.setArabicFontType(font) } },
                        label = { Text(font.localizedTitle(lang)) }
                    )
                }
            }

            // UI & Translation Scale + Bold
            val uiPercent = FontBounds.uiFontScalePercent(settings.uiFontScale)
            FontStepperRow(
                title = strings.uiFontSizeLabel,
                valueText = "$uiPercent%",
                canDecrease = uiPercent > 85,
                canIncrease = uiPercent < 200,
                onDecrease = {
                    scope.launch {
                        prefs.setUiFontScale(FontBounds.stepUiFontScale(settings.uiFontScale, increase = false))
                    }
                },
                onIncrease = {
                    scope.launch {
                        prefs.setUiFontScale(FontBounds.stepUiFontScale(settings.uiFontScale, increase = true))
                    }
                }
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(strings.uiBoldLabel, style = MaterialTheme.typography.bodyLarge)
                Switch(
                    checked = settings.uiFontBold,
                    onCheckedChange = { scope.launch { prefs.setUiFontBold(it) } }
                )
            }

            if (includeQuranControls) {
                HorizontalDivider()
                Text(
                    text = strings.sectionQuranInAzkar,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                        Text(strings.useCustomQuranSettingsLabel, style = MaterialTheme.typography.bodyLarge)
                        Text(
                            strings.useCustomQuranSettingsSub,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = settings.useCustomQuranSettingsInAzkar,
                        onCheckedChange = { scope.launch { prefs.setUseCustomQuranSettingsInAzkar(it) } }
                    )
                }

                if (settings.useCustomQuranSettingsInAzkar) {
                    // Live Noor Preview
                    MushafFramedQuranCard(
                        text = "بِسۡمِ ٱللَّهِ ٱلرَّحۡمَٰنِ ٱلرَّحِيمِ",
                        tajweedSpans = "7:8:s;15:16:s;16:17:s;17:20:t;24:25:n;28:29:s;29:30:s;30:33:t;35:36:2",
                        label = strings.fontPreviewLabel,
                        settings = settings
                    )

                    FontStepperRow(
                        title = strings.quranFontSizeLabel,
                        valueText = "${settings.quranFontSizeSp} sp",
                        canDecrease = settings.quranFontSizeSp > FontBounds.MIN_QURAN_FONT_SP,
                        canIncrease = settings.quranFontSizeSp < FontBounds.MAX_QURAN_FONT_SP,
                        onDecrease = {
                            scope.launch {
                                prefs.setQuranFontSizeSp(FontBounds.stepQuranFontSize(settings.quranFontSizeSp, increase = false))
                            }
                        },
                        onIncrease = {
                            scope.launch {
                                prefs.setQuranFontSizeSp(FontBounds.stepQuranFontSize(settings.quranFontSizeSp, increase = true))
                            }
                        }
                    )

                    Text(strings.quranFontTypeLabel, style = MaterialTheme.typography.titleSmall)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        QuranFontType.entries.forEach { qFont ->
                            FilterChip(
                                selected = settings.quranFontType == qFont,
                                onClick = { scope.launch { prefs.setQuranFontType(qFont) } },
                                label = { Text(qFont.localizedTitle(lang)) }
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(strings.quranBoldLabel, style = MaterialTheme.typography.bodyLarge)
                        Switch(
                            checked = settings.quranFontBold,
                            onCheckedChange = { scope.launch { prefs.setQuranFontBold(it) } }
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                            Text(strings.quranTajweedColoredLabel, style = MaterialTheme.typography.bodyLarge)
                            Text(
                                strings.quranTajweedColoredSub,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = settings.quranTajweedColored,
                            onCheckedChange = { scope.launch { prefs.setQuranTajweedColored(it) } }
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(strings.mushafFrameLabel, style = MaterialTheme.typography.bodyLarge)
                        Switch(
                            checked = settings.showMushafFrame,
                            onCheckedChange = { scope.launch { prefs.setShowMushafFrame(it) } }
                        )
                    }

                    if (isDark) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(strings.lightQuranCardsLabel, style = MaterialTheme.typography.bodyLarge)
                            Switch(
                                checked = settings.lightQuranCardsInDarkMode,
                                onCheckedChange = { scope.launch { prefs.setLightQuranCardsInDarkMode(it) } }
                            )
                        }
                    }
                }
            }
        }
    }
}
