@file:OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)

package com.muslimhub.app.ui.azkar

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import com.muslimhub.app.ui.icons.AppIcons
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.muslimhub.app.core.AppContainer
import com.muslimhub.app.core.quran.AzkarTextSegment
import com.muslimhub.app.core.quran.TajweedRenderer
import com.muslimhub.app.core.theme.LocalAppLanguage
import com.muslimhub.app.core.theme.LocalAppStrings
import com.muslimhub.app.core.theme.arabicFontFamily
import com.muslimhub.app.data.model.AppLanguage
import com.muslimhub.app.data.model.AzkarItem
import com.muslimhub.app.data.model.UserSettings
import com.muslimhub.app.ui.components.AdaptiveActionButton
import com.muslimhub.app.ui.components.MushafFramedQuranCard
import com.muslimhub.app.ui.components.QuickTypographySheet
import com.muslimhub.app.ui.components.ResponsiveScreenContainer
import kotlinx.coroutines.launch

@Composable
fun AzkarDetailScreen(
    container: AppContainer,
    settings: UserSettings,
    categoryId: Int,
    favoritesOnly: Boolean,
    onBack: () -> Unit
) {
    val vm: AzkarViewModel = viewModel(factory = AzkarViewModel.Factory(container))
    val categories by vm.categories.collectAsStateWithLifecycle()
    val favIds by vm.favoriteIds.collectAsStateWithLifecycle()
    val progress by vm.dailyProgress.collectAsStateWithLifecycle()

    val strings = LocalAppStrings.current
    val lang = LocalAppLanguage.current
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val snackbarHost = remember { SnackbarHostState() }

    var showFontSheet by remember { mutableStateOf(false) }

    val category = if (!favoritesOnly) categories.firstOrNull { it.id == categoryId } else null
    val itemsList = if (favoritesOnly) {
        vm.favoriteItems(favIds)
    } else {
        category?.items.orEmpty()
    }
    val hasQuranInChapter = itemsList.any { it.hasQuran || it.quranPassages.isNotEmpty() }
    val titleText = if (favoritesOnly) {
        strings.favoritesTitle
    } else {
        category?.localizedTitle(lang) ?: strings.azkarTitle
    }

    val completedCount = itemsList.count { (progress[it.id] ?: 0) >= it.repeat }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHost) },
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = titleText,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                    }
                },
                actions = {
                    IconButton(onClick = { showFontSheet = true }) {
                        Icon(AppIcons.TextFields, contentDescription = strings.fontDisplaySettings)
                    }
                    if (!favoritesOnly && category != null) {
                        IconButton(onClick = {
                            vm.resetCategory(category)
                            scope.launch { snackbarHost.showSnackbar(strings.resetDone) }
                        }) {
                            Icon(Icons.Default.Refresh, contentDescription = strings.resetProgress)
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (itemsList.isNotEmpty()) {
                item {
                    ResponsiveScreenContainer {
                        Column {
                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                itemVerticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = strings.progressFormat(completedCount, itemsList.size),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                AdaptiveActionButton(
                                    label = strings.fontDisplaySettings,
                                    icon = AppIcons.TextFields,
                                    controlStyle = settings.controlStyle,
                                    onClick = { showFontSheet = true }
                                )
                            }
                            Spacer(Modifier.height(8.dp))
                            LinearProgressIndicator(
                                progress = {
                                    if (itemsList.isEmpty()) 0f else completedCount.toFloat() / itemsList.size.toFloat()
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(4.dp))
                            )
                        }
                    }
                }
            }

            if (itemsList.isEmpty()) {
                item {
                    ResponsiveScreenContainer {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 48.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (favoritesOnly) strings.noFavoritesYet else strings.noAzkarMatch,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                items(itemsList, key = { it.id }) { item ->
                    val currentCount = progress[item.id] ?: 0
                    val isFav = item.id in favIds
                    ResponsiveScreenContainer {
                        AzkarItemCard(
                            item = item,
                            currentCount = currentCount,
                            isFavorite = isFav,
                            settings = settings,
                            onTapCount = {
                                if (currentCount < item.repeat) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    vm.incrementCount(item)
                                }
                            },
                            onToggleFavorite = { vm.toggleFavorite(item.id) },
                            onShare = {
                                val source = item.localizedSource(lang)
                                val text = buildList {
                                    add(item.arabic)
                                    if (item.translation.isNotBlank()) add(item.translation)
                                    if (source.isNotBlank()) add("${strings.sourceLabel}: $source")
                                }.joinToString("\n\n")
                                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, text)
                                }
                                context.startActivity(Intent.createChooser(sendIntent, titleText))
                            }
                        )
                    }
                }
            }
        }
    }

    if (showFontSheet) {
        QuickTypographySheet(
            settings = settings,
            prefs = container.preferences,
            scope = scope,
            includeQuranControls = hasQuranInChapter,
            onDismiss = { showFontSheet = false }
        )
    }
}

@Composable
private fun AzkarItemCard(
    item: AzkarItem,
    currentCount: Int,
    isFavorite: Boolean,
    settings: UserSettings,
    onTapCount: () -> Unit,
    onToggleFavorite: () -> Unit,
    onShare: () -> Unit
) {
    val strings = LocalAppStrings.current
    val lang = LocalAppLanguage.current
    val isDone = currentCount >= item.repeat
    val cardColor = if (isDone) {
        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.42f)
    } else {
        MaterialTheme.colorScheme.surface
    }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = cardColor),
        border = BorderStroke(
            width = if (isDone) 1.5.dp else 1.dp,
            color = if (isDone) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onTapCount)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Render Arabic content — honoring Noor Quran settings if item contains Qur'an
            AzkarArabicContent(item = item, settings = settings, lang = lang)

            if (settings.showTransliteration && item.transliteration.isNotBlank() && lang == AppLanguage.ENGLISH) {
                Spacer(Modifier.height(10.dp))
                Text(
                    text = item.transliteration,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            if (settings.showTranslationInAzkar && item.translation.isNotBlank() && lang == AppLanguage.ENGLISH) {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = item.translation,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            val source = item.localizedSource(lang)
            if (source.isNotBlank()) {
                Spacer(Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)
                ) {
                    Text(
                        text = "${strings.sourceLabel}: $source",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            LinearProgressIndicator(
                progress = { (currentCount.toFloat() / item.repeat.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .clip(RoundedCornerShape(3.dp))
            )

            Spacer(Modifier.height(10.dp))

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalArrangement = Arrangement.spacedBy(8.dp),
                itemVerticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onToggleFavorite) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = strings.favoritesTitle,
                            tint = if (isFavorite) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = onShare) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = strings.shareHadith,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = if (isDone) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primaryContainer
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (isDone) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = strings.completedBadge,
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                        }
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                            Text(
                                text = "$currentCount / ${item.repeat}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (isDone) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AzkarArabicContent(
    item: AzkarItem,
    settings: UserSettings,
    lang: AppLanguage
) {
    val arabicFont = arabicFontFamily(settings.arabicFontType)
    val arabicWeight = if (settings.arabicFontBold) FontWeight.Bold else FontWeight.Normal

    if (item.quranPassages.isNotEmpty()) {
        // Check if there is an intro line before the first ﴿
        val openIdx = item.arabic.indexOf('﴿')
        val intro = if (openIdx > 0) item.arabic.substring(0, openIdx).trim() else ""
        if (intro.isNotEmpty()) {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Text(
                    text = intro,
                    fontFamily = arabicFont,
                    fontSize = settings.arabicFontSizeSp.sp,
                    lineHeight = (settings.arabicFontSizeSp * 1.65f).sp,
                    fontWeight = arabicWeight,
                    color = MaterialTheme.colorScheme.onSurface,
                    style = MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Rtl),
                    modifier = Modifier.fillMaxWidth()
                )
            }
            Spacer(Modifier.height(10.dp))
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            item.quranPassages.forEach { passage ->
                MushafFramedQuranCard(
                    text = passage.uthmanicText,
                    tajweedSpans = passage.tajweedSpans,
                    label = if (lang == AppLanguage.ARABIC) passage.labelAr else passage.labelEn,
                    settings = settings
                )
            }
        }
        return
    }

    if (item.hasQuran) {
        val segments = TajweedRenderer.splitAzkarSegments(item.arabic)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            segments.forEach { seg ->
                when (seg) {
                    is AzkarTextSegment.Plain -> {
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                            Text(
                                text = seg.text,
                                fontFamily = arabicFont,
                                fontSize = settings.arabicFontSizeSp.sp,
                                lineHeight = (settings.arabicFontSizeSp * 1.65f).sp,
                                fontWeight = arabicWeight,
                                color = MaterialTheme.colorScheme.onSurface,
                                style = MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Rtl),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                    is AzkarTextSegment.Quran -> {
                        MushafFramedQuranCard(
                            text = seg.text,
                            tajweedSpans = "",
                            label = null,
                            settings = settings
                        )
                    }
                }
            }
        }
        return
    }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Text(
            text = item.arabic,
            fontFamily = arabicFont,
            fontSize = settings.arabicFontSizeSp.sp,
            lineHeight = (settings.arabicFontSizeSp * 1.65f).sp,
            fontWeight = arabicWeight,
            color = MaterialTheme.colorScheme.onSurface,
            style = MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Rtl),
            modifier = Modifier.fillMaxWidth()
        )
    }
}
