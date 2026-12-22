package com.muslimhub.app.data.preferences

import android.content.Context
import android.content.SharedPreferences
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.muslimhub.app.data.model.AppLanguage
import com.muslimhub.app.data.model.ArabicFontType
import com.muslimhub.app.data.model.CalcMethodOption
import com.muslimhub.app.data.model.CityLocation
import com.muslimhub.app.data.model.ControlStyle
import com.muslimhub.app.data.model.DhikrFrequency
import com.muslimhub.app.data.model.FontBounds
import com.muslimhub.app.data.model.HighLatitudeOption
import com.muslimhub.app.data.model.MadhabOption
import com.muslimhub.app.data.model.PrayerType
import com.muslimhub.app.data.model.QuranFontType
import com.muslimhub.app.data.model.ThemeMode
import com.muslimhub.app.data.model.UserSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "muslim_hub_prefs")

class UserPreferencesRepository(private val context: Context) {

    private val syncPrefs: SharedPreferences =
        context.getSharedPreferences(SYNC_PREFS_NAME, Context.MODE_PRIVATE)

    val settingsFlow: Flow<UserSettings> = context.dataStore.data.map { prefs ->
        UserSettings(
            language = AppLanguage.fromCode(prefs[KEY_LANGUAGE]),
            themeMode = ThemeMode.fromKey(prefs[KEY_THEME_MODE]),
            arabicFontSizeSp = (prefs[KEY_ARABIC_FONT_SIZE] ?: 22).coerceIn(
                FontBounds.MIN_ARABIC_FONT_SP,
                FontBounds.MAX_ARABIC_FONT_SP
            ),
            arabicFontBold = prefs[KEY_ARABIC_FONT_BOLD] ?: false,
            arabicFontType = ArabicFontType.fromKey(prefs[KEY_ARABIC_FONT_TYPE]),
            uiFontScale = (prefs[KEY_UI_FONT_SCALE] ?: 1.0f).coerceIn(
                FontBounds.MIN_UI_FONT_SCALE,
                FontBounds.MAX_UI_FONT_SCALE
            ),
            uiFontBold = prefs[KEY_UI_FONT_BOLD] ?: false,
            controlStyle = ControlStyle.fromKey(prefs[KEY_CONTROL_STYLE]),
            useCustomQuranSettingsInAzkar = prefs[KEY_QURAN_CUSTOM_ENABLED] ?: true,
            quranFontType = QuranFontType.fromKey(prefs[KEY_QURAN_FONT_TYPE]),
            quranFontSizeSp = (prefs[KEY_QURAN_FONT_SIZE] ?: 28).coerceIn(
                FontBounds.MIN_QURAN_FONT_SP,
                FontBounds.MAX_QURAN_FONT_SP
            ),
            quranFontBold = prefs[KEY_QURAN_FONT_BOLD] ?: false,
            quranTajweedColored = prefs[KEY_QURAN_TAJWEED_COLORED] ?: false,
            lightQuranCardsInDarkMode = prefs[KEY_QURAN_LIGHT_IN_DARK] ?: false,
            showMushafFrame = prefs[KEY_QURAN_MUSHAF_FRAME] ?: true,
            latitude = prefs[KEY_LATITUDE] ?: 21.4225,
            longitude = prefs[KEY_LONGITUDE] ?: 39.8262,
            cityEn = prefs[KEY_CITY_EN] ?: "Makkah",
            cityAr = prefs[KEY_CITY_AR] ?: "مكة المكرمة",
            countryEn = prefs[KEY_COUNTRY_EN] ?: "Saudi Arabia",
            countryAr = prefs[KEY_COUNTRY_AR] ?: "السعودية",
            isLocationConfigured = prefs[KEY_LOCATION_CONFIGURED] ?: false,
            calcMethod = CalcMethodOption.fromKey(prefs[KEY_CALC_METHOD]),
            madhab = MadhabOption.fromKey(prefs[KEY_MADHAB]),
            highLatitude = HighLatitudeOption.fromKey(prefs[KEY_HIGH_LAT]),
            fajrOffset = prefs[KEY_OFFSET_FAJR] ?: 0,
            dhuhrOffset = prefs[KEY_OFFSET_DHUHR] ?: 0,
            asrOffset = prefs[KEY_OFFSET_ASR] ?: 0,
            maghribOffset = prefs[KEY_OFFSET_MAGHRIB] ?: 0,
            ishaOffset = prefs[KEY_OFFSET_ISHA] ?: 0,
            prayerRemindersEnabled = prefs[KEY_PRAYER_REMINDERS] ?: true,
            fajrReminderEnabled = prefs[KEY_REMINDER_FAJR] ?: true,
            dhuhrReminderEnabled = prefs[KEY_REMINDER_DHUHR] ?: true,
            asrReminderEnabled = prefs[KEY_REMINDER_ASR] ?: true,
            maghribReminderEnabled = prefs[KEY_REMINDER_MAGHRIB] ?: true,
            ishaReminderEnabled = prefs[KEY_REMINDER_ISHA] ?: true,
            prePrayerMinutes = prefs[KEY_PRE_PRAYER_MIN] ?: 0,
            adhanEnabled = prefs[KEY_ADHAN_ENABLED] ?: false,
            selectedAdhanId = prefs[KEY_SELECTED_ADHAN] ?: "makkah",
            selectedFajrAdhanId = prefs[KEY_SELECTED_FAJR_ADHAN] ?: "fajr_makkah",
            useFajrAdhan = prefs[KEY_USE_FAJR_ADHAN] ?: true,
            dhikrRemindersEnabled = prefs[KEY_DHIKR_REMINDERS] ?: true,
            dhikrFrequency = DhikrFrequency.fromKey(prefs[KEY_DHIKR_FREQ]),
            quietHoursEnabled = prefs[KEY_QUIET_HOURS] ?: true,
            quietStartHour = prefs[KEY_QUIET_START] ?: 22,
            quietEndHour = prefs[KEY_QUIET_END] ?: 6,
            showTransliteration = prefs[KEY_SHOW_TRANSLIT] ?: true,
            showTranslationInAzkar = prefs[KEY_SHOW_TRANSLATION_AZKAR] ?: true,
            tasbihHapticEnabled = prefs[KEY_TASBIH_HAPTIC] ?: true
        )
    }

    fun getSyncSettings(): UserSettings {
        return UserSettings(
            language = AppLanguage.fromCode(syncPrefs.getString(KEY_LANGUAGE.name, AppLanguage.ARABIC.code)),
            themeMode = ThemeMode.fromKey(syncPrefs.getString(KEY_THEME_MODE.name, ThemeMode.LIGHT.key)),
            arabicFontSizeSp = syncPrefs.getInt(KEY_ARABIC_FONT_SIZE.name, 22).coerceIn(
                FontBounds.MIN_ARABIC_FONT_SP,
                FontBounds.MAX_ARABIC_FONT_SP
            ),
            arabicFontBold = syncPrefs.getBoolean(KEY_ARABIC_FONT_BOLD.name, false),
            arabicFontType = ArabicFontType.fromKey(syncPrefs.getString(KEY_ARABIC_FONT_TYPE.name, ArabicFontType.AMIRI.key)),
            uiFontScale = syncPrefs.getFloat(KEY_UI_FONT_SCALE.name, 1.0f).coerceIn(
                FontBounds.MIN_UI_FONT_SCALE,
                FontBounds.MAX_UI_FONT_SCALE
            ),
            uiFontBold = syncPrefs.getBoolean(KEY_UI_FONT_BOLD.name, false),
            controlStyle = ControlStyle.fromKey(syncPrefs.getString(KEY_CONTROL_STYLE.name, ControlStyle.WORDS.key)),
            useCustomQuranSettingsInAzkar = syncPrefs.getBoolean(KEY_QURAN_CUSTOM_ENABLED.name, true),
            quranFontType = QuranFontType.fromKey(syncPrefs.getString(KEY_QURAN_FONT_TYPE.name, QuranFontType.UTHMANIC_HAFS.key)),
            quranFontSizeSp = syncPrefs.getInt(KEY_QURAN_FONT_SIZE.name, 28).coerceIn(
                FontBounds.MIN_QURAN_FONT_SP,
                FontBounds.MAX_QURAN_FONT_SP
            ),
            quranFontBold = syncPrefs.getBoolean(KEY_QURAN_FONT_BOLD.name, false),
            quranTajweedColored = syncPrefs.getBoolean(KEY_QURAN_TAJWEED_COLORED.name, false),
            lightQuranCardsInDarkMode = syncPrefs.getBoolean(KEY_QURAN_LIGHT_IN_DARK.name, false),
            showMushafFrame = syncPrefs.getBoolean(KEY_QURAN_MUSHAF_FRAME.name, true),
            latitude = java.lang.Double.longBitsToDouble(
                syncPrefs.getLong(KEY_LATITUDE.name, java.lang.Double.doubleToRawLongBits(21.4225))
            ),
            longitude = java.lang.Double.longBitsToDouble(
                syncPrefs.getLong(KEY_LONGITUDE.name, java.lang.Double.doubleToRawLongBits(39.8262))
            ),
            cityEn = syncPrefs.getString(KEY_CITY_EN.name, "Makkah") ?: "Makkah",
            cityAr = syncPrefs.getString(KEY_CITY_AR.name, "مكة المكرمة") ?: "مكة المكرمة",
            countryEn = syncPrefs.getString(KEY_COUNTRY_EN.name, "Saudi Arabia") ?: "Saudi Arabia",
            countryAr = syncPrefs.getString(KEY_COUNTRY_AR.name, "السعودية") ?: "السعودية",
            isLocationConfigured = syncPrefs.getBoolean(KEY_LOCATION_CONFIGURED.name, false),
            calcMethod = CalcMethodOption.fromKey(syncPrefs.getString(KEY_CALC_METHOD.name, CalcMethodOption.UMM_AL_QURA.key)),
            madhab = MadhabOption.fromKey(syncPrefs.getString(KEY_MADHAB.name, MadhabOption.SHAFI.key)),
            highLatitude = HighLatitudeOption.fromKey(syncPrefs.getString(KEY_HIGH_LAT.name, HighLatitudeOption.MIDDLE_OF_THE_NIGHT.key)),
            fajrOffset = syncPrefs.getInt(KEY_OFFSET_FAJR.name, 0),
            dhuhrOffset = syncPrefs.getInt(KEY_OFFSET_DHUHR.name, 0),
            asrOffset = syncPrefs.getInt(KEY_OFFSET_ASR.name, 0),
            maghribOffset = syncPrefs.getInt(KEY_OFFSET_MAGHRIB.name, 0),
            ishaOffset = syncPrefs.getInt(KEY_OFFSET_ISHA.name, 0),
            prayerRemindersEnabled = syncPrefs.getBoolean(KEY_PRAYER_REMINDERS.name, true),
            fajrReminderEnabled = syncPrefs.getBoolean(KEY_REMINDER_FAJR.name, true),
            dhuhrReminderEnabled = syncPrefs.getBoolean(KEY_REMINDER_DHUHR.name, true),
            asrReminderEnabled = syncPrefs.getBoolean(KEY_REMINDER_ASR.name, true),
            maghribReminderEnabled = syncPrefs.getBoolean(KEY_REMINDER_MAGHRIB.name, true),
            ishaReminderEnabled = syncPrefs.getBoolean(KEY_REMINDER_ISHA.name, true),
            prePrayerMinutes = syncPrefs.getInt(KEY_PRE_PRAYER_MIN.name, 0),
            adhanEnabled = syncPrefs.getBoolean(KEY_ADHAN_ENABLED.name, false),
            selectedAdhanId = syncPrefs.getString(KEY_SELECTED_ADHAN.name, "makkah") ?: "makkah",
            selectedFajrAdhanId = syncPrefs.getString(KEY_SELECTED_FAJR_ADHAN.name, "fajr_makkah") ?: "fajr_makkah",
            useFajrAdhan = syncPrefs.getBoolean(KEY_USE_FAJR_ADHAN.name, true),
            dhikrRemindersEnabled = syncPrefs.getBoolean(KEY_DHIKR_REMINDERS.name, true),
            dhikrFrequency = DhikrFrequency.fromKey(syncPrefs.getString(KEY_DHIKR_FREQ.name, DhikrFrequency.HOUR_2.key)),
            quietHoursEnabled = syncPrefs.getBoolean(KEY_QUIET_HOURS.name, true),
            quietStartHour = syncPrefs.getInt(KEY_QUIET_START.name, 22),
            quietEndHour = syncPrefs.getInt(KEY_QUIET_END.name, 6),
            showTransliteration = syncPrefs.getBoolean(KEY_SHOW_TRANSLIT.name, true),
            showTranslationInAzkar = syncPrefs.getBoolean(KEY_SHOW_TRANSLATION_AZKAR.name, true),
            tasbihHapticEnabled = syncPrefs.getBoolean(KEY_TASBIH_HAPTIC.name, true)
        )
    }

    suspend fun setLanguage(language: AppLanguage) {
        syncPrefs.edit().putString(KEY_LANGUAGE.name, language.code).apply()
        context.dataStore.edit { it[KEY_LANGUAGE] = language.code }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        syncPrefs.edit().putString(KEY_THEME_MODE.name, mode.key).apply()
        context.dataStore.edit { it[KEY_THEME_MODE] = mode.key }
    }

    suspend fun setArabicFontSizeSp(sizeSp: Int) {
        val clamped = sizeSp.coerceIn(FontBounds.MIN_ARABIC_FONT_SP, FontBounds.MAX_ARABIC_FONT_SP)
        syncPrefs.edit().putInt(KEY_ARABIC_FONT_SIZE.name, clamped).apply()
        context.dataStore.edit { it[KEY_ARABIC_FONT_SIZE] = clamped }
    }

    suspend fun setArabicFontBold(bold: Boolean) {
        syncPrefs.edit().putBoolean(KEY_ARABIC_FONT_BOLD.name, bold).apply()
        context.dataStore.edit { it[KEY_ARABIC_FONT_BOLD] = bold }
    }

    suspend fun setArabicFontType(type: ArabicFontType) {
        syncPrefs.edit().putString(KEY_ARABIC_FONT_TYPE.name, type.key).apply()
        context.dataStore.edit { it[KEY_ARABIC_FONT_TYPE] = type.key }
    }

    suspend fun setUiFontScale(scale: Float) {
        val clamped = scale.coerceIn(FontBounds.MIN_UI_FONT_SCALE, FontBounds.MAX_UI_FONT_SCALE)
        syncPrefs.edit().putFloat(KEY_UI_FONT_SCALE.name, clamped).apply()
        context.dataStore.edit { it[KEY_UI_FONT_SCALE] = clamped }
    }

    suspend fun setUiFontBold(bold: Boolean) {
        syncPrefs.edit().putBoolean(KEY_UI_FONT_BOLD.name, bold).apply()
        context.dataStore.edit { it[KEY_UI_FONT_BOLD] = bold }
    }

    suspend fun setControlStyle(style: ControlStyle) {
        syncPrefs.edit().putString(KEY_CONTROL_STYLE.name, style.key).apply()
        context.dataStore.edit { it[KEY_CONTROL_STYLE] = style.key }
    }

    suspend fun setUseCustomQuranSettingsInAzkar(enabled: Boolean) {
        syncPrefs.edit().putBoolean(KEY_QURAN_CUSTOM_ENABLED.name, enabled).apply()
        context.dataStore.edit { it[KEY_QURAN_CUSTOM_ENABLED] = enabled }
    }

    suspend fun setQuranFontType(type: QuranFontType) {
        syncPrefs.edit().putString(KEY_QURAN_FONT_TYPE.name, type.key).apply()
        context.dataStore.edit { it[KEY_QURAN_FONT_TYPE] = type.key }
    }

    suspend fun setQuranFontSizeSp(sizeSp: Int) {
        val clamped = sizeSp.coerceIn(FontBounds.MIN_QURAN_FONT_SP, FontBounds.MAX_QURAN_FONT_SP)
        syncPrefs.edit().putInt(KEY_QURAN_FONT_SIZE.name, clamped).apply()
        context.dataStore.edit { it[KEY_QURAN_FONT_SIZE] = clamped }
    }

    suspend fun setQuranFontBold(bold: Boolean) {
        syncPrefs.edit().putBoolean(KEY_QURAN_FONT_BOLD.name, bold).apply()
        context.dataStore.edit { it[KEY_QURAN_FONT_BOLD] = bold }
    }

    suspend fun setQuranTajweedColored(colored: Boolean) {
        syncPrefs.edit().putBoolean(KEY_QURAN_TAJWEED_COLORED.name, colored).apply()
        context.dataStore.edit { it[KEY_QURAN_TAJWEED_COLORED] = colored }
    }

    suspend fun setLightQuranCardsInDarkMode(enabled: Boolean) {
        syncPrefs.edit().putBoolean(KEY_QURAN_LIGHT_IN_DARK.name, enabled).apply()
        context.dataStore.edit { it[KEY_QURAN_LIGHT_IN_DARK] = enabled }
    }

    suspend fun setShowMushafFrame(enabled: Boolean) {
        syncPrefs.edit().putBoolean(KEY_QURAN_MUSHAF_FRAME.name, enabled).apply()
        context.dataStore.edit { it[KEY_QURAN_MUSHAF_FRAME] = enabled }
    }

    suspend fun setLocation(city: CityLocation) {
        val defaultMethod = CalcMethodOption.fromKey(city.defaultMethod)
        syncPrefs.edit()
            .putLong(KEY_LATITUDE.name, java.lang.Double.doubleToRawLongBits(city.latitude))
            .putLong(KEY_LONGITUDE.name, java.lang.Double.doubleToRawLongBits(city.longitude))
            .putString(KEY_CITY_EN.name, city.nameEn)
            .putString(KEY_CITY_AR.name, city.nameAr)
            .putString(KEY_COUNTRY_EN.name, city.countryEn)
            .putString(KEY_COUNTRY_AR.name, city.countryAr)
            .putBoolean(KEY_LOCATION_CONFIGURED.name, true)
            .putString(KEY_CALC_METHOD.name, defaultMethod.key)
            .apply()
        context.dataStore.edit {
            it[KEY_LATITUDE] = city.latitude
            it[KEY_LONGITUDE] = city.longitude
            it[KEY_CITY_EN] = city.nameEn
            it[KEY_CITY_AR] = city.nameAr
            it[KEY_COUNTRY_EN] = city.countryEn
            it[KEY_COUNTRY_AR] = city.countryAr
            it[KEY_LOCATION_CONFIGURED] = true
            it[KEY_CALC_METHOD] = defaultMethod.key
        }
    }

    suspend fun setGpsLocation(
        latitude: Double,
        longitude: Double,
        cityEn: String,
        cityAr: String,
        countryEn: String,
        countryAr: String,
        recommendedMethod: CalcMethodOption? = null
    ) {
        val editSync = syncPrefs.edit()
            .putLong(KEY_LATITUDE.name, java.lang.Double.doubleToRawLongBits(latitude))
            .putLong(KEY_LONGITUDE.name, java.lang.Double.doubleToRawLongBits(longitude))
            .putString(KEY_CITY_EN.name, cityEn)
            .putString(KEY_CITY_AR.name, cityAr)
            .putString(KEY_COUNTRY_EN.name, countryEn)
            .putString(KEY_COUNTRY_AR.name, countryAr)
            .putBoolean(KEY_LOCATION_CONFIGURED.name, true)
        if (recommendedMethod != null) {
            editSync.putString(KEY_CALC_METHOD.name, recommendedMethod.key)
        }
        editSync.apply()

        context.dataStore.edit {
            it[KEY_LATITUDE] = latitude
            it[KEY_LONGITUDE] = longitude
            it[KEY_CITY_EN] = cityEn
            it[KEY_CITY_AR] = cityAr
            it[KEY_COUNTRY_EN] = countryEn
            it[KEY_COUNTRY_AR] = countryAr
            it[KEY_LOCATION_CONFIGURED] = true
            if (recommendedMethod != null) {
                it[KEY_CALC_METHOD] = recommendedMethod.key
            }
        }
    }

    suspend fun setCalcMethod(method: CalcMethodOption) {
        syncPrefs.edit().putString(KEY_CALC_METHOD.name, method.key).apply()
        context.dataStore.edit { it[KEY_CALC_METHOD] = method.key }
    }

    suspend fun setMadhab(madhab: MadhabOption) {
        syncPrefs.edit().putString(KEY_MADHAB.name, madhab.key).apply()
        context.dataStore.edit { it[KEY_MADHAB] = madhab.key }
    }

    suspend fun setHighLatitude(option: HighLatitudeOption) {
        syncPrefs.edit().putString(KEY_HIGH_LAT.name, option.key).apply()
        context.dataStore.edit { it[KEY_HIGH_LAT] = option.key }
    }

    suspend fun setPrayerOffsets(fajr: Int, dhuhr: Int, asr: Int, maghrib: Int, isha: Int) {
        syncPrefs.edit()
            .putInt(KEY_OFFSET_FAJR.name, fajr)
            .putInt(KEY_OFFSET_DHUHR.name, dhuhr)
            .putInt(KEY_OFFSET_ASR.name, asr)
            .putInt(KEY_OFFSET_MAGHRIB.name, maghrib)
            .putInt(KEY_OFFSET_ISHA.name, isha)
            .apply()
        context.dataStore.edit {
            it[KEY_OFFSET_FAJR] = fajr
            it[KEY_OFFSET_DHUHR] = dhuhr
            it[KEY_OFFSET_ASR] = asr
            it[KEY_OFFSET_MAGHRIB] = maghrib
            it[KEY_OFFSET_ISHA] = isha
        }
    }

    suspend fun setPrayerRemindersEnabled(enabled: Boolean) {
        syncPrefs.edit().putBoolean(KEY_PRAYER_REMINDERS.name, enabled).apply()
        context.dataStore.edit { it[KEY_PRAYER_REMINDERS] = enabled }
    }

    suspend fun setSinglePrayerReminder(prayer: PrayerType, enabled: Boolean) {
        val key = when (prayer) {
            PrayerType.FAJR -> KEY_REMINDER_FAJR
            PrayerType.DHUHR -> KEY_REMINDER_DHUHR
            PrayerType.ASR -> KEY_REMINDER_ASR
            PrayerType.MAGHRIB -> KEY_REMINDER_MAGHRIB
            PrayerType.ISHA -> KEY_REMINDER_ISHA
            PrayerType.SUNRISE -> return
        }
        syncPrefs.edit().putBoolean(key.name, enabled).apply()
        context.dataStore.edit { it[key] = enabled }
    }

    suspend fun setPrePrayerMinutes(minutes: Int) {
        syncPrefs.edit().putInt(KEY_PRE_PRAYER_MIN.name, minutes).apply()
        context.dataStore.edit { it[KEY_PRE_PRAYER_MIN] = minutes }
    }

    suspend fun setAdhanEnabled(enabled: Boolean) {
        syncPrefs.edit().putBoolean(KEY_ADHAN_ENABLED.name, enabled).apply()
        context.dataStore.edit { it[KEY_ADHAN_ENABLED] = enabled }
    }

    /**
     * Adhan audio is opt-in: on first run after this update, keep it silent for anyone who has
     * not completed location setup yet. Configured users keep their existing choice.
     */
    suspend fun applyAdhanSetupDefaultOnce() {
        if (syncPrefs.getBoolean(KEY_ADHAN_SETUP_DEFAULT_APPLIED.name, false)) return
        if (!syncPrefs.getBoolean(KEY_LOCATION_CONFIGURED.name, false)) {
            setAdhanEnabled(false)
        }
        syncPrefs.edit().putBoolean(KEY_ADHAN_SETUP_DEFAULT_APPLIED.name, true).apply()
    }

    suspend fun setSelectedAdhan(adhanId: String) {
        syncPrefs.edit().putString(KEY_SELECTED_ADHAN.name, adhanId).apply()
        context.dataStore.edit { it[KEY_SELECTED_ADHAN] = adhanId }
    }

    suspend fun setSelectedFajrAdhan(adhanId: String) {
        syncPrefs.edit().putString(KEY_SELECTED_FAJR_ADHAN.name, adhanId).apply()
        context.dataStore.edit { it[KEY_SELECTED_FAJR_ADHAN] = adhanId }
    }

    suspend fun setUseFajrAdhan(enabled: Boolean) {
        syncPrefs.edit().putBoolean(KEY_USE_FAJR_ADHAN.name, enabled).apply()
        context.dataStore.edit { it[KEY_USE_FAJR_ADHAN] = enabled }
    }

    suspend fun setDhikrRemindersEnabled(enabled: Boolean) {
        syncPrefs.edit().putBoolean(KEY_DHIKR_REMINDERS.name, enabled).apply()
        context.dataStore.edit { it[KEY_DHIKR_REMINDERS] = enabled }
    }

    suspend fun setDhikrFrequency(frequency: DhikrFrequency) {
        syncPrefs.edit().putString(KEY_DHIKR_FREQ.name, frequency.key).apply()
        context.dataStore.edit { it[KEY_DHIKR_FREQ] = frequency.key }
    }

    suspend fun setQuietHoursEnabled(enabled: Boolean) {
        syncPrefs.edit().putBoolean(KEY_QUIET_HOURS.name, enabled).apply()
        context.dataStore.edit { it[KEY_QUIET_HOURS] = enabled }
    }

    suspend fun setQuietHoursRange(startHour: Int, endHour: Int) {
        syncPrefs.edit()
            .putInt(KEY_QUIET_START.name, startHour)
            .putInt(KEY_QUIET_END.name, endHour)
            .apply()
        context.dataStore.edit {
            it[KEY_QUIET_START] = startHour
            it[KEY_QUIET_END] = endHour
        }
    }

    suspend fun setShowTransliteration(enabled: Boolean) {
        syncPrefs.edit().putBoolean(KEY_SHOW_TRANSLIT.name, enabled).apply()
        context.dataStore.edit { it[KEY_SHOW_TRANSLIT] = enabled }
    }

    suspend fun setShowTranslationInAzkar(enabled: Boolean) {
        syncPrefs.edit().putBoolean(KEY_SHOW_TRANSLATION_AZKAR.name, enabled).apply()
        context.dataStore.edit { it[KEY_SHOW_TRANSLATION_AZKAR] = enabled }
    }

    suspend fun setTasbihHapticEnabled(enabled: Boolean) {
        syncPrefs.edit().putBoolean(KEY_TASBIH_HAPTIC.name, enabled).apply()
        context.dataStore.edit { it[KEY_TASBIH_HAPTIC] = enabled }
    }

    fun getLastDhikrIndex(): Int = syncPrefs.getInt("last_dhikr_idx", -1)
    fun setLastDhikrIndex(index: Int) {
        syncPrefs.edit().putInt("last_dhikr_idx", index).apply()
    }

    fun getWidgetHadithId(): String? = syncPrefs.getString("widget_hadith_id", null)
    fun setWidgetHadithId(id: String) {
        syncPrefs.edit().putString("widget_hadith_id", id).apply()
    }

    fun getWidgetDhikrId(): Int = syncPrefs.getInt("widget_dhikr_id", -1)
    fun setWidgetDhikrId(id: Int) {
        syncPrefs.edit().putInt("widget_dhikr_id", id).apply()
    }

    companion object {
        private const val SYNC_PREFS_NAME = "muslim_hub_sync_prefs"

        private val KEY_LANGUAGE = stringPreferencesKey("language")
        private val KEY_THEME_MODE = stringPreferencesKey("theme_mode")
        private val KEY_ARABIC_FONT_SIZE = intPreferencesKey("arabic_font_size_sp")
        private val KEY_ARABIC_FONT_BOLD = booleanPreferencesKey("arabic_font_bold")
        private val KEY_ARABIC_FONT_TYPE = stringPreferencesKey("arabic_font_type")
        private val KEY_UI_FONT_SCALE = floatPreferencesKey("ui_font_scale")
        private val KEY_UI_FONT_BOLD = booleanPreferencesKey("ui_font_bold")
        private val KEY_CONTROL_STYLE = stringPreferencesKey("control_style")
        private val KEY_QURAN_CUSTOM_ENABLED = booleanPreferencesKey("quran_custom_enabled")
        private val KEY_QURAN_FONT_TYPE = stringPreferencesKey("quran_font_type")
        private val KEY_QURAN_FONT_SIZE = intPreferencesKey("quran_font_size_sp")
        private val KEY_QURAN_FONT_BOLD = booleanPreferencesKey("quran_font_bold")
        private val KEY_QURAN_TAJWEED_COLORED = booleanPreferencesKey("quran_tajweed_colored")
        private val KEY_QURAN_LIGHT_IN_DARK = booleanPreferencesKey("quran_light_in_dark")
        private val KEY_QURAN_MUSHAF_FRAME = booleanPreferencesKey("quran_mushaf_frame")

        private val KEY_LATITUDE = doublePreferencesKey("latitude")
        private val KEY_LONGITUDE = doublePreferencesKey("longitude")
        private val KEY_CITY_EN = stringPreferencesKey("city_en")
        private val KEY_CITY_AR = stringPreferencesKey("city_ar")
        private val KEY_COUNTRY_EN = stringPreferencesKey("country_en")
        private val KEY_COUNTRY_AR = stringPreferencesKey("country_ar")
        private val KEY_LOCATION_CONFIGURED = booleanPreferencesKey("location_configured")
        private val KEY_CALC_METHOD = stringPreferencesKey("calc_method")
        private val KEY_MADHAB = stringPreferencesKey("madhab")
        private val KEY_HIGH_LAT = stringPreferencesKey("high_latitude")
        private val KEY_OFFSET_FAJR = intPreferencesKey("offset_fajr")
        private val KEY_OFFSET_DHUHR = intPreferencesKey("offset_dhuhr")
        private val KEY_OFFSET_ASR = intPreferencesKey("offset_asr")
        private val KEY_OFFSET_MAGHRIB = intPreferencesKey("offset_maghrib")
        private val KEY_OFFSET_ISHA = intPreferencesKey("offset_isha")
        private val KEY_PRAYER_REMINDERS = booleanPreferencesKey("prayer_reminders")
        private val KEY_REMINDER_FAJR = booleanPreferencesKey("reminder_fajr")
        private val KEY_REMINDER_DHUHR = booleanPreferencesKey("reminder_dhuhr")
        private val KEY_REMINDER_ASR = booleanPreferencesKey("reminder_asr")
        private val KEY_REMINDER_MAGHRIB = booleanPreferencesKey("reminder_maghrib")
        private val KEY_REMINDER_ISHA = booleanPreferencesKey("reminder_isha")
        private val KEY_PRE_PRAYER_MIN = intPreferencesKey("pre_prayer_min")
        private val KEY_ADHAN_ENABLED = booleanPreferencesKey("adhan_enabled")
        private val KEY_ADHAN_SETUP_DEFAULT_APPLIED =
            booleanPreferencesKey("adhan_setup_default_applied")
        private val KEY_SELECTED_ADHAN = stringPreferencesKey("selected_adhan")
        private val KEY_SELECTED_FAJR_ADHAN = stringPreferencesKey("selected_fajr_adhan")
        private val KEY_USE_FAJR_ADHAN = booleanPreferencesKey("use_fajr_adhan")
        private val KEY_DHIKR_REMINDERS = booleanPreferencesKey("dhikr_reminders")
        private val KEY_DHIKR_FREQ = stringPreferencesKey("dhikr_frequency")
        private val KEY_QUIET_HOURS = booleanPreferencesKey("quiet_hours")
        private val KEY_QUIET_START = intPreferencesKey("quiet_start")
        private val KEY_QUIET_END = intPreferencesKey("quiet_end")
        private val KEY_SHOW_TRANSLIT = booleanPreferencesKey("show_transliteration")
        private val KEY_SHOW_TRANSLATION_AZKAR = booleanPreferencesKey("show_translation_azkar")
        private val KEY_TASBIH_HAPTIC = booleanPreferencesKey("tasbih_haptic")
    }
}
