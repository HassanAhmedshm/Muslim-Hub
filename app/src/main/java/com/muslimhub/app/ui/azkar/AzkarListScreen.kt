@file:OptIn(ExperimentalLayoutApi::class)

package com.muslimhub.app.ui.azkar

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.muslimhub.app.core.AppContainer
import com.muslimhub.app.core.theme.LocalAppLanguage
import com.muslimhub.app.core.theme.LocalAppStrings
import com.muslimhub.app.core.theme.LocalUserSettings
import com.muslimhub.app.data.model.AzkarCategory
import com.muslimhub.app.data.model.AzkarGroup
import com.muslimhub.app.data.model.UserSettings
import com.muslimhub.app.ui.components.ResponsiveScreenContainer
import com.muslimhub.app.ui.components.adaptiveHorizontalMarginDp

@Composable
fun AzkarListScreen(
    container: AppContainer,
    settings: UserSettings,
    onOpenCategory: (Int) -> Unit,
    onOpenFavorites: () -> Unit
) {
    val vm: AzkarViewModel = viewModel(factory = AzkarViewModel.Factory(container))
    val categories by vm.categories.collectAsStateWithLifecycle()
    val query by vm.searchQuery.collectAsStateWithLifecycle()
    val selectedGroup by vm.selectedGroup.collectAsStateWithLifecycle()
    val favIds by vm.favoriteIds.collectAsStateWithLifecycle()
    val progress by vm.dailyProgress.collectAsStateWithLifecycle()

    val strings = LocalAppStrings.current
    val lang = LocalAppLanguage.current
    val hMargin = adaptiveHorizontalMarginDp()

    val filtered = vm.filteredCategories()
    val featured = categories.filter { it.featured && it.id in setOf(27, 25, 28, 1, 15, 26) }
    val duaCategories = categories.filter { it.azkarGroup() == AzkarGroup.DUA }
    val duaCount = duaCategories.sumOf { it.items.size }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(vertical = 12.dp)
    ) {
        item {
            ResponsiveScreenContainer {
                Text(
                    text = strings.azkarTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(Modifier.height(10.dp))

                OutlinedTextField(
                    value = query,
                    onValueChange = { vm.updateQuery(it) },
                    placeholder = { Text(strings.azkarSearchHint) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    trailingIcon = {
                        if (query.isNotBlank()) {
                            IconButton(onClick = { vm.updateQuery("") }) {
                                Icon(Icons.Default.Close, contentDescription = null)
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(12.dp))
            }
        }

        // Curated du'a collection: Qur'an & authentic Sunnah, organised by occasion
        if (query.isBlank() && selectedGroup != AzkarGroup.DUA && duaCategories.isNotEmpty()) {
            item {
                ResponsiveScreenContainer {
                    DuaCollectionCard(
                        title = strings.duaCollectionTitle,
                        subtitle = strings.duaCollectionSubtitle(duaCount, duaCategories.size),
                        badge = strings.duaBadge,
                        onClick = { vm.selectGroup(AzkarGroup.DUA) }
                    )
                    Spacer(Modifier.height(14.dp))
                }
            }
        }

        // Daily Essentials Featured Cards + Favorites Card (when not actively filtering/searching)
        if (query.isBlank() && selectedGroup == AzkarGroup.ALL) {
            item {
                ResponsiveScreenContainer {
                    Text(
                        text = strings.dailyEssentials,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.height(8.dp))

                    val screenWidthDp = LocalConfiguration.current.screenWidthDp
                    val effectiveScale = settings.uiFontScale * LocalDensity.current.fontScale
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        maxItemsInEachRow = if (screenWidthDp < 520 && effectiveScale >= 1.45f) 1 else 2
                    ) {
                        // Favorites shortcut card
                        FeaturedChapterCard(
                            title = strings.favoritesTitle,
                            subtitle = strings.itemsCountFormat(favIds.size),
                            isCompleted = false,
                            isFavoriteCard = true,
                            onClick = onOpenFavorites,
                            modifier = Modifier.weight(1f)
                        )
                        featured.forEach { cat ->
                            val doneItems = cat.items.count { (progress[it.id] ?: 0) >= it.repeat }
                            FeaturedChapterCard(
                                title = cat.localizedTitle(lang),
                                subtitle = strings.itemsCountFormat(cat.items.size),
                                isCompleted = cat.items.isNotEmpty() && doneItems == cat.items.size,
                                isFavoriteCard = false,
                                onClick = { onOpenCategory(cat.id) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                }
            }
        }

        // Group Filter Chips
        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = hMargin),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(AzkarGroup.entries) { group ->
                    FilterChip(
                        selected = selectedGroup == group,
                        onClick = { vm.selectGroup(group) },
                        label = { Text(group.localizedTitle(lang)) }
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
        }

        item {
            ResponsiveScreenContainer {
                Text(
                    text = if (selectedGroup == AzkarGroup.DUA) {
                        strings.duaOccasionsHeader(filtered.size)
                    } else {
                        "${strings.allChapters} (${filtered.size})"
                    },
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(8.dp))
            }
        }

        if (filtered.isEmpty()) {
            item {
                ResponsiveScreenContainer {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = strings.noAzkarMatch,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(filtered, key = { it.id }) { cat ->
                ResponsiveScreenContainer {
                    AzkarChapterRow(
                        category = cat,
                        langTitle = cat.localizedTitle(lang),
                        doneCount = cat.items.count { (progress[it.id] ?: 0) >= it.repeat },
                        hasQuranPassage = cat.items.any { it.hasQuran },
                        isDua = cat.azkarGroup() == AzkarGroup.DUA,
                        tradition = cat.tradition,
                        onClick = { onOpenCategory(cat.id) }
                    )
                    Spacer(Modifier.height(8.dp))
                }
            }
        }
    }
}

@Composable
private fun FeaturedChapterCard(
    title: String,
    subtitle: String,
    isCompleted: Boolean,
    isFavoriteCard: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isFavoriteCard) {
                MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)
            } else {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.48f)
            }
        ),
        modifier = modifier
            .heightIn(min = 76.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                if (isFavoriteCard) {
                    Spacer(Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.Default.Favorite,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(16.dp)
                    )
                } else if (isCompleted) {
                    Spacer(Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun AzkarChapterRow(
    category: AzkarCategory,
    langTitle: String,
    doneCount: Int,
    hasQuranPassage: Boolean,
    isDua: Boolean,
    tradition: String,
    onClick: () -> Unit
) {
    val strings = LocalAppStrings.current
    val settings = LocalUserSettings.current
    val badgeSize = (38f * settings.uiFontScale.coerceIn(1f, 1.5f)).dp
    val total = category.items.size
    val completed = total > 0 && doneCount >= total

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = if (completed) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(badgeSize)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    if (completed) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = strings.completedBadge,
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    } else if (isDua) {
                        Text(
                            text = "د",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontSize = (14f * settings.uiFontScale.coerceIn(1f, 1.4f)).sp
                            ),
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            maxLines = 1
                        )
                    } else {
                        Text(
                            text = "${category.id}",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontSize = (12f * settings.uiFontScale.coerceIn(1f, 1.4f)).sp
                            ),
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            maxLines = 1
                        )
                    }
                }
            }

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = langTitle,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(3.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = strings.itemsCountFormat(total),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (doneCount > 0 && !completed) {
                        Text(
                            text = "• $doneCount/$total",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    val traditionBadge = when (tradition) {
                        "QURAN" -> strings.quranVerseBadge
                        "SUNNAH" -> strings.sunnahBadge
                        else -> null
                    }
                    if (traditionBadge != null || hasQuranPassage) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer
                        ) {
                            Text(
                                text = traditionBadge ?: strings.quranVerseBadge,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
