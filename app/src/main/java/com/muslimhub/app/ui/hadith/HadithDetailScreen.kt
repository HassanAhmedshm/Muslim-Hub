@file:OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)

package com.muslimhub.app.ui.hadith

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Share
import com.muslimhub.app.ui.icons.AppIcons
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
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
import com.muslimhub.app.core.theme.LocalAppLanguage
import com.muslimhub.app.core.theme.LocalAppStrings
import com.muslimhub.app.core.theme.arabicFontFamily
import com.muslimhub.app.data.model.AppLanguage
import com.muslimhub.app.data.model.HadithItem
import com.muslimhub.app.data.model.UserSettings
import com.muslimhub.app.ui.components.QuickTypographySheet
import com.muslimhub.app.ui.components.ResponsiveScreenContainer
import kotlinx.coroutines.launch

private enum class ExplanationLangMode {
    ENGLISH,
    ARABIC,
    BOTH
}

@Composable
fun HadithDetailScreen(
    container: AppContainer,
    settings: UserSettings,
    hadithId: String,
    onBack: () -> Unit
) {
    val vm: HadithViewModel = viewModel(factory = HadithViewModel.Factory(container))
    val bookmarkIds by vm.bookmarkIds.collectAsStateWithLifecycle()

    val strings = LocalAppStrings.current
    val lang = LocalAppLanguage.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var loadedHadith by remember { mutableStateOf<HadithItem?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var loadError by remember { mutableStateOf(false) }
    var reloadNonce by remember { mutableIntStateOf(0) }
    var showFontSheet by remember { mutableStateOf(false) }
    var expMode by remember(lang) {
        mutableStateOf(
            if (lang == AppLanguage.ARABIC) ExplanationLangMode.ARABIC else ExplanationLangMode.ENGLISH
        )
    }

    LaunchedEffect(hadithId, reloadNonce) {
        isLoading = true
        loadError = false
        val res = container.hadithRepository.getHadithById(hadithId)
        res.onSuccess {
            loadedHadith = it
        }.onFailure {
            loadError = true
        }
        isLoading = false
    }

    val hadith = loadedHadith
    val isBookmarked = hadith != null && hadith.id in bookmarkIds

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = hadith?.localizedTitle(lang) ?: strings.hadithLibraryTitle,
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
                    if (hadith != null) {
                        IconButton(onClick = { scope.launch { container.hadithRepository.toggleBookmark(hadith) } }) {
                            Icon(
                                imageVector = if (isBookmarked) AppIcons.Bookmark else AppIcons.BookmarkBorder,
                                contentDescription = strings.bookmarksTab,
                                tint = if (isBookmarked) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurface
                            )
                        }
                        IconButton(onClick = {
                            val shareText = buildString {
                                append(hadith.arabicText).append("\n\n")
                                append(hadith.englishTranslation).append("\n\n")
                                append(strings.explanationHeader).append(":\n")
                                append(if (lang == AppLanguage.ARABIC) hadith.explanationAr else hadith.explanationEn)
                                if (hadith.localizedAttribution(lang).isNotBlank()) {
                                    append("\n\n— ").append(hadith.localizedAttribution(lang))
                                }
                                append("\n").append(strings.hadeethEncAttribution)
                            }
                            context.startActivity(
                                Intent.createChooser(
                                    Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_TEXT, shareText)
                                    },
                                    strings.shareHadith
                                )
                            )
                        }) {
                            Icon(Icons.Default.Share, contentDescription = strings.shareHadith)
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when {
                isLoading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }

                loadError || hadith == null -> {
                    ResponsiveScreenContainer {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 48.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(strings.onlineErrorMsg, style = MaterialTheme.typography.bodyLarge)
                            Spacer(Modifier.height(12.dp))
                            Button(onClick = { reloadNonce++ }) {
                                Text(strings.retry)
                            }
                        }
                    }
                }

                else -> {
                    val arabicFont = arabicFontFamily(settings.arabicFontType)
                    val arabicWeight = if (settings.arabicFontBold) FontWeight.Bold else FontWeight.Normal

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(vertical = 12.dp)
                    ) {
                        ResponsiveScreenContainer {
                            // Grade & Source Badges
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                if (hadith.localizedGrade(lang).isNotBlank()) {
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = MaterialTheme.colorScheme.primaryContainer
                                    ) {
                                        Text(
                                            text = "${strings.gradeLabel}: ${hadith.localizedGrade(lang)}",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                        )
                                    }
                                }
                                if (hadith.localizedAttribution(lang).isNotBlank()) {
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = MaterialTheme.colorScheme.secondaryContainer
                                    ) {
                                        Text(
                                            text = hadith.localizedAttribution(lang),
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                        )
                                    }
                                }
                            }

                            Spacer(Modifier.height(14.dp))

                            // Arabic Matn Card
                            Card(
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(18.dp)) {
                                    Text(
                                        text = strings.arabicTextHeader,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(Modifier.height(8.dp))
                                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                        Text(
                                            text = hadith.arabicText,
                                            fontFamily = arabicFont,
                                            fontSize = settings.arabicFontSizeSp.sp,
                                            lineHeight = (settings.arabicFontSizeSp * 1.65f).sp,
                                            fontWeight = arabicWeight,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            style = MaterialTheme.typography.bodyLarge.copy(
                                                textDirection = TextDirection.Rtl
                                            ),
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                }
                            }

                            Spacer(Modifier.height(12.dp))

                            // English Translation Card
                            Card(
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(18.dp)) {
                                    Text(
                                        text = strings.translationHeader,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(Modifier.height(8.dp))
                                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                        Text(
                                            text = hadith.englishTranslation,
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }

                            Spacer(Modifier.height(12.dp))

                            // Explanation (Sharh) Card with EN / AR / Both switcher
                            Card(
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f)
                                ),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(18.dp)) {
                                    Text(
                                        text = strings.explanationHeader,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(Modifier.height(8.dp))
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        FilterChip(
                                            selected = expMode == ExplanationLangMode.ENGLISH,
                                            onClick = { expMode = ExplanationLangMode.ENGLISH },
                                            label = { Text(strings.explanationLangEn) }
                                        )
                                        FilterChip(
                                            selected = expMode == ExplanationLangMode.ARABIC,
                                            onClick = { expMode = ExplanationLangMode.ARABIC },
                                            label = { Text(strings.explanationLangAr) }
                                        )
                                        FilterChip(
                                            selected = expMode == ExplanationLangMode.BOTH,
                                            onClick = { expMode = ExplanationLangMode.BOTH },
                                            label = { Text(strings.explanationLangBoth) }
                                        )
                                    }
                                    Spacer(Modifier.height(10.dp))

                                    if (expMode == ExplanationLangMode.ENGLISH || expMode == ExplanationLangMode.BOTH) {
                                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                            Text(
                                                text = hadith.explanationEn,
                                                style = MaterialTheme.typography.bodyLarge,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    }
                                    if (expMode == ExplanationLangMode.BOTH && hadith.explanationAr.isNotBlank()) {
                                        Spacer(Modifier.height(12.dp))
                                    }
                                    if ((expMode == ExplanationLangMode.ARABIC || expMode == ExplanationLangMode.BOTH) &&
                                        hadith.explanationAr.isNotBlank()
                                    ) {
                                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                            Text(
                                                text = hadith.explanationAr,
                                                style = MaterialTheme.typography.bodyLarge.copy(
                                                    textDirection = TextDirection.Rtl
                                                ),
                                                color = MaterialTheme.colorScheme.onSurface,
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                        }
                                    }
                                }
                            }

                            val benefits = when (expMode) {
                                ExplanationLangMode.ARABIC -> hadith.benefitsAr.ifEmpty { hadith.benefitsEn }
                                else -> hadith.benefitsEn.ifEmpty { hadith.benefitsAr }
                            }
                            if (benefits.isNotEmpty()) {
                                Spacer(Modifier.height(12.dp))
                                Card(
                                    shape = RoundedCornerShape(20.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(18.dp)) {
                                        Text(
                                            text = strings.benefitsHeader,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.secondary
                                        )
                                        Spacer(Modifier.height(8.dp))
                                        benefits.forEachIndexed { idx, b ->
                                            Text(
                                                text = "${idx + 1}. $b",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                modifier = Modifier.padding(vertical = 4.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            if (hadith.referenceAr.isNotBlank()) {
                                Spacer(Modifier.height(12.dp))
                                Card(
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Text(
                                            text = strings.referenceHeader,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Spacer(Modifier.height(6.dp))
                                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                            Text(
                                                text = hadith.referenceAr,
                                                style = MaterialTheme.typography.bodySmall.copy(textDirection = TextDirection.Rtl),
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(Modifier.height(12.dp))
                            Text(
                                text = strings.hadeethEncAttribution,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 4.dp)
                            )

                            Spacer(Modifier.height(20.dp))
                        }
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
            includeQuranControls = false,
            onDismiss = { showFontSheet = false }
        )
    }
}
