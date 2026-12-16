@file:OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)

package com.muslimhub.app.ui.library

import android.content.Intent
import android.net.Uri
import android.widget.Toast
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.muslimhub.app.core.AppContainer
import com.muslimhub.app.core.theme.LocalAppLanguage
import com.muslimhub.app.core.theme.LocalAppStrings
import com.muslimhub.app.data.model.IslamHouseAttachment
import com.muslimhub.app.data.model.IslamHouseItem
import com.muslimhub.app.data.model.UserSettings
import com.muslimhub.app.ui.components.ResponsiveScreenContainer
import com.muslimhub.app.ui.icons.AppIcons

@Composable
fun IslamicLibraryScreen(
    container: AppContainer,
    settings: UserSettings,
    onBack: () -> Unit
) {
    val vm: IslamicLibraryViewModel = viewModel(factory = IslamicLibraryViewModel.Factory(container))
    val selectedTab by vm.selectedTab.collectAsStateWithLifecycle()
    val items by vm.items.collectAsStateWithLifecycle()
    val loading by vm.loading.collectAsStateWithLifecycle()
    val error by vm.error.collectAsStateWithLifecycle()
    val showingOfflineCache by vm.showingOfflineCache.collectAsStateWithLifecycle()
    val bookmarkedItems by vm.bookmarkedItems.collectAsStateWithLifecycle()
    val selectedItem by vm.selectedItem.collectAsStateWithLifecycle()
    val loadingDetail by vm.loadingDetail.collectAsStateWithLifecycle()

    val strings = LocalAppStrings.current
    val lang = LocalAppLanguage.current
    val context = LocalContext.current

    LaunchedEffect(lang) {
        if (selectedTab != LibraryTab.SAVED) {
            vm.load(lang, reset = true)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = strings.islamicLibraryTitle,
                        style = MaterialTheme.typography.titleLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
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
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                ResponsiveScreenContainer {
                    val tabs = listOf(
                        LibraryTab.BOOKS to strings.libraryTabBooks,
                        LibraryTab.ARTICLES to strings.libraryTabArticles,
                        LibraryTab.AUDIOS to strings.libraryTabAudios,
                        LibraryTab.SAVED to strings.libraryTabSaved
                    )
                    val screenWidthDp = LocalConfiguration.current.screenWidthDp
                    val effectiveScale = settings.uiFontScale * LocalDensity.current.fontScale
                    if (screenWidthDp < 540 && effectiveScale >= 1.25f) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            tabs.forEach { (tab, label) ->
                                FilterChip(
                                    selected = selectedTab == tab,
                                    onClick = { vm.selectTab(tab, lang) },
                                    label = { Text(label) }
                                )
                            }
                        }
                    } else {
                        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                            tabs.forEachIndexed { idx, (tab, label) ->
                                SegmentedButton(
                                    selected = selectedTab == tab,
                                    onClick = { vm.selectTab(tab, lang) },
                                    shape = SegmentedButtonDefaults.itemShape(index = idx, count = tabs.size),
                                    label = {
                                        Text(
                                            text = label,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            style = MaterialTheme.typography.labelMedium
                                        )
                                    }
                                )
                            }
                        }
                    }

                    if (showingOfflineCache && selectedTab != LibraryTab.SAVED) {
                        Spacer(Modifier.height(8.dp))
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = strings.libraryOfflineCachedBanner,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }

            if (selectedTab == LibraryTab.SAVED) {
                val savedList = bookmarkedItems.values.toList()
                if (savedList.isEmpty()) {
                    item {
                        ResponsiveScreenContainer {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 40.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = strings.libraryNoSavedYet,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                } else {
                    items(savedList, key = { "saved_${it.id}" }) { item ->
                        ResponsiveScreenContainer {
                            IslamHouseItemCard(
                                item = item,
                                isBookmarked = true,
                                onOpen = { vm.openItemDetail(item, lang) },
                                onToggleBookmark = { vm.toggleBookmark(item) }
                            )
                        }
                    }
                }
            } else {
                if (error && items.isEmpty()) {
                    item {
                        ResponsiveScreenContainer {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(20.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(strings.libraryErrorMsg, style = MaterialTheme.typography.bodyMedium)
                                    Spacer(Modifier.height(12.dp))
                                    Button(onClick = { vm.load(lang, reset = true) }) {
                                        Text(strings.retry)
                                    }
                                }
                            }
                        }
                    }
                } else if (!loading && items.isEmpty()) {
                    item {
                        ResponsiveScreenContainer {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 40.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = strings.libraryEmptyList,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                } else {
                    items(items, key = { "ih_${it.id}" }) { item ->
                        ResponsiveScreenContainer {
                            IslamHouseItemCard(
                                item = item,
                                isBookmarked = item.id in bookmarkedItems,
                                onOpen = { vm.openItemDetail(item, lang) },
                                onToggleBookmark = { vm.toggleBookmark(item) }
                            )
                        }
                    }
                    if (loading) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator()
                            }
                        }
                    } else if (vm.canLoadMore) {
                        item {
                            ResponsiveScreenContainer {
                                OutlinedButton(
                                    onClick = { vm.load(lang, reset = false) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                ) {
                                    Text(strings.loadMore)
                                }
                            }
                        }
                    }
                }
            }

            item {
                ResponsiveScreenContainer {
                    Text(
                        text = strings.islamHouseAttribution,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp, bottom = 16.dp)
                    )
                }
            }
        }
    }

    selectedItem?.let { item ->
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        val isBookmarked = item.id in bookmarkedItems
        ModalBottomSheet(
            onDismissRequest = { vm.dismissItemDetail() },
            sheetState = sheetState
        ) {
            IslamHouseDetailSheet(
                item = item,
                isBookmarked = isBookmarked,
                isLoadingDetail = loadingDetail,
                onToggleBookmark = { vm.toggleBookmark(item) },
                onShare = {
                    val pageUrl = item.webPageUrl(lang.code)
                    val firstUrl = item.attachments.firstOrNull { !it.url.isNullOrBlank() }?.url
                    val shareText = buildString {
                        append(item.title)
                        val author = item.authorNames()
                        if (author.isNotBlank()) append("\n— ").append(author)
                        val translator = item.translatorNames()
                        if (translator.isNotBlank()) append("\n").append(strings.libraryTranslatorLabel).append(": ").append(translator)
                        item.effectiveDescription()?.let { desc ->
                            append("\n\n").append(desc)
                        }
                        append("\n\n").append(pageUrl)
                        if (!firstUrl.isNullOrBlank() && firstUrl != pageUrl) {
                            append("\n").append(firstUrl)
                        }
                        append("\n\n").append(strings.islamHouseAttribution)
                    }
                    context.startActivity(
                        Intent.createChooser(
                            Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, shareText)
                            },
                            strings.libraryShareItem
                        )
                    )
                },
                onOpenAttachment = { attachment ->
                    val url = attachment.url?.trim().orEmpty()
                    if (url.isNotEmpty()) {
                        val opened = runCatching {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                        }.isSuccess
                        if (!opened) {
                            Toast.makeText(context, strings.libraryNoViewerApp, Toast.LENGTH_SHORT).show()
                        }
                    }
                },
                onOpenSourcePage = {
                    val pageUrl = item.webPageUrl(lang.code)
                    val opened = runCatching {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(pageUrl)))
                    }.isSuccess
                    if (!opened) {
                        Toast.makeText(context, strings.libraryNoViewerApp, Toast.LENGTH_SHORT).show()
                    }
                }
            )
        }
    }
}

@Composable
private fun IslamHouseItemCard(
    item: IslamHouseItem,
    isBookmarked: Boolean,
    onOpen: () -> Unit,
    onToggleBookmark: () -> Unit
) {
    val strings = LocalAppStrings.current
    val author = item.authorNames().ifBlank { item.publisherNames() }
    val desc = item.effectiveDescription()

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onOpen)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onToggleBookmark) {
                    Icon(
                        imageVector = if (isBookmarked) AppIcons.Bookmark else AppIcons.BookmarkBorder,
                        contentDescription = strings.libraryTabSaved,
                        tint = if (isBookmarked) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (author.isNotBlank()) {
                Text(
                    text = author,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(4.dp))
            }

            if (!desc.isNullOrBlank()) {
                Text(
                    text = desc,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(8.dp))
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                item.attachments.take(3).forEach { att ->
                    val ext = att.extensionType?.trim().orEmpty()
                    val size = att.size?.trim().orEmpty()
                    val badge = listOf(ext, size).filter { it.isNotBlank() }.joinToString(" · ")
                    if (badge.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                text = badge,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun IslamHouseDetailSheet(
    item: IslamHouseItem,
    isBookmarked: Boolean,
    isLoadingDetail: Boolean,
    onToggleBookmark: () -> Unit,
    onShare: () -> Unit,
    onOpenAttachment: (IslamHouseAttachment) -> Unit,
    onOpenSourcePage: () -> Unit
) {
    val strings = LocalAppStrings.current
    val authors = item.authorNames()
    val translators = item.translatorNames()
    val publishers = item.publisherNames()
    val desc = item.effectiveDescription()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(bottom = 28.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = item.title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )
            Row {
                IconButton(onClick = onToggleBookmark) {
                    Icon(
                        imageVector = if (isBookmarked) AppIcons.Bookmark else AppIcons.BookmarkBorder,
                        contentDescription = strings.libraryTabSaved,
                        tint = if (isBookmarked) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurface
                    )
                }
                IconButton(onClick = onShare) {
                    Icon(Icons.Default.Share, contentDescription = strings.libraryShareItem)
                }
            }
        }

        if (authors.isNotBlank()) {
            Spacer(Modifier.height(6.dp))
            Text(
                text = "${strings.libraryAuthorLabel}: $authors",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }
        if (translators.isNotBlank()) {
            Spacer(Modifier.height(2.dp))
            Text(
                text = "${strings.libraryTranslatorLabel}: $translators",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.secondary
            )
        }
        if (publishers.isNotBlank()) {
            Spacer(Modifier.height(2.dp))
            Text(
                text = "${strings.libraryPublisherLabel}: $publishers",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        if (!desc.isNullOrBlank()) {
            Spacer(Modifier.height(12.dp))
            Text(
                text = desc,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        if (isLoadingDetail) {
            Spacer(Modifier.height(16.dp))
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(modifier = Modifier.size(28.dp))
            }
        }

        if (item.attachments.isNotEmpty()) {
            Spacer(Modifier.height(16.dp))
            HorizontalDivider()
            Spacer(Modifier.height(12.dp))
            Text(
                text = strings.libraryAttachmentsHeader,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.height(8.dp))

            item.attachments.forEach { att ->
                val ext = att.extensionType?.trim().orEmpty()
                val size = att.size?.trim().orEmpty()
                val meta = listOf(ext, size).filter { it.isNotBlank() }.joinToString(" · ")
                val label = att.description?.trim()?.takeIf(String::isNotEmpty) ?: item.title
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.bodyMedium,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (meta.isNotBlank()) {
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = meta,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                        Spacer(Modifier.width(10.dp))
                        FilledTonalButton(
                            onClick = { onOpenAttachment(att) },
                            enabled = !att.url.isNullOrBlank()
                        ) {
                            Icon(
                                imageVector = if (ext.equals("MP3", ignoreCase = true) || ext.equals("M4A", ignoreCase = true)) {
                                    Icons.Default.PlayArrow
                                } else {
                                    AppIcons.MenuBook
                                },
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(strings.libraryOpenAttachment)
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(14.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = strings.islamHouseAttribution,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            TextButton(onClick = onOpenSourcePage) {
                Text(
                    text = strings.libraryOpenOnIslamHouse,
                    style = MaterialTheme.typography.labelMedium
                )
            }
        }
    }
}
