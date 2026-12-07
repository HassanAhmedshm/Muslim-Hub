@file:OptIn(ExperimentalLayoutApi::class)

package com.muslimhub.app.ui.hadith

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import com.muslimhub.app.ui.icons.AppIcons
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.muslimhub.app.core.AppContainer
import com.muslimhub.app.core.theme.LocalAppLanguage
import com.muslimhub.app.core.theme.LocalAppStrings
import com.muslimhub.app.data.model.AppLanguage
import com.muslimhub.app.data.model.HadithItem
import com.muslimhub.app.data.model.UserSettings
import com.muslimhub.app.ui.components.ResponsiveScreenContainer
import com.muslimhub.app.ui.components.adaptiveHorizontalMarginDp

@Composable
fun HadithListScreen(
    container: AppContainer,
    settings: UserSettings,
    onOpenHadith: (String) -> Unit
) {
    val vm: HadithViewModel = viewModel(factory = HadithViewModel.Factory(container))
    val categories by vm.categories.collectAsStateWithLifecycle()
    val sourceTab by vm.sourceTab.collectAsStateWithLifecycle()
    val selectedCategoryId by vm.selectedCategoryId.collectAsStateWithLifecycle()
    val query by vm.searchQuery.collectAsStateWithLifecycle()
    val onlineEntries by vm.onlineEntries.collectAsStateWithLifecycle()
    val onlineLoading by vm.onlineLoading.collectAsStateWithLifecycle()
    val onlineError by vm.onlineError.collectAsStateWithLifecycle()
    val bookmarkIds by vm.bookmarkIds.collectAsStateWithLifecycle()
    val bookmarkedOnlineMap by vm.bookmarkedOnlineMap.collectAsStateWithLifecycle()

    val strings = LocalAppStrings.current
    val lang = LocalAppLanguage.current
    val hMargin = adaptiveHorizontalMarginDp()

    val offlineList = vm.filteredOffline()
    val bookmarksList = vm.bookmarkedList(bookmarkIds, bookmarkedOnlineMap)

    LaunchedEffect(lang) {
        if (sourceTab == HadithSourceTab.ONLINE) {
            vm.loadOnline(lang, reset = true)
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            ResponsiveScreenContainer {
                Text(
                    text = strings.hadithLibraryTitle,
                    style = MaterialTheme.typography.headlineMedium
                )
                Spacer(Modifier.height(10.dp))

                OutlinedTextField(
                    value = query,
                    onValueChange = { vm.updateQuery(it) },
                    placeholder = { Text(strings.hadithSearchHint) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    trailingIcon = {
                        if (query.isNotBlank()) {
                            IconButton(onClick = {
                                vm.updateQuery("")
                                if (sourceTab == HadithSourceTab.ONLINE) {
                                    vm.loadOnline(lang, reset = true)
                                }
                            }) {
                                Icon(Icons.Default.Close, contentDescription = null)
                            }
                        }
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = {
                        if (sourceTab == HadithSourceTab.ONLINE) {
                            vm.loadOnline(lang, reset = true)
                        }
                    }),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(10.dp))

                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    val tabs = listOf(
                        HadithSourceTab.OFFLINE to strings.offlineTab,
                        HadithSourceTab.ONLINE to strings.onlineTab,
                        HadithSourceTab.BOOKMARKS to strings.bookmarksTab
                    )
                    tabs.forEachIndexed { idx, (tab, label) ->
                        SegmentedButton(
                            selected = sourceTab == tab,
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
        }

        // Categories chip strip
        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = hMargin),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (sourceTab != HadithSourceTab.ONLINE) {
                    item {
                        FilterChip(
                            selected = selectedCategoryId == "ALL",
                            onClick = { vm.selectCategory("ALL", lang) },
                            label = { Text(strings.allCategories) }
                        )
                    }
                }
                items(categories, key = { it.id }) { cat ->
                    FilterChip(
                        selected = selectedCategoryId == cat.id,
                        onClick = { vm.selectCategory(cat.id, lang) },
                        label = { Text(cat.localizedTitle(lang)) }
                    )
                }
            }
        }

        when (sourceTab) {
            HadithSourceTab.OFFLINE -> {
                if (offlineList.isEmpty()) {
                    item { EmptyHadithMessage(strings.noHadithsFound) }
                } else {
                    items(offlineList, key = { it.id }) { item ->
                        ResponsiveScreenContainer {
                            HadithSummaryCard(
                                item = item,
                                isBookmarked = item.id in bookmarkIds,
                                onOpen = { onOpenHadith(item.id) },
                                onToggleBookmark = { vm.toggleBookmark(item) }
                            )
                        }
                    }
                }
            }

            HadithSourceTab.BOOKMARKS -> {
                if (bookmarksList.isEmpty()) {
                    item { EmptyHadithMessage(strings.noBookmarksYet) }
                } else {
                    items(bookmarksList, key = { it.id }) { item ->
                        ResponsiveScreenContainer {
                            HadithSummaryCard(
                                item = item,
                                isBookmarked = true,
                                onOpen = { onOpenHadith(item.id) },
                                onToggleBookmark = { vm.toggleBookmark(item) }
                            )
                        }
                    }
                }
            }

            HadithSourceTab.ONLINE -> {
                if (onlineError && onlineEntries.isEmpty()) {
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
                                    Text(strings.onlineErrorMsg, style = MaterialTheme.typography.bodyMedium)
                                    Spacer(Modifier.height(12.dp))
                                    Button(onClick = { vm.loadOnline(lang, reset = true) }) {
                                        Text(strings.retry)
                                    }
                                }
                            }
                        }
                    }
                } else {
                    items(onlineEntries, key = { "online_${it.id}" }) { entry ->
                        ResponsiveScreenContainer {
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable { onOpenHadith(entry.id) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = AppIcons.Cloud,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = entry.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            text = strings.readExplanation,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }
                        }
                    }
                    if (onlineLoading) {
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
                    } else if (vm.canLoadMoreOnline) {
                        item {
                            ResponsiveScreenContainer {
                                OutlinedButton(
                                    onClick = { vm.loadOnline(lang, reset = false) },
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
        }
    }
}

@Composable
private fun EmptyHadithMessage(msg: String) {
    ResponsiveScreenContainer {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 40.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = msg,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun HadithSummaryCard(
    item: HadithItem,
    isBookmarked: Boolean,
    onOpen: () -> Unit,
    onToggleBookmark: () -> Unit
) {
    val lang = LocalAppLanguage.current
    val strings = LocalAppStrings.current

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
                    text = item.localizedTitle(lang),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onToggleBookmark) {
                    Icon(
                        imageVector = if (isBookmarked) AppIcons.Bookmark else AppIcons.BookmarkBorder,
                        contentDescription = strings.bookmarksTab,
                        tint = if (isBookmarked) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(Modifier.height(6.dp))

            val snippet = if (lang == AppLanguage.ARABIC) {
                item.arabicText
            } else {
                item.englishTranslation
            }
            Text(
                text = snippet,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(Modifier.height(10.dp))

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalArrangement = Arrangement.spacedBy(6.dp),
                itemVerticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (item.localizedGrade(lang).isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                text = item.localizedGrade(lang),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                    if (item.localizedAttribution(lang).isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Text(
                                text = item.localizedAttribution(lang),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
                Text(
                    text = "${strings.readExplanation} →",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}
