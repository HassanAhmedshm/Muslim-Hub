@file:OptIn(ExperimentalMaterial3Api::class)

package com.muslimhub.app.ui.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.muslimhub.app.core.AppContainer
import com.muslimhub.app.core.theme.LocalAppLanguage
import com.muslimhub.app.core.theme.LocalAppStrings
import com.muslimhub.app.data.model.AdhanOption
import com.muslimhub.app.data.model.AppLanguage
import com.muslimhub.app.data.model.UserSettings
import com.muslimhub.app.data.repository.AdhanCatalog
import com.muslimhub.app.service.AdhanDownloadManager
import com.muslimhub.app.service.AdhanDownloadState
import com.muslimhub.app.service.AdhanPreviewPlayer
import com.muslimhub.app.ui.components.ResponsiveScreenContainer
import com.muslimhub.app.ui.icons.AppIcons
import kotlinx.coroutines.launch

private enum class AdhanFilter {
    ALL, REGULAR, FAJR, HARAMAIN, EGYPTIAN, DOWNLOADED
}

@Composable
fun AdhanLibraryScreen(
    container: AppContainer,
    settings: UserSettings,
    onBack: () -> Unit
) {
    val vm: SettingsViewModel = viewModel(factory = SettingsViewModel.Factory(container))
    val context = LocalContext.current
    val strings = LocalAppStrings.current
    val lang = LocalAppLanguage.current
    val scope = rememberCoroutineScope()

    val previewPlayer = remember(context) { AdhanPreviewPlayer(context) }
    val playingId by previewPlayer.playingId.collectAsStateWithLifecycle()
    val loadingId by previewPlayer.loadingId.collectAsStateWithLifecycle()
    val downloadStates by AdhanDownloadManager.states.collectAsStateWithLifecycle()

    var selectedFilter by remember { mutableStateOf(AdhanFilter.ALL) }
    var storageTick by remember { mutableIntStateOf(0) }
    var catalogList by remember { mutableStateOf(AdhanCatalog.getAll(context)) }

    LaunchedEffect(Unit) {
        if (AdhanCatalog.refreshRemoteCatalog(context)) {
            catalogList = AdhanCatalog.getAll(context)
        }
    }

    DisposableEffect(previewPlayer) {
        onDispose { previewPlayer.stop() }
    }

    val filteredList = remember(catalogList, selectedFilter, storageTick) {
        when (selectedFilter) {
            AdhanFilter.ALL -> catalogList
            AdhanFilter.REGULAR -> catalogList.filter { !it.isFajrSpecial }
            AdhanFilter.FAJR -> catalogList.filter { it.isFajrSpecial }
            AdhanFilter.HARAMAIN -> catalogList.filter {
                it.category == "MAKKI" || it.category == "MADANI" ||
                    it.id == "fajr_makkah" || it.id == "fajr_madinah"
            }
            AdhanFilter.EGYPTIAN -> catalogList.filter {
                it.category == "EGYPTIAN" ||
                    it.id in setOf("fajr_abdulbasit", "fajr_toubar", "fajr_cairo")
            }
            AdhanFilter.DOWNLOADED -> catalogList.filter { AdhanCatalog.isDownloaded(context, it) }
        }
    }

    fun selectOrDownload(adhan: AdhanOption) {
        if (AdhanCatalog.isDownloaded(context, adhan)) {
            if (adhan.isFajrSpecial) vm.setSelectedFajrAdhan(adhan.id)
            else vm.setSelectedAdhan(adhan.id)
        } else {
            scope.launch {
                val ok = AdhanDownloadManager.download(context, adhan)
                storageTick++
                if (ok) {
                    if (adhan.isFajrSpecial) vm.setSelectedFajrAdhan(adhan.id)
                    else vm.setSelectedAdhan(adhan.id)
                }
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(strings.adhanLibraryTitle) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val filters = listOf(
                    AdhanFilter.ALL to strings.adhanFilterAll,
                    AdhanFilter.FAJR to strings.adhanFilterFajr,
                    AdhanFilter.HARAMAIN to strings.adhanFilterMakkiMadani,
                    AdhanFilter.EGYPTIAN to strings.adhanFilterEgyptian,
                    AdhanFilter.REGULAR to strings.adhanFilterRegular,
                    AdhanFilter.DOWNLOADED to strings.adhanFilterDownloaded
                )
                filters.forEach { (filter, label) ->
                    FilterChip(
                        selected = selectedFilter == filter,
                        onClick = { selectedFilter = filter },
                        label = { Text(label) }
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filteredList, key = { it.id }) { adhan ->
                    val isSelected = if (adhan.isFajrSpecial) {
                        settings.selectedFajrAdhanId == adhan.id
                    } else {
                        settings.selectedAdhanId == adhan.id
                    }
                    val isPlaying = playingId == adhan.id
                    val isLoadingPreview = loadingId == adhan.id
                    val isBundled = AdhanCatalog.isBundled(adhan)
                    val isDownloaded = remember(adhan.id, storageTick) {
                        AdhanCatalog.isDownloaded(context, adhan)
                    }
                    val dlState = downloadStates[adhan.id] ?: AdhanDownloadState.Idle

                    ResponsiveScreenContainer {
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSelected) {
                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                                } else {
                                    MaterialTheme.colorScheme.surface
                                }
                            ),
                            border = BorderStroke(
                                width = if (isSelected) 1.5.dp else 1.dp,
                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .clickable { selectOrDownload(adhan) }
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(
                                        selected = isSelected,
                                        onClick = { selectOrDownload(adhan) }
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = if (lang == AppLanguage.ARABIC) adhan.nameAr else adhan.nameEn,
                                            style = MaterialTheme.typography.titleSmall
                                        )
                                        Text(
                                            text = if (lang == AppLanguage.ARABIC) adhan.muezzinAr else adhan.muezzinEn,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            text = if (lang == AppLanguage.ARABIC) adhan.locationAr else adhan.locationEn,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Spacer(Modifier.height(6.dp))
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            val sizeLabel = if (adhan.sizeBytes > 0L) {
                                                "${(adhan.sizeBytes / 1024L).coerceAtLeast(1L)} KB"
                                            } else ""
                                            val statusBadge = when {
                                                isBundled -> strings.adhanBundledBadge
                                                isDownloaded -> strings.adhanDownloadedBadge
                                                else -> sizeLabel
                                            }
                                            if (statusBadge.isNotEmpty()) {
                                                BadgePill(
                                                    text = if (!isBundled && !isDownloaded) statusBadge else "$statusBadge · $sizeLabel".trimEnd(' ', '·'),
                                                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            if (isSelected) {
                                                BadgePill(
                                                    text = if (adhan.isFajrSpecial) strings.adhanActiveFajrBadge else strings.adhanActiveRegularBadge,
                                                    containerColor = MaterialTheme.colorScheme.primary,
                                                    contentColor = MaterialTheme.colorScheme.onPrimary
                                                )
                                            }
                                        }
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    Column(
                                        horizontalAlignment = Alignment.End,
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        FilledTonalButton(onClick = { previewPlayer.togglePreview(adhan) }) {
                                            if (isLoadingPreview) {
                                                CircularProgressIndicator(
                                                    modifier = Modifier.size(16.dp),
                                                    strokeWidth = 2.dp
                                                )
                                            } else {
                                                Icon(
                                                    imageVector = if (isPlaying) AppIcons.Stop else Icons.Default.PlayArrow,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                            Spacer(Modifier.width(4.dp))
                                            Text(if (isPlaying || isLoadingPreview) strings.previewStop else strings.previewPlay)
                                        }
                                        if (!isDownloaded && dlState !is AdhanDownloadState.Downloading) {
                                            OutlinedButton(
                                                onClick = {
                                                    scope.launch {
                                                        AdhanDownloadManager.download(context, adhan)
                                                        storageTick++
                                                    }
                                                }
                                            ) {
                                                Text(strings.adhanDownload)
                                            }
                                        } else if (isDownloaded && !isBundled) {
                                            IconButton(
                                                onClick = {
                                                    AdhanDownloadManager.delete(context, adhan)
                                                    storageTick++
                                                    if (isSelected) {
                                                        if (adhan.isFajrSpecial) vm.setSelectedFajrAdhan("fajr_makkah")
                                                        else vm.setSelectedAdhan("makkah")
                                                    }
                                                }
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Delete,
                                                    contentDescription = strings.adhanDeleteDownloaded,
                                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }
                                }

                                if (dlState is AdhanDownloadState.Downloading) {
                                    Spacer(Modifier.height(8.dp))
                                    val progress = dlState.progress
                                    if (progress != null) {
                                        LinearProgressIndicator(
                                            progress = { progress },
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    } else {
                                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                                    }
                                } else if (dlState is AdhanDownloadState.Error) {
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        text = dlState.message,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.error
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

@Composable
private fun BadgePill(
    text: String,
    containerColor: androidx.compose.ui.graphics.Color,
    contentColor: androidx.compose.ui.graphics.Color
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = containerColor,
        contentColor = contentColor
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}
