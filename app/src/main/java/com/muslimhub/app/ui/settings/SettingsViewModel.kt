package com.muslimhub.app.ui.settings

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.muslimhub.app.alarm.DhikrReminderScheduler
import com.muslimhub.app.alarm.LocationHelper
import com.muslimhub.app.alarm.LocationServicesDisabledException
import com.muslimhub.app.alarm.PrayerAlarmScheduler
import com.muslimhub.app.core.AppContainer
import com.muslimhub.app.data.model.AppLanguage
import com.muslimhub.app.data.model.ArabicFontType
import com.muslimhub.app.data.model.CalcMethodOption
import com.muslimhub.app.data.model.CityLocation
import com.muslimhub.app.data.model.ControlStyle
import com.muslimhub.app.data.model.DhikrFrequency
import com.muslimhub.app.data.model.HighLatitudeOption
import com.muslimhub.app.data.model.MadhabOption
import com.muslimhub.app.data.model.PrayerType
import com.muslimhub.app.data.model.QuranFontType
import com.muslimhub.app.data.model.ThemeMode
import com.muslimhub.app.widget.WidgetUpdater
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SettingsViewModel(private val container: AppContainer) : ViewModel() {

    private val prefs = container.preferences

    private val _isDetectingGps = MutableStateFlow(false)
    val isDetectingGps: StateFlow<Boolean> = _isDetectingGps.asStateFlow()

    fun setLanguage(context: Context, language: AppLanguage) {
        viewModelScope.launch {
            prefs.setLanguage(language)
            WidgetUpdater.updateAll(context)
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { prefs.setThemeMode(mode) }
    }

    fun setArabicFontSizeSp(sizeSp: Int) {
        viewModelScope.launch { prefs.setArabicFontSizeSp(sizeSp) }
    }

    fun setArabicFontBold(bold: Boolean) {
        viewModelScope.launch { prefs.setArabicFontBold(bold) }
    }

    fun setArabicFontType(type: ArabicFontType) {
        viewModelScope.launch { prefs.setArabicFontType(type) }
    }

    fun setUiFontScale(scale: Float) {
        viewModelScope.launch { prefs.setUiFontScale(scale) }
    }

    fun setUiFontBold(bold: Boolean) {
        viewModelScope.launch { prefs.setUiFontBold(bold) }
    }

    fun setControlStyle(style: ControlStyle) {
        viewModelScope.launch { prefs.setControlStyle(style) }
    }

    fun setUseCustomQuranSettingsInAzkar(enabled: Boolean) {
        viewModelScope.launch { prefs.setUseCustomQuranSettingsInAzkar(enabled) }
    }

    fun setQuranFontType(type: QuranFontType) {
        viewModelScope.launch { prefs.setQuranFontType(type) }
    }

    fun setQuranFontSizeSp(sizeSp: Int) {
        viewModelScope.launch { prefs.setQuranFontSizeSp(sizeSp) }
    }

    fun setQuranFontBold(bold: Boolean) {
        viewModelScope.launch { prefs.setQuranFontBold(bold) }
    }

    fun setQuranTajweedColored(colored: Boolean) {
        viewModelScope.launch { prefs.setQuranTajweedColored(colored) }
    }

    fun setLightQuranCardsInDarkMode(enabled: Boolean) {
        viewModelScope.launch { prefs.setLightQuranCardsInDarkMode(enabled) }
    }

    fun setShowMushafFrame(enabled: Boolean) {
        viewModelScope.launch { prefs.setShowMushafFrame(enabled) }
    }

    fun setShowTransliteration(enabled: Boolean) {
        viewModelScope.launch { prefs.setShowTransliteration(enabled) }
    }

    fun setShowTranslationInAzkar(enabled: Boolean) {
        viewModelScope.launch { prefs.setShowTranslationInAzkar(enabled) }
    }

    fun setCalcMethod(context: Context, method: CalcMethodOption) {
        viewModelScope.launch {
            prefs.setCalcMethod(method)
            PrayerAlarmScheduler.scheduleNext(context)
            WidgetUpdater.updatePrayerWidget(context)
        }
    }

    fun setMadhab(context: Context, madhab: MadhabOption) {
        viewModelScope.launch {
            prefs.setMadhab(madhab)
            PrayerAlarmScheduler.scheduleNext(context)
            WidgetUpdater.updatePrayerWidget(context)
        }
    }

    fun setHighLatitude(context: Context, option: HighLatitudeOption) {
        viewModelScope.launch {
            prefs.setHighLatitude(option)
            PrayerAlarmScheduler.scheduleNext(context)
            WidgetUpdater.updatePrayerWidget(context)
        }
    }

    fun setPrayerOffsets(context: Context, fajr: Int, dhuhr: Int, asr: Int, maghrib: Int, isha: Int) {
        viewModelScope.launch {
            prefs.setPrayerOffsets(fajr, dhuhr, asr, maghrib, isha)
            PrayerAlarmScheduler.scheduleNext(context)
            WidgetUpdater.updatePrayerWidget(context)
        }
    }

    fun setPrayerRemindersEnabled(context: Context, enabled: Boolean) {
        viewModelScope.launch {
            prefs.setPrayerRemindersEnabled(enabled)
            PrayerAlarmScheduler.scheduleNext(context)
        }
    }

    fun setSinglePrayerReminder(context: Context, prayer: PrayerType, enabled: Boolean) {
        viewModelScope.launch {
            prefs.setSinglePrayerReminder(prayer, enabled)
            PrayerAlarmScheduler.scheduleNext(context)
        }
    }

    fun setPrePrayerMinutes(context: Context, minutes: Int) {
        viewModelScope.launch {
            prefs.setPrePrayerMinutes(minutes)
            PrayerAlarmScheduler.scheduleNext(context)
        }
    }

    fun setAdhanEnabled(enabled: Boolean) {
        viewModelScope.launch { prefs.setAdhanEnabled(enabled) }
    }

    fun setUseFajrAdhan(enabled: Boolean) {
        viewModelScope.launch { prefs.setUseFajrAdhan(enabled) }
    }

    fun setSelectedAdhan(adhanId: String) {
        viewModelScope.launch { prefs.setSelectedAdhan(adhanId) }
    }

    fun setSelectedFajrAdhan(adhanId: String) {
        viewModelScope.launch { prefs.setSelectedFajrAdhan(adhanId) }
    }

    fun setDhikrRemindersEnabled(context: Context, enabled: Boolean) {
        viewModelScope.launch {
            prefs.setDhikrRemindersEnabled(enabled)
            DhikrReminderScheduler.syncWithSettings(context, prefs.getSyncSettings())
        }
    }

    fun setDhikrFrequency(context: Context, frequency: DhikrFrequency) {
        viewModelScope.launch {
            prefs.setDhikrFrequency(frequency)
            DhikrReminderScheduler.syncWithSettings(context, prefs.getSyncSettings())
        }
    }

    fun setQuietHoursEnabled(enabled: Boolean) {
        viewModelScope.launch { prefs.setQuietHoursEnabled(enabled) }
    }

    fun setQuietHoursRange(startHour: Int, endHour: Int) {
        viewModelScope.launch { prefs.setQuietHoursRange(startHour, endHour) }
    }

    fun selectCity(context: Context, city: CityLocation) {
        viewModelScope.launch {
            prefs.setLocation(city)
            PrayerAlarmScheduler.scheduleNext(context)
            WidgetUpdater.updatePrayerWidget(context)
        }
    }

    fun setCustomCoordinates(context: Context, name: String, lat: Double, lon: Double) {
        viewModelScope.launch {
            val label = name.trim().ifEmpty { "%.2f, %.2f".format(lat, lon) }
            prefs.setGpsLocation(
                latitude = lat,
                longitude = lon,
                cityEn = label,
                cityAr = label,
                countryEn = "",
                countryAr = ""
            )
            PrayerAlarmScheduler.scheduleNext(context)
            WidgetUpdater.updatePrayerWidget(context)
        }
    }

    enum class GpsStatus { SUCCESS, DISABLED, FAILED }

    fun detectGps(context: Context, onDone: (GpsStatus) -> Unit = {}) {
        viewModelScope.launch {
            _isDetectingGps.value = true
            val res = LocationHelper.detectCurrentLocation(context)
            res.onSuccess { loc ->
                prefs.setGpsLocation(
                    latitude = loc.latitude,
                    longitude = loc.longitude,
                    cityEn = loc.cityEn,
                    cityAr = loc.cityAr,
                    countryEn = loc.countryEn,
                    countryAr = loc.countryAr,
                    recommendedMethod = loc.recommendedMethod
                )
                PrayerAlarmScheduler.scheduleNext(context)
                WidgetUpdater.updatePrayerWidget(context)
                onDone(GpsStatus.SUCCESS)
            }.onFailure { err ->
                onDone(
                    if (err is LocationServicesDisabledException) GpsStatus.DISABLED
                    else GpsStatus.FAILED
                )
            }
            _isDetectingGps.value = false
        }
    }

    class Factory(private val container: AppContainer) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T = SettingsViewModel(container) as T
    }
}
