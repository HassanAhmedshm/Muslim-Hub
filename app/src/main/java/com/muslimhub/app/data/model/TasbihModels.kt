package com.muslimhub.app.data.model

import kotlinx.serialization.Serializable

@Serializable
data class TasbihPreset(
    val id: String,
    val arabic: String,
    val transliteration: String,
    val translationEn: String,
    val target: Int = 33,
    val isCustom: Boolean = false
)

@Serializable
data class TasbihStoredState(
    val selectedPresetId: String = "subhanallah",
    val countsByPreset: Map<String, Int> = emptyMap(),
    val todayDate: String = "",
    val todayTotal: Int = 0,
    val lifetimeTotal: Long = 0L,
    val fatimahMode: Boolean = false,
    val fatimahStage: Int = 0, // 0=SubhanAllah(33), 1=Alhamdulillah(33), 2=AllahuAkbar(34)
    val randomDhikrMode: Boolean = false,
    val randomDhikrIndex: Int = 0,
    val randomSessionCount: Int = 0,
    val customPresets: List<TasbihPreset> = emptyList()
)
