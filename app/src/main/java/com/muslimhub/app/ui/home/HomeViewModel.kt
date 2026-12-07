package com.muslimhub.app.ui.home

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.muslimhub.app.alarm.LocationHelper
import com.muslimhub.app.alarm.LocationServicesDisabledException
import com.muslimhub.app.alarm.PrayerAlarmScheduler
import com.muslimhub.app.core.AppContainer
import com.muslimhub.app.data.model.DailyPrayerSchedule
import com.muslimhub.app.data.model.HadithItem
import com.muslimhub.app.data.model.PrayerType
import com.muslimhub.app.data.model.UserSettings
import com.muslimhub.app.data.repository.PrayerTimeCalculator
import com.muslimhub.app.widget.WidgetUpdater
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime

class HomeViewModel(private val container: AppContainer) : ViewModel() {

    private val _selectedDate = MutableStateFlow(LocalDate.now())
    val selectedDate: StateFlow<LocalDate> = _selectedDate.asStateFlow()

    private val _nowMillis = MutableStateFlow(System.currentTimeMillis())
    val nowMillis: StateFlow<Long> = _nowMillis.asStateFlow()

    private val _isDetectingGps = MutableStateFlow(false)
    val isDetectingGps: StateFlow<Boolean> = _isDetectingGps.asStateFlow()

    private val _dailyHadith = MutableStateFlow<HadithItem?>(null)
    val dailyHadith: StateFlow<HadithItem?> = _dailyHadith.asStateFlow()

    init {
        viewModelScope.launch {
            while (isActive) {
                _nowMillis.value = System.currentTimeMillis()
                delay(1000L)
            }
        }
        viewModelScope.launch {
            val shorts = container.hadithRepository.getShortHadithsSync()
            if (shorts.isNotEmpty()) {
                val dayIdx = LocalDate.now().dayOfYear % shorts.size
                _dailyHadith.value = shorts[dayIdx]
            }
        }
    }

    fun calculateSchedule(settings: UserSettings, date: LocalDate, now: Long): DailyPrayerSchedule {
        return PrayerTimeCalculator.calculateForDate(settings, date, now)
    }

    fun previousDay() {
        _selectedDate.value = _selectedDate.value.minusDays(1)
    }

    fun nextDay() {
        _selectedDate.value = _selectedDate.value.plusDays(1)
    }

    fun resetToToday() {
        _selectedDate.value = LocalDate.now()
    }

    fun togglePrayerReminder(context: Context, prayer: PrayerType, enabled: Boolean) {
        viewModelScope.launch {
            container.preferences.setSinglePrayerReminder(prayer, enabled)
            PrayerAlarmScheduler.scheduleNext(context)
        }
    }

    enum class GpsResultStatus { SUCCESS, DISABLED, FAILED }

    fun detectGpsLocation(context: Context, onResult: (GpsResultStatus) -> Unit) {
        viewModelScope.launch {
            _isDetectingGps.value = true
            val res = LocationHelper.detectCurrentLocation(context)
            res.onSuccess { loc ->
                container.preferences.setGpsLocation(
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
                onResult(GpsResultStatus.SUCCESS)
            }.onFailure { err ->
                val status = if (err is LocationServicesDisabledException) {
                    GpsResultStatus.DISABLED
                } else {
                    GpsResultStatus.FAILED
                }
                onResult(status)
            }
            _isDetectingGps.value = false
        }
    }

    fun shouldSuggestEveningAzkar(): Boolean = LocalTime.now().hour >= 14

    class Factory(private val container: AppContainer) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T = HomeViewModel(container) as T
    }
}
