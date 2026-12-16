@file:OptIn(ExperimentalLayoutApi::class)

package com.muslimhub.app.ui.tasbih

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import com.muslimhub.app.ui.icons.AppIcons
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.muslimhub.app.core.AppContainer
import com.muslimhub.app.core.theme.LocalAppLanguage
import com.muslimhub.app.core.theme.LocalAppStrings
import com.muslimhub.app.core.theme.arabicFontFamily
import com.muslimhub.app.data.model.AppLanguage
import com.muslimhub.app.data.model.FontBounds
import com.muslimhub.app.data.model.UserSettings
import com.muslimhub.app.ui.components.ResponsiveScreenContainer
import com.muslimhub.app.ui.components.adaptiveHorizontalMarginDp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun TasbihScreen(
    container: AppContainer,
    settings: UserSettings
) {
    val vm: TasbihViewModel = viewModel(factory = TasbihViewModel.Factory(container))
    val stored by vm.state.collectAsStateWithLifecycle()

    val strings = LocalAppStrings.current
    val lang = LocalAppLanguage.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val snackbarHost = remember { SnackbarHostState() }
    val hMargin = adaptiveHorizontalMarginDp()

    var showAddDialog by remember { mutableStateOf(false) }
    var targetOverride by remember { mutableIntStateOf(-1) }
    var pulseTrigger by remember { mutableStateOf(false) }

    val allPresets = vm.allPresets(stored)
    val active = vm.activePreset(stored)
    val isRandomMode = stored.randomDhikrMode
    val effectiveTarget = if (stored.fatimahMode || isRandomMode || targetOverride < 0) active.target else targetOverride
    val currentCount = if (isRandomMode) stored.randomSessionCount else (stored.countsByPreset[active.id] ?: 0)

    val buttonScale by animateFloatAsState(
        targetValue = if (pulseTrigger) 0.94f else 1f,
        animationSpec = spring(),
        label = "tasbihScale"
    )

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHost) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(vertical = 12.dp)
        ) {
            ResponsiveScreenContainer {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    itemVerticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = strings.tasbihTitle,
                        style = MaterialTheme.typography.headlineMedium
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilterChip(
                            selected = settings.tasbihHapticEnabled,
                            onClick = {
                                scope.launch {
                                    container.preferences.setTasbihHapticEnabled(!settings.tasbihHapticEnabled)
                                }
                            },
                            leadingIcon = {
                                Icon(AppIcons.Vibration, contentDescription = null, modifier = Modifier.size(16.dp))
                            },
                            label = { Text(strings.hapticLabel) }
                        )
                        OutlinedButton(onClick = { showAddDialog = true }) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(strings.addCustomDhikr)
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            // Mode & Preset chips: Random Dhikr, Tasbih Fatimah, and all presets
            LazyRow(
                contentPadding = PaddingValues(horizontal = hMargin),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        selected = isRandomMode,
                        onClick = {
                            targetOverride = -1
                            vm.toggleRandomDhikrMode(!isRandomMode)
                        },
                        leadingIcon = {
                            Icon(AppIcons.Shuffle, contentDescription = null, modifier = Modifier.size(16.dp))
                        },
                        label = { Text(strings.randomDhikrModeLabel) }
                    )
                }
                item {
                    FilterChip(
                        selected = stored.fatimahMode,
                        onClick = {
                            targetOverride = -1
                            vm.toggleFatimahMode(!stored.fatimahMode)
                        },
                        label = { Text(strings.tasbihFatimahLabel) }
                    )
                }
                items(allPresets, key = { it.id }) { preset ->
                    FilterChip(
                        selected = !stored.fatimahMode && !isRandomMode && active.id == preset.id,
                        onClick = {
                            targetOverride = -1
                            vm.selectPreset(preset.id)
                        },
                        label = {
                            Text(
                                text = if (lang == AppLanguage.ARABIC) preset.arabic else preset.transliteration
                            )
                        },
                        trailingIcon = if (preset.isCustom) {
                            {
                                Icon(
                                    Icons.Default.Close,
                                    contentDescription = strings.deleteCustomPreset,
                                    modifier = Modifier
                                        .size(16.dp)
                                        .clickable { vm.deleteCustomPreset(preset.id) }
                                )
                            }
                        } else null
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            ResponsiveScreenContainer {
                if (!isRandomMode) {
                    // Standard / Fatimah Active Dhikr Card
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                val tasbihFontSize = (settings.arabicFontSizeSp + 4)
                                    .coerceAtMost(FontBounds.MAX_ARABIC_FONT_SP + 4)
                                Text(
                                    text = active.arabic,
                                    fontFamily = arabicFontFamily(settings.arabicFontType),
                                    fontSize = tasbihFontSize.sp,
                                    lineHeight = (tasbihFontSize * 1.45f).sp,
                                    fontWeight = if (settings.arabicFontBold) FontWeight.Bold else FontWeight.Normal,
                                    textAlign = TextAlign.Center,
                                    style = MaterialTheme.typography.headlineMedium.copy(
                                        textDirection = TextDirection.Rtl
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            if (active.transliteration.isNotBlank() && lang == AppLanguage.ENGLISH) {
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = active.transliteration,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    textAlign = TextAlign.Center
                                )
                            }
                            if (active.translationEn.isNotBlank() && lang == AppLanguage.ENGLISH) {
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = active.translationEn,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(16.dp))
                }

                // Responsive Giant Tap Circle (shows Random Dhikr text inside when Random Mode is ON)
                BoxWithConstraints(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    val circleSize = if (isRandomMode) {
                        (maxWidth * 0.72f).coerceIn(220.dp, 360.dp)
                    } else {
                        (maxWidth * 0.56f).coerceIn(170.dp, 280.dp)
                    }
                    val progress = if (effectiveTarget > 0) {
                        (currentCount.toFloat() / effectiveTarget.toFloat()).coerceIn(0f, 1f)
                    } else {
                        ((currentCount % 33).toFloat() / 33f)
                    }
                    val trackColor = MaterialTheme.colorScheme.surfaceVariant
                    val activeArcColor = if (effectiveTarget > 0 && currentCount >= effectiveTarget) {
                        MaterialTheme.colorScheme.secondary
                    } else {
                        MaterialTheme.colorScheme.primary
                    }

                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surface,
                        tonalElevation = 6.dp,
                        shadowElevation = 6.dp,
                        modifier = Modifier
                            .size(circleSize)
                            .scale(buttonScale)
                            .clip(CircleShape)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) {
                                if (settings.tasbihHapticEnabled) {
                                    val isTargetHit = effectiveTarget > 0 && (currentCount + 1) == effectiveTarget
                                    haptic.performHapticFeedback(
                                        if (isTargetHit) HapticFeedbackType.LongPress else HapticFeedbackType.TextHandleMove
                                    )
                                }
                                vm.increment(active)
                                scope.launch {
                                    pulseTrigger = true
                                    delay(90)
                                    pulseTrigger = false
                                }
                            }
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                            Canvas(modifier = Modifier.fillMaxSize().padding(10.dp)) {
                                drawArc(
                                    color = trackColor,
                                    startAngle = -90f,
                                    sweepAngle = 360f,
                                    useCenter = false,
                                    style = Stroke(width = 14f, cap = StrokeCap.Round)
                                )
                                drawArc(
                                    color = activeArcColor,
                                    startAngle = -90f,
                                    sweepAngle = 360f * progress,
                                    useCenter = false,
                                    style = Stroke(width = 14f, cap = StrokeCap.Round)
                                )
                            }

                            if (isRandomMode) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 28.dp, vertical = 22.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = MaterialTheme.colorScheme.primaryContainer
                                    ) {
                                        Text(
                                            text = "$currentCount",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 3.dp)
                                        )
                                    }
                                    Spacer(Modifier.height(10.dp))
                                    AnimatedContent(
                                        targetState = active,
                                        transitionSpec = {
                                            (fadeIn() + scaleIn(initialScale = 0.94f)) togetherWith fadeOut()
                                        },
                                        label = "randomDhikrInsideCircle"
                                    ) { dhikr ->
                                        val baseSize = when {
                                            dhikr.arabic.length > 48 -> 18f
                                            dhikr.arabic.length > 28 -> 21f
                                            else -> 25f
                                        }
                                        val arabicScale = (settings.arabicFontSizeSp / 22f).coerceIn(0.9f, 1.5f)
                                        val circleScale = (circleSize.value / 250f).coerceIn(1f, 1.35f)
                                        val randomDhikrSp = (baseSize * arabicScale.coerceAtMost(circleScale * 1.25f))
                                            .coerceIn(16f, 36f)
                                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                            Text(
                                                text = dhikr.arabic,
                                                fontFamily = arabicFontFamily(settings.arabicFontType),
                                                fontSize = randomDhikrSp.sp,
                                                lineHeight = (randomDhikrSp * 1.32f).sp,
                                                fontWeight = if (settings.arabicFontBold) FontWeight.Bold else FontWeight.Medium,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                textAlign = TextAlign.Center,
                                                maxLines = 3,
                                                overflow = TextOverflow.Ellipsis,
                                                style = MaterialTheme.typography.titleLarge.copy(
                                                    textDirection = TextDirection.Rtl
                                                ),
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                        }
                                    }
                                    Spacer(Modifier.height(8.dp))
                                    Text(
                                        text = strings.tapToShuffleHint,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        textAlign = TextAlign.Center,
                                        maxLines = 2
                                    )
                                }
                            } else {
                                val countSp = (44f * settings.uiFontScale.coerceIn(1f, 1.4f)).coerceAtMost(62f)
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = "$currentCount",
                                        style = MaterialTheme.typography.displaySmall.copy(fontSize = countSp.sp),
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                        Text(
                                            text = if (effectiveTarget > 0) "/ $effectiveTarget" else strings.unlimitedLabel,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = strings.tapToCount,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                                    )
                                }
                            }
                        }
                    }
                }

                // In Random Dhikr mode, show full transliteration & translation neatly below circle in English
                if (isRandomMode && lang == AppLanguage.ENGLISH) {
                    Spacer(Modifier.height(12.dp))
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = active.transliteration,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.primary,
                                textAlign = TextAlign.Center
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = active.translationEn,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))

                // Quick Target Selector (when in standard preset mode)
                if (!stored.fatimahMode && !isRandomMode) {
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(33, 99, 100, 1000, 0).forEach { targetVal ->
                            FilterChip(
                                selected = effectiveTarget == targetVal,
                                onClick = {
                                    targetOverride = targetVal
                                    if (active.isCustom) vm.updateTarget(active, targetVal)
                                },
                                label = {
                                    Text(if (targetVal == 0) strings.unlimitedLabel else "$targetVal")
                                },
                                modifier = Modifier.padding(horizontal = 3.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                }

                // Controls: Undo & Reset + Stats
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    itemVerticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { vm.undoOne(active) },
                            enabled = currentCount > 0,
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Icon(AppIcons.Undo, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(strings.undo)
                        }
                        OutlinedButton(
                            onClick = {
                                vm.resetActive(active, currentCount, isRandomMode)
                                scope.launch {
                                    val res = snackbarHost.showSnackbar(
                                        message = strings.countResetSnackbar,
                                        actionLabel = strings.undo,
                                        duration = SnackbarDuration.Short
                                    )
                                    if (res == SnackbarResult.ActionPerformed) {
                                        vm.restoreLastReset(isRandomMode)
                                    }
                                }
                            },
                            enabled = currentCount > 0,
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(strings.reset)
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(strings.todayTotalLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("${stored.todayTotal}", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(strings.lifetimeTotalLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("${stored.lifetimeTotal}", style = MaterialTheme.typography.titleMedium)
                        }
                    }
                }

                Spacer(Modifier.height(20.dp))
            }
        }
    }

    if (showAddDialog) {
        var arabicInput by remember { mutableStateOf("") }
        var translitInput by remember { mutableStateOf("") }
        var transInput by remember { mutableStateOf("") }
        var targetInput by remember { mutableStateOf("33") }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text(strings.addCustomDhikr) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = arabicInput,
                        onValueChange = { arabicInput = it },
                        label = { Text(strings.customArabicHint) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = translitInput,
                        onValueChange = { translitInput = it },
                        label = { Text(strings.customTranslitHint) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = transInput,
                        onValueChange = { transInput = it },
                        label = { Text(strings.customTranslationHint) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = targetInput,
                        onValueChange = { targetInput = it.filter { c -> c.isDigit() } },
                        label = { Text(strings.customTargetHint) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        vm.addCustomPreset(
                            arabicInput,
                            translitInput,
                            transInput,
                            targetInput.toIntOrNull() ?: 33
                        )
                        showAddDialog = false
                    },
                    enabled = arabicInput.isNotBlank()
                ) {
                    Text(strings.save)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text(strings.cancel)
                }
            }
        )
    }
}
