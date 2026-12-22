@file:OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)

package com.muslimhub.app.ui.settings

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PlayArrow
import com.muslimhub.app.ui.icons.AppIcons
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.muslimhub.app.alarm.DhikrReminderScheduler
import com.muslimhub.app.alarm.LocationHelper
import com.muslimhub.app.alarm.PrayerAlarmScheduler
import com.muslimhub.app.core.AppContainer
import com.muslimhub.app.core.theme.LocalAppLanguage
import com.muslimhub.app.core.theme.LocalAppStrings
import com.muslimhub.app.core.theme.LocalIsDarkTheme
import com.muslimhub.app.core.theme.arabicFontFamily
import com.muslimhub.app.data.model.AppLanguage
import com.muslimhub.app.data.model.ArabicFontType
import com.muslimhub.app.data.model.CalcMethodOption
import com.muslimhub.app.data.model.ControlStyle
import com.muslimhub.app.data.model.DhikrFrequency
import com.muslimhub.app.data.model.FontBounds
import com.muslimhub.app.data.model.HighLatitudeOption
import com.muslimhub.app.data.model.MadhabOption
import com.muslimhub.app.data.model.PrayerType
import com.muslimhub.app.data.model.QuranFontType
import com.muslimhub.app.data.model.ThemeMode
import com.muslimhub.app.data.model.UserSettings
import com.muslimhub.app.data.repository.AdhanCatalog
import com.muslimhub.app.service.NotificationHelper
import com.muslimhub.app.ui.components.FontStepperRow
import com.muslimhub.app.ui.components.MushafFramedQuranCard
import com.muslimhub.app.ui.components.ResponsiveScreenContainer
import com.muslimhub.app.ui.components.TajweedLegendGrid
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(
    container: AppContainer,
    settings: UserSettings,
    focusAdhanSection: Boolean = false,
    onBack: () -> Unit,
    onOpenRegularAdhanLibrary: () -> Unit,
    onOpenFajrAdhanLibrary: () -> Unit,
    onOpenCityPicker: () -> Unit
) {
    val vm: SettingsViewModel = viewModel(factory = SettingsViewModel.Factory(container))
    val isDetectingGps by vm.isDetectingGps.collectAsStateWithLifecycle()

    val context = LocalContext.current
    val strings = LocalAppStrings.current
    val lang = LocalAppLanguage.current
    val isDark = LocalIsDarkTheme.current

    val scrollState = rememberScrollState()
    val scope = rememberCoroutineScope()
    val adhanSectionRequester = remember { BringIntoViewRequester() }
    var libraryCacheBytes by remember { mutableLongStateOf(0L) }
    LaunchedEffect(Unit) {
        libraryCacheBytes = container.hadithRepository.offlineHadithCacheBytes() +
            container.islamHouseRepository.cacheBytes()
    }
    LaunchedEffect(focusAdhanSection) {
        if (focusAdhanSection) {
            withFrameNanos { }
            withFrameNanos { }
            runCatching { adhanSectionRequester.bringIntoView() }
        }
    }

    var showMethodDialog by remember { mutableStateOf(false) }
    var showMadhabDialog by remember { mutableStateOf(false) }
    var showHighLatDialog by remember { mutableStateOf(false) }
    var showOffsetsDialog by remember { mutableStateOf(false) }
    var showQuietHoursDialog by remember { mutableStateOf(false) }

    val showGpsToast: (SettingsViewModel.GpsStatus) -> Unit = { status ->
        val msg = when (status) {
            SettingsViewModel.GpsStatus.SUCCESS -> strings.gpsSuccessToast
            SettingsViewModel.GpsStatus.DISABLED -> strings.gpsDisabledError
            SettingsViewModel.GpsStatus.FAILED -> strings.gpsFailedError
        }
        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
    }

    val notifPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) {}
    val locPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        if (grants.values.any { it }) vm.detectGps(context, showGpsToast)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(strings.settingsTitle) },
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
                .verticalScroll(scrollState)
                .padding(vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            ResponsiveScreenContainer {
                // 1. Language & Appearance
                SettingsSectionCard(title = strings.sectionLanguageAppearance) {
                    Text(strings.appLanguageLabel, style = MaterialTheme.typography.titleSmall)
                    Spacer(Modifier.height(6.dp))
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        SegmentedButton(
                            selected = settings.language == AppLanguage.ENGLISH,
                            onClick = { vm.setLanguage(context, AppLanguage.ENGLISH) },
                            shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                            label = { Text(strings.englishOption) }
                        )
                        SegmentedButton(
                            selected = settings.language == AppLanguage.ARABIC,
                            onClick = { vm.setLanguage(context, AppLanguage.ARABIC) },
                            shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                            label = { Text(strings.arabicOption) }
                        )
                    }

                    Spacer(Modifier.height(14.dp))
                    Text(strings.themeModeLabel, style = MaterialTheme.typography.titleSmall)
                    Spacer(Modifier.height(6.dp))
                    val modes = listOf(
                        ThemeMode.SYSTEM to strings.themeSystem,
                        ThemeMode.LIGHT to strings.themeLight,
                        ThemeMode.DARK to strings.themeDark
                    )
                    val screenWidthDp = LocalConfiguration.current.screenWidthDp
                    val effectiveScale = settings.uiFontScale * LocalDensity.current.fontScale
                    if (screenWidthDp < 520 && effectiveScale >= 1.35f) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            modes.forEach { (mode, label) ->
                                FilterChip(
                                    selected = settings.themeMode == mode,
                                    onClick = { vm.setThemeMode(mode) },
                                    label = { Text(label) }
                                )
                            }
                        }
                    } else {
                        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                            modes.forEachIndexed { idx, (mode, label) ->
                                SegmentedButton(
                                    selected = settings.themeMode == mode,
                                    onClick = { vm.setThemeMode(mode) },
                                    shape = SegmentedButtonDefaults.itemShape(index = idx, count = modes.size),
                                    label = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))

                // 2. Fonts & Accessibility (Size, Bold, Font Types, Noor Control Style)
                SettingsSectionCard(title = strings.sectionTypographyAccessibility) {
                    // Live general Arabic preview
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = strings.fontPreviewLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(Modifier.height(4.dp))
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                Text(
                                    text = "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ، سُبْحَانَ اللَّهِ الْعَظِيمِ",
                                    fontFamily = arabicFontFamily(settings.arabicFontType),
                                    fontSize = settings.arabicFontSizeSp.sp,
                                    lineHeight = (settings.arabicFontSizeSp * 1.6f).sp,
                                    fontWeight = if (settings.arabicFontBold) FontWeight.Bold else FontWeight.Normal,
                                    style = MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Rtl),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    FontStepperRow(
                        title = strings.arabicFontSizeLabel,
                        valueText = "${settings.arabicFontSizeSp} sp",
                        canDecrease = settings.arabicFontSizeSp > FontBounds.MIN_ARABIC_FONT_SP,
                        canIncrease = settings.arabicFontSizeSp < FontBounds.MAX_ARABIC_FONT_SP,
                        onDecrease = { vm.setArabicFontSizeSp(FontBounds.stepArabicFontSize(settings.arabicFontSizeSp, increase = false)) },
                        onIncrease = { vm.setArabicFontSizeSp(FontBounds.stepArabicFontSize(settings.arabicFontSizeSp, increase = true)) }
                    )

                    Spacer(Modifier.height(8.dp))
                    SettingsSwitchRow(
                        title = strings.arabicBoldLabel,
                        checked = settings.arabicFontBold,
                        onCheckedChange = { vm.setArabicFontBold(it) }
                    )

                    Spacer(Modifier.height(8.dp))
                    Text(strings.arabicFontTypeLabel, style = MaterialTheme.typography.titleSmall)
                    Spacer(Modifier.height(6.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ArabicFontType.entries.forEach { font ->
                            FilterChip(
                                selected = settings.arabicFontType == font,
                                onClick = { vm.setArabicFontType(font) },
                                label = { Text(font.localizedTitle(lang)) }
                            )
                        }
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))

                    val uiPercent = FontBounds.uiFontScalePercent(settings.uiFontScale)
                    FontStepperRow(
                        title = strings.uiFontSizeLabel,
                        valueText = "$uiPercent%",
                        canDecrease = uiPercent > 85,
                        canIncrease = uiPercent < 200,
                        onDecrease = { vm.setUiFontScale(FontBounds.stepUiFontScale(settings.uiFontScale, increase = false)) },
                        onIncrease = { vm.setUiFontScale(FontBounds.stepUiFontScale(settings.uiFontScale, increase = true)) }
                    )

                    Spacer(Modifier.height(8.dp))
                    SettingsSwitchRow(
                        title = strings.uiBoldLabel,
                        checked = settings.uiFontBold,
                        onCheckedChange = { vm.setUiFontBold(it) }
                    )

                    Spacer(Modifier.height(6.dp))
                    Text(strings.controlStyleLabel, style = MaterialTheme.typography.titleSmall)
                    Spacer(Modifier.height(6.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ControlStyle.entries.forEach { cs ->
                            FilterChip(
                                selected = settings.controlStyle == cs,
                                onClick = { vm.setControlStyle(cs) },
                                label = { Text(if (lang == AppLanguage.ARABIC) cs.titleAr else cs.titleEn) }
                            )
                        }
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                    SettingsSwitchRow(
                        title = strings.showTransliterationLabel,
                        checked = settings.showTransliteration,
                        onCheckedChange = { vm.setShowTransliteration(it) }
                    )
                    SettingsSwitchRow(
                        title = strings.showTranslationInAzkarLabel,
                        checked = settings.showTranslationInAzkar,
                        onCheckedChange = { vm.setShowTranslationInAzkar(it) }
                    )
                }

                Spacer(Modifier.height(14.dp))

                // 3. Dedicated Quran Verses in Azkhar (Noor: Minimalist Quran Settings)
                SettingsSectionCard(title = strings.sectionQuranInAzkar) {
                    SettingsSwitchRow(
                        title = strings.useCustomQuranSettingsLabel,
                        subtitle = strings.useCustomQuranSettingsSub,
                        checked = settings.useCustomQuranSettingsInAzkar,
                        onCheckedChange = { vm.setUseCustomQuranSettingsInAzkar(it) }
                    )

                    if (settings.useCustomQuranSettingsInAzkar) {
                        Spacer(Modifier.height(10.dp))
                        // Authentic Noor Live Tajweed Preview
                        MushafFramedQuranCard(
                            text = "بِسۡمِ ٱللَّهِ ٱلرَّحۡمَٰنِ ٱلرَّحِيمِ ﴿١﴾ إِنَّآ أَنزَلۡنَٰهُ فِي لَيۡلَةِ ٱلۡقَدۡرِ",
                            tajweedSpans = "7:8:s;15:16:s;16:17:s;17:20:t;24:25:n;28:29:s;29:30:s;30:33:t;35:36:2;46:50:4;51:53:g;54:56:n;66:67:s;69:70:q",
                            label = strings.fontPreviewLabel,
                            settings = settings
                        )

                        Spacer(Modifier.height(12.dp))
                        FontStepperRow(
                            title = strings.quranFontSizeLabel,
                            valueText = "${settings.quranFontSizeSp} sp",
                            canDecrease = settings.quranFontSizeSp > FontBounds.MIN_QURAN_FONT_SP,
                            canIncrease = settings.quranFontSizeSp < FontBounds.MAX_QURAN_FONT_SP,
                            onDecrease = { vm.setQuranFontSizeSp(FontBounds.stepQuranFontSize(settings.quranFontSizeSp, increase = false)) },
                            onIncrease = { vm.setQuranFontSizeSp(FontBounds.stepQuranFontSize(settings.quranFontSizeSp, increase = true)) }
                        )

                        Spacer(Modifier.height(10.dp))
                        Text(strings.quranFontTypeLabel, style = MaterialTheme.typography.titleSmall)
                        Spacer(Modifier.height(6.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            QuranFontType.entries.forEach { qFont ->
                                FilterChip(
                                    selected = settings.quranFontType == qFont,
                                    onClick = { vm.setQuranFontType(qFont) },
                                    label = { Text(qFont.localizedTitle(lang)) }
                                )
                            }
                        }

                        Spacer(Modifier.height(8.dp))
                        SettingsSwitchRow(
                            title = strings.quranBoldLabel,
                            checked = settings.quranFontBold,
                            onCheckedChange = { vm.setQuranFontBold(it) }
                        )
                        SettingsSwitchRow(
                            title = strings.quranTajweedColoredLabel,
                            subtitle = strings.quranTajweedColoredSub,
                            checked = settings.quranTajweedColored,
                            onCheckedChange = { vm.setQuranTajweedColored(it) }
                        )
                        if (settings.quranTajweedColored) {
                            Spacer(Modifier.height(6.dp))
                            TajweedLegendGrid(isDarkSurface = isDark && !settings.lightQuranCardsInDarkMode)
                            Spacer(Modifier.height(8.dp))
                        }
                        SettingsSwitchRow(
                            title = strings.mushafFrameLabel,
                            subtitle = strings.mushafFrameSub,
                            checked = settings.showMushafFrame,
                            onCheckedChange = { vm.setShowMushafFrame(it) }
                        )
                        if (isDark) {
                            SettingsSwitchRow(
                                title = strings.lightQuranCardsLabel,
                                subtitle = strings.lightQuranCardsSub,
                                checked = settings.lightQuranCardsInDarkMode,
                                onCheckedChange = { vm.setLightQuranCardsInDarkMode(it) }
                            )
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))

                // 4. Location & Prayer Calculation
                SettingsSectionCard(title = strings.sectionLocationPrayer) {
                    Text(
                        text = "${strings.currentLocationLabel}: ${settings.fullLocationDisplayName(lang)}",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                if (LocationHelper.hasLocationPermission(context)) {
                                    vm.detectGps(context, showGpsToast)
                                } else {
                                    locPermLauncher.launch(
                                        arrayOf(
                                            Manifest.permission.ACCESS_FINE_LOCATION,
                                            Manifest.permission.ACCESS_COARSE_LOCATION
                                        )
                                    )
                                }
                            },
                            enabled = !isDetectingGps,
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            if (isDetectingGps) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp,
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                            } else {
                                Icon(AppIcons.GpsFixed, contentDescription = null, modifier = Modifier.size(16.dp))
                            }
                            Spacer(Modifier.width(6.dp))
                            Text(strings.detectGpsButton)
                        }
                        OutlinedButton(
                            onClick = onOpenCityPicker,
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Icon(AppIcons.LocationCity, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(strings.pickCityButton)
                        }
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))

                    SettingsNavRow(
                        title = strings.calcMethodLabel,
                        value = if (lang == AppLanguage.ARABIC) settings.calcMethod.titleAr else settings.calcMethod.titleEn,
                        onClick = { showMethodDialog = true }
                    )
                    SettingsNavRow(
                        title = strings.asrMadhabLabel,
                        value = if (lang == AppLanguage.ARABIC) settings.madhab.titleAr else settings.madhab.titleEn,
                        onClick = { showMadhabDialog = true }
                    )
                    SettingsNavRow(
                        title = strings.highLatLabel,
                        value = if (lang == AppLanguage.ARABIC) settings.highLatitude.titleAr else settings.highLatitude.titleEn,
                        onClick = { showHighLatDialog = true }
                    )
                    SettingsNavRow(
                        title = strings.manualAdjustmentsLabel,
                        value = strings.manualAdjustmentsSubtitle,
                        onClick = { showOffsetsDialog = true }
                    )
                }

                Spacer(Modifier.height(14.dp))

                // 5. Prayer Reminders & Adhan
                SettingsSectionCard(
                    title = strings.sectionPrayerRemindersAdhan,
                    modifier = Modifier.bringIntoViewRequester(adhanSectionRequester)
                ) {
                    SettingsSwitchRow(
                        title = strings.prayerRemindersMaster,
                        subtitle = strings.prayerRemindersSubtitle,
                        checked = settings.prayerRemindersEnabled,
                        onCheckedChange = { vm.setPrayerRemindersEnabled(context, it) }
                    )

                    if (settings.prayerRemindersEnabled) {
                        Spacer(Modifier.height(6.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf(
                                PrayerType.FAJR,
                                PrayerType.DHUHR,
                                PrayerType.ASR,
                                PrayerType.MAGHRIB,
                                PrayerType.ISHA
                            ).forEach { p ->
                                FilterChip(
                                    selected = settings.isPrayerEnabled(p),
                                    onClick = {
                                        vm.setSinglePrayerReminder(context, p, !settings.isPrayerEnabled(p))
                                    },
                                    label = { Text(p.localizedName(lang)) }
                                )
                            }
                        }

                        Spacer(Modifier.height(10.dp))
                        Text(strings.prePrayerReminderLabel, style = MaterialTheme.typography.titleSmall)
                        Spacer(Modifier.height(6.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf(0, 5, 10, 15).forEach { mins ->
                                FilterChip(
                                    selected = settings.prePrayerMinutes == mins,
                                    onClick = { vm.setPrePrayerMinutes(context, mins) },
                                    label = {
                                        Text(
                                            if (mins == 0) strings.prePrayerOff
                                            else strings.prePrayerMinFormat(mins)
                                        )
                                    }
                                )
                            }
                        }

                        HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))

                        SettingsSwitchRow(
                            title = strings.enableAdhanAudio,
                            subtitle = strings.enableAdhanAudioSub,
                            checked = settings.adhanEnabled,
                            onCheckedChange = { vm.setAdhanEnabled(it) }
                        )
                        SettingsSwitchRow(
                            title = strings.useFajrAdhanLabel,
                            subtitle = strings.useFajrAdhanSub,
                            checked = settings.adhanEnabled && settings.useFajrAdhan,
                            enabled = settings.adhanEnabled,
                            onCheckedChange = { vm.setUseFajrAdhan(it) }
                        )

                        val selectedAdhan = AdhanCatalog.findById(context, settings.selectedAdhanId)
                        SettingsNavRow(
                            title = strings.normalAdhanTitle,
                            value = "${strings.selectedAdhanPrefix}: ${if (lang == AppLanguage.ARABIC) selectedAdhan.nameAr else selectedAdhan.nameEn}",
                            leadingIcon = AppIcons.MusicNote,
                            onClick = onOpenRegularAdhanLibrary
                        )

                        val selectedFajrAdhan = AdhanCatalog.findById(context, settings.selectedFajrAdhanId)
                        SettingsNavRow(
                            title = strings.fajrAdhanTitle,
                            value = "${strings.selectedAdhanPrefix}: ${if (lang == AppLanguage.ARABIC) selectedFajrAdhan.nameAr else selectedFajrAdhan.nameEn}",
                            leadingIcon = AppIcons.MusicNote,
                            onClick = onOpenFajrAdhanLibrary
                        )

                        Spacer(Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = { PrayerAlarmScheduler.triggerTestPrayerReminder(context) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(strings.testPrayerReminder)
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))

                // 6. Dhikr Reminders
                SettingsSectionCard(title = strings.sectionDhikrReminders) {
                    SettingsSwitchRow(
                        title = strings.dhikrRemindersMaster,
                        subtitle = strings.dhikrRemindersSubtitle,
                        checked = settings.dhikrRemindersEnabled,
                        onCheckedChange = { vm.setDhikrRemindersEnabled(context, it) }
                    )

                    if (settings.dhikrRemindersEnabled) {
                        Spacer(Modifier.height(8.dp))
                        Text(strings.dhikrFrequencyLabel, style = MaterialTheme.typography.titleSmall)
                        Spacer(Modifier.height(6.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            DhikrFrequency.entries.forEach { freq ->
                                FilterChip(
                                    selected = settings.dhikrFrequency == freq,
                                    onClick = { vm.setDhikrFrequency(context, freq) },
                                    label = {
                                        Text(if (lang == AppLanguage.ARABIC) freq.titleAr else freq.titleEn)
                                    }
                                )
                            }
                        }

                        Spacer(Modifier.height(8.dp))
                        SettingsSwitchRow(
                            title = strings.quietHoursLabel,
                            subtitle = "${strings.quietHoursSubtitle} (${settings.quietStartHour}:00 – ${settings.quietEndHour}:00)",
                            checked = settings.quietHoursEnabled,
                            onCheckedChange = { vm.setQuietHoursEnabled(it) }
                        )
                        if (settings.quietHoursEnabled) {
                            val arrow = if (lang == AppLanguage.ARABIC) "←" else "→"
                            TextButton(onClick = { showQuietHoursDialog = true }) {
                                Text("${strings.quietFromLabel} ${settings.quietStartHour}:00  $arrow  ${strings.quietToLabel} ${settings.quietEndHour}:00")
                            }
                        }

                        Spacer(Modifier.height(6.dp))
                        OutlinedButton(
                            onClick = { DhikrReminderScheduler.sendImmediateTestDhikr(context) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                        ) {
                            Icon(AppIcons.NotificationsActive, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(strings.testDhikrReminder)
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))

                // 7. Permissions & Reliability
                SettingsSectionCard(title = strings.sectionPermissions) {
                    val notifOk = NotificationHelper.hasNotificationPermission(context)
                    val exactAlarmOk = PrayerAlarmScheduler.canScheduleExactAlarms(context)
                    val locationOk = LocationHelper.hasLocationPermission(context)

                    PermissionStatusRow(
                        label = strings.notifPermissionLabel,
                        granted = notifOk,
                        onGrant = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            }
                        }
                    )
                    PermissionStatusRow(
                        label = strings.exactAlarmPermissionLabel,
                        granted = exactAlarmOk,
                        onGrant = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                                context.startActivity(
                                    Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                                        data = Uri.parse("package:${context.packageName}")
                                    }
                                )
                            }
                        }
                    )
                    PermissionStatusRow(
                        label = strings.locationPermissionLabel,
                        granted = locationOk,
                        onGrant = {
                            locPermLauncher.launch(
                                arrayOf(
                                    Manifest.permission.ACCESS_FINE_LOCATION,
                                    Manifest.permission.ACCESS_COARSE_LOCATION
                                )
                            )
                        }
                    )
                }

                Spacer(Modifier.height(14.dp))

                // 8. Sources & Attribution + Offline Cache Management
                SettingsSectionCard(title = strings.sectionSourcesAttribution) {
                    AttributionRow(
                        title = "HadeethEnc.com",
                        description = strings.sourcesHadeethEncDesc
                    )
                    HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp))
                    AttributionRow(
                        title = "IslamHouse.com",
                        description = strings.sourcesIslamHouseDesc
                    )
                    HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp))
                    AttributionRow(
                        title = "KFGQPC",
                        description = strings.sourcesKfgqpcDesc
                    )
                    HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp))
                    AttributionRow(
                        title = "Batoul Apps (Adhan)",
                        description = strings.sourcesAdhanDesc
                    )

                    Spacer(Modifier.height(12.dp))
                    val cacheLabel = formatCacheSize(libraryCacheBytes, strings.libraryCacheEmpty)
                    OutlinedButton(
                        onClick = {
                            scope.launch {
                                container.hadithRepository.clearOfflineHadithCache()
                                container.islamHouseRepository.clearCache()
                                libraryCacheBytes = 0L
                                Toast.makeText(
                                    context,
                                    strings.libraryCacheClearedToast,
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        },
                        enabled = libraryCacheBytes > 0L,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(strings.clearLibraryCacheLabel)
                            Text(
                                text = strings.clearLibraryCacheSubFormat(cacheLabel),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Spacer(Modifier.height(24.dp))
            }
        }
    }

    if (showMethodDialog) {
        RadioOptionDialog(
            title = strings.calcMethodLabel,
            options = CalcMethodOption.entries,
            selected = settings.calcMethod,
            labelOf = { if (lang == AppLanguage.ARABIC) it.titleAr else it.titleEn },
            onSelect = {
                vm.setCalcMethod(context, it)
                showMethodDialog = false
            },
            onDismiss = { showMethodDialog = false }
        )
    }

    if (showMadhabDialog) {
        RadioOptionDialog(
            title = strings.asrMadhabLabel,
            options = MadhabOption.entries,
            selected = settings.madhab,
            labelOf = { if (lang == AppLanguage.ARABIC) it.titleAr else it.titleEn },
            onSelect = {
                vm.setMadhab(context, it)
                showMadhabDialog = false
            },
            onDismiss = { showMadhabDialog = false }
        )
    }

    if (showHighLatDialog) {
        RadioOptionDialog(
            title = strings.highLatLabel,
            options = HighLatitudeOption.entries,
            selected = settings.highLatitude,
            labelOf = { if (lang == AppLanguage.ARABIC) it.titleAr else it.titleEn },
            onSelect = {
                vm.setHighLatitude(context, it)
                showHighLatDialog = false
            },
            onDismiss = { showHighLatDialog = false }
        )
    }

    if (showOffsetsDialog) {
        var fajr by remember { mutableIntStateOf(settings.fajrOffset) }
        var dhuhr by remember { mutableIntStateOf(settings.dhuhrOffset) }
        var asr by remember { mutableIntStateOf(settings.asrOffset) }
        var maghrib by remember { mutableIntStateOf(settings.maghribOffset) }
        var isha by remember { mutableIntStateOf(settings.ishaOffset) }

        AlertDialog(
            onDismissRequest = { showOffsetsDialog = false },
            title = { Text(strings.manualAdjustmentsLabel) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OffsetRow(PrayerType.FAJR.localizedName(lang), fajr, strings.minutesUnit) { fajr = it }
                    OffsetRow(PrayerType.DHUHR.localizedName(lang), dhuhr, strings.minutesUnit) { dhuhr = it }
                    OffsetRow(PrayerType.ASR.localizedName(lang), asr, strings.minutesUnit) { asr = it }
                    OffsetRow(PrayerType.MAGHRIB.localizedName(lang), maghrib, strings.minutesUnit) { maghrib = it }
                    OffsetRow(PrayerType.ISHA.localizedName(lang), isha, strings.minutesUnit) { isha = it }
                }
            },
            confirmButton = {
                Button(onClick = {
                    vm.setPrayerOffsets(context, fajr, dhuhr, asr, maghrib, isha)
                    showOffsetsDialog = false
                }) {
                    Text(strings.save)
                }
            },
            dismissButton = {
                TextButton(onClick = { showOffsetsDialog = false }) {
                    Text(strings.cancel)
                }
            }
        )
    }

    if (showQuietHoursDialog) {
        var startH by remember { mutableIntStateOf(settings.quietStartHour) }
        var endH by remember { mutableIntStateOf(settings.quietEndHour) }
        AlertDialog(
            onDismissRequest = { showQuietHoursDialog = false },
            title = { Text(strings.quietHoursLabel) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OffsetRow(strings.quietFromLabel, startH, ":00", min = 0, max = 23) { startH = it }
                    OffsetRow(strings.quietToLabel, endH, ":00", min = 0, max = 23) { endH = it }
                }
            },
            confirmButton = {
                Button(onClick = {
                    vm.setQuietHoursRange(startH, endH)
                    showQuietHoursDialog = false
                }) { Text(strings.save) }
            },
            dismissButton = {
                TextButton(onClick = { showQuietHoursDialog = false }) { Text(strings.cancel) }
            }
        )
    }
}

@Composable
private fun SettingsSectionCard(
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.height(10.dp))
            content()
        }
    }
}

@Composable
private fun SettingsSwitchRow(
    title: String,
    subtitle: String? = null,
    checked: Boolean,
    enabled: Boolean = true,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(enabled = enabled) { onCheckedChange(!checked) }
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(
                title,
                style = MaterialTheme.typography.bodyLarge,
                color = if (enabled) MaterialTheme.colorScheme.onSurface
                else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f)
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = if (enabled) 1f else 0.7f)
                )
            }
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange, enabled = enabled)
    }
}

@Composable
private fun SettingsNavRow(
    title: String,
    value: String,
    leadingIcon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (leadingIcon != null) {
            Icon(leadingIcon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(10.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            Text(
                text = value,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun PermissionStatusRow(
    label: String,
    granted: Boolean,
    onGrant: () -> Unit
) {
    val strings = LocalAppStrings.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        if (granted) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Text(
                    text = strings.statusGranted,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        } else {
            OutlinedButton(onClick = onGrant) {
                Text(strings.grantAction)
            }
        }
    }
}

@Composable
private fun OffsetRow(
    label: String,
    value: Int,
    suffix: String,
    min: Int = -30,
    max: Int = 30,
    onChange: (Int) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedButton(onClick = { if (value > min) onChange(value - 1) }) { Text("-") }
            Text(
                text = if (min < 0 && value > 0) "+$value $suffix" else "$value $suffix",
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.padding(horizontal = 10.dp)
            )
            OutlinedButton(onClick = { if (value < max) onChange(value + 1) }) { Text("+") }
        }
    }
}

@Composable
private fun AttributionRow(
    title: String,
    description: String
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = description,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

private fun formatCacheSize(bytes: Long, emptyLabel: String): String {
    if (bytes <= 0L) return emptyLabel
    val kb = bytes / 1024.0
    return if (kb < 1024.0) {
        String.format(Locale.US, "%.0f KB", kb.coerceAtLeast(1.0))
    } else {
        String.format(Locale.US, "%.1f MB", kb / 1024.0)
    }
}

@Composable
private fun <T> RadioOptionDialog(
    title: String,
    options: List<T>,
    selected: T,
    labelOf: (T) -> String,
    onSelect: (T) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalAppStrings.current
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                options.forEach { option ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .clickable { onSelect(option) }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = option == selected, onClick = { onSelect(option) })
                        Spacer(Modifier.width(8.dp))
                        Text(labelOf(option), style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancel) }
        }
    )
}
