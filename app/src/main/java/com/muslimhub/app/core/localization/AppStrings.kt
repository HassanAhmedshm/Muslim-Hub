package com.muslimhub.app.core.localization

import com.muslimhub.app.data.model.AppLanguage

interface AppStrings {
    val appName: String
    val langToggleLabel: String
    // Bottom Navigation
    val navPrayer: String
    val navAzkhar: String
    val navHadith: String
    val navQiblah: String
    val navTasbih: String
    // Home Screen
    val nextPrayerLabel: String
    val remainingLabel: String
    val todayLabel: String
    val prayerScheduleTitle: String
    val setLocationTitle: String
    val setLocationBody: String
    val useGps: String
    val chooseCity: String
    val locatingMsg: String
    val gpsSuccessToast: String
    val gpsDisabledError: String
    val gpsFailedError: String
    val morningAzkarShortcut: String
    val eveningAzkarShortcut: String
    val dailyHadithTitle: String
    val readExplanation: String
    val quickTools: String
    val openQiblah: String
    val openTasbih: String
    val settingsTooltip: String
    val darkModeTooltip: String
    val adhanPlayingBanner: String
    val stopAdhan: String
    val reminderEnabledToast: String
    val reminderDisabledToast: String
    // Azkhar Screens
    val azkarTitle: String
    val azkarSearchHint: String
    val dailyEssentials: String
    val allChapters: String
    val favoritesTitle: String
    val noFavoritesYet: String
    val completedBadge: String
    val resetProgress: String
    val resetDone: String
    val transliterationLabel: String
    val translationLabel: String
    val repeatUnit: String
    val itemsCountFormat: (Int) -> String
    val progressFormat: (Int, Int) -> String
    val noAzkarMatch: String
    val fontDisplaySettings: String
    val quranVerseBadge: String
    val duaCollectionTitle: String
    val duaCollectionSubtitle: (Int, Int) -> String
    val duaOccasionsHeader: (Int) -> String
    val duaBadge: String
    val sunnahBadge: String
    // Hadith Screens
    val hadithLibraryTitle: String
    val hadithSearchHint: String
    val offlineTab: String
    val onlineTab: String
    val bookmarksTab: String
    val allCategories: String
    val loadMore: String
    val loadingOnline: String
    val onlineErrorMsg: String
    val retry: String
    val noBookmarksYet: String
    val noHadithsFound: String
    val arabicTextHeader: String
    val translationHeader: String
    val explanationHeader: String
    val explanationLangEn: String
    val explanationLangAr: String
    val explanationLangBoth: String
    val benefitsHeader: String
    val referenceHeader: String
    val gradeLabel: String
    val sourceLabel: String
    val shareHadith: String
    val bookmarkSaved: String
    val bookmarkRemoved: String
    val saveCategoryOffline: String
    val savedOfflineFormat: (Int) -> String
    val savingOfflineFormat: (Int, Int) -> String
    val offlineCachedBanner: String
    val hadeethEncAttribution: String
    val openIslamicLibraryTitle: String
    val openIslamicLibrarySubtitle: String
    // IslamHouse Islamic Library
    val islamicLibraryTitle: String
    val libraryTabBooks: String
    val libraryTabArticles: String
    val libraryTabAudios: String
    val libraryTabSaved: String
    val libraryLoadingMsg: String
    val libraryErrorMsg: String
    val libraryOfflineCachedBanner: String
    val libraryNoSavedYet: String
    val libraryEmptyList: String
    val libraryAttachmentsHeader: String
    val libraryOpenAttachment: String
    val libraryNoViewerApp: String
    val libraryAuthorLabel: String
    val libraryTranslatorLabel: String
    val libraryPublisherLabel: String
    val libraryOpenOnIslamHouse: String
    val libraryShareItem: String
    val islamHouseAttribution: String
    // Sources & Attribution + Cache in Settings
    val sectionSourcesAttribution: String
    val sourcesHadeethEncDesc: String
    val sourcesIslamHouseDesc: String
    val sourcesKfgqpcDesc: String
    val sourcesAdhanDesc: String
    val clearLibraryCacheLabel: String
    val clearLibraryCacheSubFormat: (String) -> String
    val libraryCacheClearedToast: String
    val libraryCacheEmpty: String
    // Qiblah Compass
    val qiblahTitle: String
    val qiblahBearingLabel: String
    val distanceToMakkahLabel: String
    val kmUnit: String
    val facingQiblah: String
    val turnLeft: String
    val turnRight: String
    val calibrateCompass: String
    val calibrateTitle: String
    val calibrateBody: String
    val gotIt: String
    val sensorAccuracyHigh: String
    val sensorAccuracyMedium: String
    val sensorAccuracyLow: String
    val noMagnetometerWarning: String
    val cardinalN: String
    val cardinalE: String
    val cardinalS: String
    val cardinalW: String
    // Tasbih Counter
    val tasbihTitle: String
    val tasbihFatimahLabel: String
    val randomDhikrModeLabel: String
    val tapToShuffleHint: String
    val addCustomDhikr: String
    val customArabicHint: String
    val customTranslitHint: String
    val customTranslationHint: String
    val customTargetHint: String
    val save: String
    val cancel: String
    val reset: String
    val undo: String
    val countResetSnackbar: String
    val targetLabel: String
    val unlimitedLabel: String
    val todayTotalLabel: String
    val lifetimeTotalLabel: String
    val tapToCount: String
    val hapticLabel: String
    val deleteCustomPreset: String
    // Settings & Typography / Noor Quran
    val settingsTitle: String
    val sectionLanguageAppearance: String
    val appLanguageLabel: String
    val englishOption: String
    val arabicOption: String
    val themeModeLabel: String
    val themeSystem: String
    val themeLight: String
    val themeDark: String
    val sectionTypographyAccessibility: String
    val arabicFontTypeLabel: String
    val arabicFontSizeLabel: String
    val arabicBoldLabel: String
    val uiFontSizeLabel: String
    val uiBoldLabel: String
    val controlStyleLabel: String
    val sectionQuranInAzkar: String
    val useCustomQuranSettingsLabel: String
    val useCustomQuranSettingsSub: String
    val quranFontTypeLabel: String
    val quranFontSizeLabel: String
    val quranBoldLabel: String
    val quranTajweedColoredLabel: String
    val quranTajweedColoredSub: String
    val tajweedLegendTitle: String
    val lightQuranCardsLabel: String
    val lightQuranCardsSub: String
    val mushafFrameLabel: String
    val mushafFrameSub: String
    val fontPreviewLabel: String
    val decreaseFontDesc: String
    val increaseFontDesc: String
    val showTransliterationLabel: String
    val showTranslationInAzkarLabel: String
    val sectionLocationPrayer: String
    val currentLocationLabel: String
    val detectGpsButton: String
    val pickCityButton: String
    val calcMethodLabel: String
    val asrMadhabLabel: String
    val highLatLabel: String
    val manualAdjustmentsLabel: String
    val manualAdjustmentsSubtitle: String
    val minutesUnit: String
    val sectionPrayerRemindersAdhan: String
    val prayerRemindersMaster: String
    val prayerRemindersSubtitle: String
    val prePrayerReminderLabel: String
    val prePrayerOff: String
    val prePrayerMinFormat: (Int) -> String
    val enableAdhanAudio: String
    val enableAdhanAudioSub: String
    val adhanSetupRequiredSub: String
    val adhanSettingsShortcut: String
    val adhanStatusOn: String
    val adhanStatusOff: String
    val useFajrAdhanLabel: String
    val useFajrAdhanSub: String
    val adhanLibraryTitle: String
    val normalAdhanTitle: String
    val fajrAdhanTitle: String
    val normalAdhanLibraryTitle: String
    val fajrAdhanLibraryTitle: String
    val adhanOfflineError: String
    val selectedAdhanPrefix: String
    val testPrayerReminder: String
    val sectionDhikrReminders: String
    val dhikrRemindersMaster: String
    val dhikrRemindersSubtitle: String
    val dhikrFrequencyLabel: String
    val quietHoursLabel: String
    val quietHoursSubtitle: String
    val quietFromLabel: String
    val quietToLabel: String
    val testDhikrReminder: String
    val sectionPermissions: String
    val notifPermissionLabel: String
    val exactAlarmPermissionLabel: String
    val locationPermissionLabel: String
    val statusGranted: String
    val statusNeeded: String
    val grantAction: String
    val previewPlay: String
    val previewStop: String
    val adhanFilterAll: String
    val adhanFilterRegular: String
    val adhanFilterFajr: String
    val adhanFilterMakkiMadani: String
    val adhanFilterEgyptian: String
    val adhanFilterDownloaded: String
    val adhanDownload: String
    val adhanDownloading: String
    val adhanDownloadedBadge: String
    val adhanBundledBadge: String
    val adhanActiveFajrBadge: String
    val adhanActiveRegularBadge: String
    val adhanDeleteDownloaded: String
    val cityPickerTitle: String
    val citySearchHint: String
    val customCoordinatesTitle: String
    val customCityNameHint: String
    val latitudeHint: String
    val longitudeHint: String
    val applyCoordinates: String
    // Notifications & Widgets
    val prayerNotifTitle: (String) -> String
    val prayerNotifBody: (String) -> String
    val prePrayerNotifTitle: (Int, String) -> String
    val prePrayerNotifBody: (String) -> String
    val dhikrNotifTitle: String
    val dhikrNotifAction: String
    val dhikrNotifRepeat: (Int) -> String
    val widgetNextPrefix: String
    val widgetHadithBadge: String
    val widgetDhikrBadge: String
}

object AppStringsProvider {
    private object EnglishStrings : AppStrings {
        override val appName = "Muslim Hub"
        override val langToggleLabel = "عربي"
        override val navPrayer = "Prayer"
        override val navAzkhar = "Azkhar"
        override val navHadith = "Hadith"
        override val navQiblah = "Qiblah"
        override val navTasbih = "Tasbih"
        override val nextPrayerLabel = "Next Prayer"
        override val remainingLabel = "Time remaining"
        override val todayLabel = "Today"
        override val prayerScheduleTitle = "Prayer Times"
        override val setLocationTitle = "Set your location"
        override val setLocationBody = "Detect GPS or pick your city for accurate local prayer times and Qiblah direction."
        override val useGps = "Use GPS"
        override val chooseCity = "Choose City"
        override val locatingMsg = "Detecting location..."
        override val gpsSuccessToast = "Location updated"
        override val gpsDisabledError = "Location services are turned off. Enable GPS or choose a city."
        override val gpsFailedError = "Could not detect GPS location. Please choose a city."
        override val morningAzkarShortcut = "Morning Azkhar"
        override val eveningAzkarShortcut = "Evening Azkhar"
        override val dailyHadithTitle = "Prophetic Hadith"
        override val readExplanation = "Read Explanation"
        override val quickTools = "Quick Worship Tools"
        override val openQiblah = "Qiblah Compass"
        override val openTasbih = "Tasbih Counter"
        override val settingsTooltip = "Settings"
        override val darkModeTooltip = "Toggle Dark Mode"
        override val adhanPlayingBanner = "Adhan is playing"
        override val stopAdhan = "Stop"
        override val reminderEnabledToast = "reminder enabled"
        override val reminderDisabledToast = "reminder muted"
        override val azkarTitle = "Hisn al-Muslim Azkhar"
        override val azkarSearchHint = "Search chapters or Arabic / English adhkar..."
        override val dailyEssentials = "Daily Essentials"
        override val allChapters = "All Chapters"
        override val favoritesTitle = "Favorites"
        override val noFavoritesYet = "Tap the heart on any dhikr to save it here."
        override val completedBadge = "Done"
        override val resetProgress = "Reset"
        override val resetDone = "Chapter counters reset"
        override val transliterationLabel = "Transliteration"
        override val translationLabel = "Translation"
        override val repeatUnit = "times"
        override val itemsCountFormat: (Int) -> String = { n -> "$n adhkar" }
        override val progressFormat: (Int, Int) -> String = { done, total -> "$done / $total completed" }
        override val noAzkarMatch = "No matching adhkar chapters found."
        override val fontDisplaySettings = "Font & Display"
        override val quranVerseBadge = "Qur'an"
        override val duaCollectionTitle = "Du'as from the Qur'an & Sunnah"
        override val duaCollectionSubtitle: (Int, Int) -> String = { duas, occasions -> "$duas du'as across $occasions occasions" }
        override val duaOccasionsHeader: (Int) -> String = { n -> "Supplications by occasion ($n)" }
        override val duaBadge = "Du'a"
        override val sunnahBadge = "Sunnah"
        override val hadithLibraryTitle = "Hadith Library"
        override val hadithSearchHint = "Search hadiths, topics, or narrators..."
        override val offlineTab = "Offline Library"
        override val onlineTab = "Explore Online"
        override val bookmarksTab = "Bookmarks"
        override val allCategories = "All"
        override val loadMore = "Load More"
        override val loadingOnline = "Loading authentic hadiths..."
        override val onlineErrorMsg = "Could not connect to HadeethEnc. Offline library remains fully available."
        override val retry = "Retry"
        override val noBookmarksYet = "Bookmark any hadith to keep it ready offline."
        override val noHadithsFound = "No hadiths matched your filter."
        override val arabicTextHeader = "Arabic Text"
        override val translationHeader = "English Translation"
        override val explanationHeader = "Explanation (Sharh)"
        override val explanationLangEn = "English"
        override val explanationLangAr = "العربية"
        override val explanationLangBoth = "Both"
        override val benefitsHeader = "Key Benefits & Lessons"
        override val referenceHeader = "Sources & Reference"
        override val gradeLabel = "Grade"
        override val sourceLabel = "Source"
        override val shareHadith = "Share"
        override val bookmarkSaved = "Saved to Bookmarks"
        override val bookmarkRemoved = "Removed from Bookmarks"
        override val saveCategoryOffline = "Save Offline"
        override val savedOfflineFormat: (Int) -> String = { n -> "Saved Offline ($n)" }
        override val savingOfflineFormat: (Int, Int) -> String = { cur, total -> "Saving ($cur/$total)…" }
        override val offlineCachedBanner = "Showing offline saved list from HadeethEnc"
        override val hadeethEncAttribution = "Source: HadeethEnc.com"
        override val openIslamicLibraryTitle = "Islamic Library"
        override val openIslamicLibrarySubtitle = "Books, articles & audio via IslamHouse.com"
        override val islamicLibraryTitle = "Islamic Library"
        override val libraryTabBooks = "Books"
        override val libraryTabArticles = "Articles"
        override val libraryTabAudios = "Audio"
        override val libraryTabSaved = "Saved"
        override val libraryLoadingMsg = "Loading from IslamHouse.com…"
        override val libraryErrorMsg = "Could not connect to IslamHouse.com. Check your connection or view saved items."
        override val libraryOfflineCachedBanner = "Offline mode — showing last saved list"
        override val libraryNoSavedYet = "Bookmark any book, article, or audio to keep it ready offline."
        override val libraryEmptyList = "No items available right now."
        override val libraryAttachmentsHeader = "Attachments & Downloads"
        override val libraryOpenAttachment = "Open"
        override val libraryNoViewerApp = "No app found to open this link."
        override val libraryAuthorLabel = "Author"
        override val libraryTranslatorLabel = "Translator"
        override val libraryPublisherLabel = "Publisher"
        override val libraryOpenOnIslamHouse = "Open on IslamHouse.com"
        override val libraryShareItem = "Share"
        override val islamHouseAttribution = "Source: IslamHouse.com"
        override val sectionSourcesAttribution = "Sources & Attribution"
        override val sourcesHadeethEncDesc = "Authentic Prophetic Hadith encyclopedia & bilingual explanations"
        override val sourcesIslamHouseDesc = "Bilingual Islamic books, articles & audio library"
        override val sourcesKfgqpcDesc = "Uthmanic Hafs Qur'an script (King Fahd Glorious Qur'an Printing Complex)"
        override val sourcesAdhanDesc = "Astronomical prayer time & Qiblah calculations"
        override val clearLibraryCacheLabel = "Clear Offline Library Cache"
        override val clearLibraryCacheSubFormat: (String) -> String = { size -> "HadeethEnc & IslamHouse cached data ($size)" }
        override val libraryCacheClearedToast = "Offline library cache cleared"
        override val libraryCacheEmpty = "0 KB"
        override val qiblahTitle = "Qiblah Compass"
        override val qiblahBearingLabel = "Qiblah Bearing"
        override val distanceToMakkahLabel = "Distance to Kaaba"
        override val kmUnit = "km"
        override val facingQiblah = "You are facing the Qiblah"
        override val turnLeft = "Turn slightly left"
        override val turnRight = "Turn slightly right"
        override val calibrateCompass = "Calibrate"
        override val calibrateTitle = "Calibrate Compass"
        override val calibrateBody = "Move your phone slowly in a figure-8 motion away from metal objects or magnetic cases for best accuracy."
        override val gotIt = "Got it"
        override val sensorAccuracyHigh = "High accuracy"
        override val sensorAccuracyMedium = "Medium accuracy"
        override val sensorAccuracyLow = "Low accuracy — calibrate"
        override val noMagnetometerWarning = "No compass sensor detected on this device. Use the Qiblah bearing above with true north."
        override val cardinalN = "N"
        override val cardinalE = "E"
        override val cardinalS = "S"
        override val cardinalW = "W"
        override val tasbihTitle = "Tasbih Counter"
        override val tasbihFatimahLabel = "Tasbih Fatimah (33-33-34)"
        override val randomDhikrModeLabel = "Random Dhikr"
        override val tapToShuffleHint = "Tap to count & next dhikr"
        override val addCustomDhikr = "Custom"
        override val customArabicHint = "Arabic text (e.g. سُبْحَانَ اللَّهِ)"
        override val customTranslitHint = "Transliteration (optional)"
        override val customTranslationHint = "English meaning (optional)"
        override val customTargetHint = "Target count (0 = unlimited)"
        override val save = "Save"
        override val cancel = "Cancel"
        override val reset = "Reset"
        override val undo = "Undo"
        override val countResetSnackbar = "Counter reset"
        override val targetLabel = "Target"
        override val unlimitedLabel = "Free"
        override val todayTotalLabel = "Today"
        override val lifetimeTotalLabel = "All-time"
        override val tapToCount = "Tap to count"
        override val hapticLabel = "Haptic"
        override val deleteCustomPreset = "Delete"
        override val settingsTitle = "Settings"
        override val sectionLanguageAppearance = "Language & Appearance"
        override val appLanguageLabel = "App Language"
        override val englishOption = "English"
        override val arabicOption = "العربية"
        override val themeModeLabel = "Theme"
        override val themeSystem = "System"
        override val themeLight = "Light"
        override val themeDark = "Dark"
        override val sectionTypographyAccessibility = "Fonts & Accessibility"
        override val arabicFontTypeLabel = "Arabic Text Font"
        override val arabicFontSizeLabel = "Azkhar & Hadith Arabic Size"
        override val arabicBoldLabel = "Bold Arabic Text"
        override val uiFontSizeLabel = "Interface & Translation Size"
        override val uiBoldLabel = "Bold Interface Text"
        override val controlStyleLabel = "Button Control Style"
        override val sectionQuranInAzkar = "Qur'an Verses in Azkhar"
        override val useCustomQuranSettingsLabel = "Dedicated Qur'an Typography"
        override val useCustomQuranSettingsSub = "Use separate Mushaf font, size, bold, and Tajweed colors for Qur'an verses in Azkhar"
        override val quranFontTypeLabel = "Qur'an Mushaf Font"
        override val quranFontSizeLabel = "Qur'an Font Size"
        override val quranBoldLabel = "Bold Qur'an Text"
        override val quranTajweedColoredLabel = "Colored Tajweed Letters"
        override val quranTajweedColoredSub = "Highlight Madd, Ghunnah, Qalqalah, Tafkheem & silent letters"
        override val tajweedLegendTitle = "Tajweed Color Guide"
        override val lightQuranCardsLabel = "Keep Qur'an Cards Light in Dark Mode"
        override val lightQuranCardsSub = "Warm paper surface for Qur'an cards while UI stays dark"
        override val mushafFrameLabel = "Classic Mushaf Border Frame"
        override val mushafFrameSub = "Subtle double-ruled border around Qur'an passages"
        override val fontPreviewLabel = "Live Preview"
        override val decreaseFontDesc = "Decrease font size"
        override val increaseFontDesc = "Increase font size"
        override val showTransliterationLabel = "Show Transliteration in Azkhar"
        override val showTranslationInAzkarLabel = "Show Translation in Azkhar"
        override val sectionLocationPrayer = "Location & Prayer Calculation"
        override val currentLocationLabel = "Location"
        override val detectGpsButton = "Detect GPS"
        override val pickCityButton = "Choose City"
        override val calcMethodLabel = "Calculation Method"
        override val asrMadhabLabel = "Asr Juristic Method"
        override val highLatLabel = "High Latitude Rule"
        override val manualAdjustmentsLabel = "Manual Minute Adjustments"
        override val manualAdjustmentsSubtitle = "Fine-tune individual prayer times (-30 to +30 min)"
        override val minutesUnit = "min"
        override val sectionPrayerRemindersAdhan = "Prayer Reminders & Adhan"
        override val prayerRemindersMaster = "Prayer Reminders"
        override val prayerRemindersSubtitle = "Notify when prayer times enter"
        override val prePrayerReminderLabel = "Pre-Prayer Reminder"
        override val prePrayerOff = "Off"
        override val prePrayerMinFormat: (Int) -> String = { m -> "$m min before" }
        override val enableAdhanAudio = "Play Adhan Audio"
        override val enableAdhanAudioSub = "Play selected muezzin Adhan at prayer time. Press a volume button to silence it."
        override val adhanSetupRequiredSub = "Set your location first to enable Adhan audio."
        override val adhanSettingsShortcut = "Adhan & reminder settings"
        override val adhanStatusOn = "Adhan audio: On"
        override val adhanStatusOff = "Adhan audio: Off"
        override val useFajrAdhanLabel = "Special Fajr Adhan"
        override val useFajrAdhanSub = "Includes 'As-Salatu Khayrun min an-Nawm' for Fajr"
        override val adhanLibraryTitle = "Adhan Audio Library"
        override val normalAdhanTitle = "Normal Adhan"
        override val fajrAdhanTitle = "Fajr Adhan"
        override val normalAdhanLibraryTitle = "Normal Adhan Library"
        override val fajrAdhanLibraryTitle = "Fajr Adhan Library"
        override val adhanOfflineError = "No internet connection. Connect to download this adhan."
        override val selectedAdhanPrefix = "Selected"
        override val testPrayerReminder = "Test Prayer & Adhan"
        override val sectionDhikrReminders = "Dhikr Reminders"
        override val dhikrRemindersMaster = "Periodic Dhikr Reminders"
        override val dhikrRemindersSubtitle = "Receive calm remembrance notifications"
        override val dhikrFrequencyLabel = "Reminder Frequency"
        override val quietHoursLabel = "Quiet Hours"
        override val quietHoursSubtitle = "Pause dhikr notifications during sleep hours"
        override val quietFromLabel = "Start"
        override val quietToLabel = "End"
        override val testDhikrReminder = "Send Test Dhikr"
        override val sectionPermissions = "Permissions & Reliability"
        override val notifPermissionLabel = "Notifications"
        override val exactAlarmPermissionLabel = "Exact Prayer Alarms"
        override val locationPermissionLabel = "GPS Location Access"
        override val statusGranted = "Enabled"
        override val statusNeeded = "Needed"
        override val grantAction = "Enable"
        override val previewPlay = "Preview"
        override val previewStop = "Stop"
        override val adhanFilterAll = "All"
        override val adhanFilterRegular = "Regular"
        override val adhanFilterFajr = "Fajr"
        override val adhanFilterMakkiMadani = "Makki & Madani"
        override val adhanFilterEgyptian = "Egyptian"
        override val adhanFilterDownloaded = "Downloaded"
        override val adhanDownload = "Download"
        override val adhanDownloading = "Downloading…"
        override val adhanDownloadedBadge = "Downloaded"
        override val adhanBundledBadge = "Built-in"
        override val adhanActiveFajrBadge = "Active for Fajr"
        override val adhanActiveRegularBadge = "Active"
        override val adhanDeleteDownloaded = "Remove download"
        override val cityPickerTitle = "Select City"
        override val citySearchHint = "Search city or country..."
        override val customCoordinatesTitle = "Enter Coordinates Manually"
        override val customCityNameHint = "City label"
        override val latitudeHint = "Latitude (-90 to 90)"
        override val longitudeHint = "Longitude (-180 to 180)"
        override val applyCoordinates = "Apply Location"
        override val prayerNotifTitle: (String) -> String = { p -> "Time for $p Prayer" }
        override val prayerNotifBody: (String) -> String = { city -> "Prayer time has entered in $city." }
        override val prePrayerNotifTitle: (Int, String) -> String = { m, p -> "$m minutes until $p" }
        override val prePrayerNotifBody: (String) -> String = { city -> "Prepare for prayer in $city." }
        override val dhikrNotifTitle = "Moment of Dhikr"
        override val dhikrNotifAction = "Open Azkar"
        override val dhikrNotifRepeat: (Int) -> String = { n -> "Repeat ×$n" }
        override val widgetNextPrefix = "Next"
        override val widgetHadithBadge = "Hadith"
        override val widgetDhikrBadge = "Dhikr"
    }

    val english: AppStrings = EnglishStrings
    private object ArabicStrings : AppStrings {
        override val appName = "مسلم هب"
        override val langToggleLabel = "English"
        override val navPrayer = "الصلاة"
        override val navAzkhar = "الأذكار"
        override val navHadith = "الحديث"
        override val navQiblah = "القبلة"
        override val navTasbih = "المسبحة"
        override val nextPrayerLabel = "الصلاة القادمة"
        override val remainingLabel = "الوقت المتبقي"
        override val todayLabel = "اليوم"
        override val prayerScheduleTitle = "مواقيت الصلاة"
        override val setLocationTitle = "حدد موقعك"
        override val setLocationBody = "فعّل الموقع الجغرافي أو اختر مدينتك لحساب المواقيت واتجاه القبلة بدقة."
        override val useGps = "تحديد تلقائي"
        override val chooseCity = "اختر مدينة"
        override val locatingMsg = "جارٍ تحديد الموقع..."
        override val gpsSuccessToast = "تم تحديث الموقع بنجاح"
        override val gpsDisabledError = "خدمات الموقع متوقفة. فعّل GPS أو اختر مدينة."
        override val gpsFailedError = "تعذر تحديد الموقع تلقائياً. يرجى اختيار المدينة."
        override val morningAzkarShortcut = "أذكار الصباح"
        override val eveningAzkarShortcut = "أذكار المساء"
        override val dailyHadithTitle = "حديث نبوي"
        override val readExplanation = "اقرأ الشرح"
        override val quickTools = "أدوات العبادة السريعة"
        override val openQiblah = "بوصلة القبلة"
        override val openTasbih = "المسبحة الإلكترونية"
        override val settingsTooltip = "الإعدادات"
        override val darkModeTooltip = "تبديل المظهر الداكن"
        override val adhanPlayingBanner = "الأذان قيد التشغيل"
        override val stopAdhan = "إيقاف"
        override val reminderEnabledToast = "تم تفعيل التنبيه"
        override val reminderDisabledToast = "تم كتم التنبيه"
        override val azkarTitle = "أذكار حصن المسلم"
        override val azkarSearchHint = "ابحث في الأبواب أو نصوص الأذكار..."
        override val dailyEssentials = "أذكار يومية أساسية"
        override val allChapters = "جميع الأبواب"
        override val favoritesTitle = "المفضلة"
        override val noFavoritesYet = "اضغط على القلب لحفظ الذكر في المفضلة."
        override val completedBadge = "تم"
        override val resetProgress = "تصفير"
        override val resetDone = "تم تصفير عدادات الباب"
        override val transliterationLabel = "النطق بالحروف اللاتينية"
        override val translationLabel = "الترجمة الإنجليزية"
        override val repeatUnit = "مرات"
        override val itemsCountFormat: (Int) -> String = { n -> "$n ذكر" }
        override val progressFormat: (Int, Int) -> String = { done, total -> "أُتمّ $done من $total" }
        override val noAzkarMatch = "لا توجد أذكار مطابقة للبحث."
        override val fontDisplaySettings = "الخط والعرض"
        override val quranVerseBadge = "قرآن كريم"
        override val duaCollectionTitle = "أدعية من الكتاب والسنة"
        override val duaCollectionSubtitle: (Int, Int) -> String = { duas, occasions -> "$duas دعاء في $occasions باباً" }
        override val duaOccasionsHeader: (Int) -> String = { n -> "أدعية حسب المناسبة ($n)" }
        override val duaBadge = "دعاء"
        override val sunnahBadge = "سنة"
        override val hadithLibraryTitle = "مكتبة الأحاديث"
        override val hadithSearchHint = "ابحث في الأحاديث أو الشرح أو الراوي..."
        override val offlineTab = "المكتبة المحفوظة"
        override val onlineTab = "استكشاف أونلاين"
        override val bookmarksTab = "المحفوظات"
        override val allCategories = "الكل"
        override val loadMore = "عرض المزيد"
        override val loadingOnline = "جارٍ تحميل الأحاديث الموثقة..."
        override val onlineErrorMsg = "تعذر الاتصال بموسوعة الحديث. المكتبة المحفوظة تعمل بالكامل بدون إنترنت."
        override val retry = "إعادة المحاولة"
        override val noBookmarksYet = "احفظ أي حديث للرجوع إليه دون اتصال."
        override val noHadithsFound = "لا توجد أحاديث مطابقة."
        override val arabicTextHeader = "نص الحديث"
        override val translationHeader = "الترجمة الإنجليزية"
        override val explanationHeader = "الشرح والفوائد"
        override val explanationLangEn = "English"
        override val explanationLangAr = "العربية"
        override val explanationLangBoth = "كلاهما"
        override val benefitsHeader = "فوائد مستنبطة من الحديث"
        override val referenceHeader = "التخريج والمصادر"
        override val gradeLabel = "الدرجة"
        override val sourceLabel = "الراوي / المصدر"
        override val shareHadith = "مشاركة"
        override val bookmarkSaved = "تم الحفظ في المحفوظات"
        override val bookmarkRemoved = "تمت الإزالة من المحفوظات"
        override val saveCategoryOffline = "حفظ بدون إنترنت"
        override val savedOfflineFormat: (Int) -> String = { n -> "محفوظ بدون إنترنت ($n)" }
        override val savingOfflineFormat: (Int, Int) -> String = { cur, total -> "جارٍ الحفظ ($cur/$total)…" }
        override val offlineCachedBanner = "عرض القائمة المحفوظة محلياً من موسوعة الحديث"
        override val hadeethEncAttribution = "المصدر: HadeethEnc.com"
        override val openIslamicLibraryTitle = "المكتبة الإسلامية"
        override val openIslamicLibrarySubtitle = "كتب ومقالات وصوتيات من IslamHouse.com"
        override val islamicLibraryTitle = "المكتبة الإسلامية"
        override val libraryTabBooks = "الكتب"
        override val libraryTabArticles = "المقالات"
        override val libraryTabAudios = "الصوتيات"
        override val libraryTabSaved = "المحفوظات"
        override val libraryLoadingMsg = "جارٍ التحميل من IslamHouse.com…"
        override val libraryErrorMsg = "تعذر الاتصال بموقع IslamHouse.com. تحقق من الاتصال أو تصفح المحفوظات."
        override val libraryOfflineCachedBanner = "وضع عدم الاتصال — عرض آخر قائمة محفوظة"
        override val libraryNoSavedYet = "احفظ أي كتاب أو مقال أو مادة صوتية للرجوع إليها لاحقاً."
        override val libraryEmptyList = "لا توجد مواد متاحة حالياً."
        override val libraryAttachmentsHeader = "المرفقات والتحميل"
        override val libraryOpenAttachment = "فتح"
        override val libraryNoViewerApp = "لا يوجد تطبيق مناسب لفتح هذا الرابط."
        override val libraryAuthorLabel = "المؤلف"
        override val libraryTranslatorLabel = "المترجم"
        override val libraryPublisherLabel = "الناشر"
        override val libraryOpenOnIslamHouse = "فتح الصفحة على IslamHouse.com"
        override val libraryShareItem = "مشاركة"
        override val islamHouseAttribution = "المصدر: IslamHouse.com"
        override val sectionSourcesAttribution = "المصادر وحقوق النسب"
        override val sourcesHadeethEncDesc = "موسوعة الأحاديث النبوية وشروحها المترجمة"
        override val sourcesIslamHouseDesc = "مكتبة الكتب والمقالات والصوتيات الإسلامية متعددة اللغات"
        override val sourcesKfgqpcDesc = "خط مصحف حفص العثماني (مجمع الملك فهد لطباعة المصحف الشريف)"
        override val sourcesAdhanDesc = "الحسابات الفلكية لمواقيت الصلاة واتجاه القبلة"
        override val clearLibraryCacheLabel = "مسح ذاكرة المكتبة المحفوظة"
        override val clearLibraryCacheSubFormat: (String) -> String = { size -> "البيانات المخزنة من HadeethEnc و IslamHouse ($size)" }
        override val libraryCacheClearedToast = "تم مسح ذاكرة المكتبة المحفوظة"
        override val libraryCacheEmpty = "0 ك.ب"
        override val qiblahTitle = "بوصلة القبلة"
        override val qiblahBearingLabel = "زاوية القبلة"
        override val distanceToMakkahLabel = "المسافة إلى الكعبة"
        override val kmUnit = "كم"
        override val facingQiblah = "أنت تتجه نحو القبلة الآن"
        override val turnLeft = "استدر قليلاً لليسار"
        override val turnRight = "استدر قليلاً لليمين"
        override val calibrateCompass = "معايرة"
        override val calibrateTitle = "معايرة البوصلة"
        override val calibrateBody = "حرّك الهاتف ببطء على شكل رقم 8 بعيداً عن المعادن والمغناطيس للحصول على أدق قراءة."
        override val gotIt = "حسناً"
        override val sensorAccuracyHigh = "دقة عالية"
        override val sensorAccuracyMedium = "دقة متوسطة"
        override val sensorAccuracyLow = "دقة منخفضة — يُنصح بالمعايرة"
        override val noMagnetometerWarning = "لا يوجد حساس بوصلة في هذا الجهاز. استخدم زاوية القبلة أعلاه مع الشمال الحقيقي."
        override val cardinalN = "ش"
        override val cardinalE = "ق"
        override val cardinalS = "ج"
        override val cardinalW = "غ"
        override val tasbihTitle = "المسبحة الإلكترونية"
        override val tasbihFatimahLabel = "تسبيح فاطمة (٣٣-٣٣-٣٤)"
        override val randomDhikrModeLabel = "ذكر عشوائي"
        override val tapToShuffleHint = "اضغط للتسبيح والذكر التالي"
        override val addCustomDhikr = "إضافة ذكر"
        override val customArabicHint = "نص الذكر (مثل: سُبْحَانَ اللَّهِ)"
        override val customTranslitHint = "النطق اللاتيني (اختياري)"
        override val customTranslationHint = "المعنى بالإنجليزية (اختياري)"
        override val customTargetHint = "الهدف (0 = مفتوح)"
        override val save = "حفظ"
        override val cancel = "إلغاء"
        override val reset = "تصفير"
        override val undo = "تراجع"
        override val countResetSnackbar = "تم تصفير العداد"
        override val targetLabel = "الهدف"
        override val unlimitedLabel = "مفتوح"
        override val todayTotalLabel = "تسبيحات اليوم"
        override val lifetimeTotalLabel = "الإجمالي الكلي"
        override val tapToCount = "اضغط للتسبيح"
        override val hapticLabel = "اهتزاز"
        override val deleteCustomPreset = "حذف"
        override val settingsTitle = "الإعدادات"
        override val sectionLanguageAppearance = "اللغة والمظهر"
        override val appLanguageLabel = "لغة التطبيق"
        override val englishOption = "English"
        override val arabicOption = "العربية"
        override val themeModeLabel = "المظهر"
        override val themeSystem = "تلقائي"
        override val themeLight = "نهاري"
        override val themeDark = "داكن"
        override val sectionTypographyAccessibility = "الخطوط وسهولة القراءة"
        override val arabicFontTypeLabel = "نوع الخط العربي"
        override val arabicFontSizeLabel = "حجم خط الأذكار والحديث"
        override val arabicBoldLabel = "خط عربي عريض (Bold)"
        override val uiFontSizeLabel = "حجم خط الواجهة والترجمة"
        override val uiBoldLabel = "خط واجهة عريض (Bold)"
        override val controlStyleLabel = "أسلوب أزرار التحكم"
        override val sectionQuranInAzkar = "إعدادات آيات القرآن في الأذكار"
        override val useCustomQuranSettingsLabel = "تخصيص خط للآيات القرآنية"
        override val useCustomQuranSettingsSub = "تطبيق خط المصحف وحجمه والخط العريض وألوان التجويد على الآيات في الأذكار"
        override val quranFontTypeLabel = "نوع خط المصحف"
        override val quranFontSizeLabel = "حجم خط القرآن"
        override val quranBoldLabel = "خط قرآن عريض (Bold)"
        override val quranTajweedColoredLabel = "تلوين أحرف أحكام التجويد"
        override val quranTajweedColoredSub = "تمييز أحكام المدّ والغُنّة والقلقلة والتفخيم والإدغام بالألوان"
        override val tajweedLegendTitle = "دليل ألوان التجويد"
        override val lightQuranCardsLabel = "إبقاء بطاقات القرآن فاتحة في الوضع الليلي"
        override val lightQuranCardsSub = "خلفية ورقية فاتحة مريحة للآيات بينما تبقى الواجهة داكنة"
        override val mushafFrameLabel = "إطار المصحف المزدوج"
        override val mushafFrameSub = "إطار زخرفي أنيق حول المقاطع القرآنية"
        override val fontPreviewLabel = "معاينة فورية"
        override val decreaseFontDesc = "تصغير الخط"
        override val increaseFontDesc = "تكبير الخط"
        override val showTransliterationLabel = "عرض النطق اللاتيني في الأذكار"
        override val showTranslationInAzkarLabel = "عرض الترجمة الإنجليزية في الأذكار"
        override val sectionLocationPrayer = "الموقع وحساب المواقيت"
        override val currentLocationLabel = "الموقع الحالي"
        override val detectGpsButton = "تحديد GPS"
        override val pickCityButton = "اختيار المدينة"
        override val calcMethodLabel = "طريقة الحساب"
        override val asrMadhabLabel = "مذهب صلاة العصر"
        override val highLatLabel = "المناطق عالية العرض"
        override val manualAdjustmentsLabel = "تعديل الدقائق يدوياً"
        override val manualAdjustmentsSubtitle = "تقديم أو تأخير كل صلاة (-٣٠ إلى +٣٠ دقيقة)"
        override val minutesUnit = "د"
        override val sectionPrayerRemindersAdhan = "تنبيهات الصلاة والأذان"
        override val prayerRemindersMaster = "تفعيل تنبيهات الصلاة"
        override val prayerRemindersSubtitle = "إشعار عند دخول وقت كل صلاة"
        override val prePrayerReminderLabel = "تنبيه قبل الصلاة"
        override val prePrayerOff = "إيقاف"
        override val prePrayerMinFormat: (Int) -> String = { m -> "قبل بـ $m دقيقة" }
        override val enableAdhanAudio = "تشغيل صوت الأذان"
        override val enableAdhanAudioSub = "تشغيل صوت المؤذن المختار عند دخول الوقت. اضغط زر الصوت لإسكاته."
        override val adhanSetupRequiredSub = "حدّد موقعك أولاً لتفعيل صوت الأذان."
        override val adhanSettingsShortcut = "إعدادات الأذان والتنبيهات"
        override val adhanStatusOn = "الأذان: مفعّل"
        override val adhanStatusOff = "الأذان: متوقف"
        override val useFajrAdhanLabel = "أذان الفجر الخاص"
        override val useFajrAdhanSub = "يتضمن (الصلاة خير من النوم) لصلاة الفجر"
        override val adhanLibraryTitle = "مكتبة الأذان"
        override val normalAdhanTitle = "الأذان العادي"
        override val fajrAdhanTitle = "أذان الفجر"
        override val normalAdhanLibraryTitle = "مكتبة الأذان العادي"
        override val fajrAdhanLibraryTitle = "مكتبة أذان الفجر"
        override val adhanOfflineError = "لا يوجد اتصال بالإنترنت. اتصل لتحميل هذا الأذان."
        override val selectedAdhanPrefix = "المؤذن المختار"
        override val testPrayerReminder = "تجربة تنبيه الصلاة والأذان"
        override val sectionDhikrReminders = "تذكير الأذكار"
        override val dhikrRemindersMaster = "تفعيل تذكير الأذكار"
        override val dhikrRemindersSubtitle = "إشعارات دورية بذكر الله"
        override val dhikrFrequencyLabel = "تكرار التذكير"
        override val quietHoursLabel = "ساعات الهدوء"
        override val quietHoursSubtitle = "إيقاف تذكير الأذكار أثناء ساعات النوم"
        override val quietFromLabel = "من"
        override val quietToLabel = "إلى"
        override val testDhikrReminder = "إرسال ذكر تجريبي الآن"
        override val sectionPermissions = "الأذونات والموثوقية"
        override val notifPermissionLabel = "الإشعارات"
        override val exactAlarmPermissionLabel = "المنبهات الدقيقة للصلوات"
        override val locationPermissionLabel = "صلاحية الموقع"
        override val statusGranted = "مُفعّل"
        override val statusNeeded = "مطلوب"
        override val grantAction = "تفعيل"
        override val previewPlay = "استماع"
        override val previewStop = "إيقاف"
        override val adhanFilterAll = "الكل"
        override val adhanFilterRegular = "الصلوات"
        override val adhanFilterFajr = "أذان الفجر"
        override val adhanFilterMakkiMadani = "الحرمين"
        override val adhanFilterEgyptian = "المصري"
        override val adhanFilterDownloaded = "المحمّلة"
        override val adhanDownload = "تحميل"
        override val adhanDownloading = "جاري التحميل…"
        override val adhanDownloadedBadge = "محمّل"
        override val adhanBundledBadge = "مدمج"
        override val adhanActiveFajrBadge = "مُختار للفجر"
        override val adhanActiveRegularBadge = "مُختار"
        override val adhanDeleteDownloaded = "حذف الملف المحمّل"
        override val cityPickerTitle = "اختر المدينة"
        override val citySearchHint = "ابحث باسم المدينة أو الدولة..."
        override val customCoordinatesTitle = "إدخال الإحداثيات يدوياً"
        override val customCityNameHint = "اسم المدينة"
        override val latitudeHint = "خط العرض (-90 إلى 90)"
        override val longitudeHint = "خط الطول (-180 إلى 180)"
        override val applyCoordinates = "تطبيق الموقع"
        override val prayerNotifTitle: (String) -> String = { p -> "حان الآن وقت صلاة $p" }
        override val prayerNotifBody: (String) -> String = { city -> "دخل وقت الصلاة في $city." }
        override val prePrayerNotifTitle: (Int, String) -> String = { m, p -> "بقي $m دقيقة على صلاة $p" }
        override val prePrayerNotifBody: (String) -> String = { city -> "استعد للصلاة في $city." }
        override val dhikrNotifTitle = "اذكر الله"
        override val dhikrNotifAction = "افتح الأذكار"
        override val dhikrNotifRepeat: (Int) -> String = { n -> "التكرار ×$n" }
        override val widgetNextPrefix = "القادمة"
        override val widgetHadithBadge = "حديث"
        override val widgetDhikrBadge = "ذكر"
    }

    val arabic: AppStrings = ArabicStrings

    fun forLanguage(language: AppLanguage): AppStrings =
        if (language == AppLanguage.ARABIC) arabic else english
}
