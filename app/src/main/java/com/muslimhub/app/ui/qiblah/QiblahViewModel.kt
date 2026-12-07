package com.muslimhub.app.ui.qiblah

import androidx.lifecycle.ViewModel
import com.muslimhub.app.data.model.UserSettings
import com.muslimhub.app.data.repository.PrayerTimeCalculator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class QiblahViewModel : ViewModel() {

    private val _reading = MutableStateFlow(CompassReading())
    val reading: StateFlow<CompassReading> = _reading.asStateFlow()

    fun updateReading(newReading: CompassReading) {
        _reading.value = newReading
    }

    fun qiblahBearing(settings: UserSettings): Double =
        PrayerTimeCalculator.calculateQiblahBearing(settings.latitude, settings.longitude)

    fun distanceToMakkahKm(settings: UserSettings): Double =
        PrayerTimeCalculator.calculateDistanceToMakkahKm(settings.latitude, settings.longitude)
}
