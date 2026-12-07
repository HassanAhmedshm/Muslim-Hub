package com.muslimhub.app.ui.tasbih

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.muslimhub.app.core.AppContainer
import com.muslimhub.app.data.model.TasbihPreset
import com.muslimhub.app.data.model.TasbihStoredState
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID
import kotlin.random.Random

class TasbihViewModel(private val container: AppContainer) : ViewModel() {

    val builtInPresets: List<TasbihPreset> = container.tasbihRepository.builtInPresets
    val randomPool: List<TasbihPreset> = container.tasbihRepository.randomGoodDhikrPool

    val state: StateFlow<TasbihStoredState> = container.tasbihRepository.stateFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), TasbihStoredState())

    private var lastResetBackup: Pair<String, Int>? = null
    private var lastRandomResetBackup: Int? = null
    private val randomHistory = ArrayDeque<Int>()

    fun allPresets(stored: TasbihStoredState): List<TasbihPreset> =
        builtInPresets + stored.customPresets

    fun activePreset(stored: TasbihStoredState): TasbihPreset {
        if (stored.randomDhikrMode) {
            return activeRandomDhikr(stored)
        }
        if (stored.fatimahMode) {
            val id = when (stored.fatimahStage % 3) {
                0 -> "subhanallah"
                1 -> "alhamdulillah"
                else -> "allahuakbar"
            }
            val base = builtInPresets.first { it.id == id }
            val target = if (stored.fatimahStage % 3 == 2) 34 else 33
            return base.copy(target = target)
        }
        return allPresets(stored).firstOrNull { it.id == stored.selectedPresetId } ?: builtInPresets.first()
    }

    fun activeRandomDhikr(stored: TasbihStoredState): TasbihPreset {
        val idx = stored.randomDhikrIndex.coerceIn(0, (randomPool.size - 1).coerceAtLeast(0))
        return randomPool[idx]
    }

    fun selectPreset(presetId: String) {
        viewModelScope.launch {
            container.tasbihRepository.updateState {
                it.copy(selectedPresetId = presetId, fatimahMode = false, randomDhikrMode = false)
            }
        }
    }

    fun toggleFatimahMode(enabled: Boolean) {
        viewModelScope.launch {
            container.tasbihRepository.updateState { st ->
                val map = st.countsByPreset.toMutableMap()
                if (enabled) {
                    map["subhanallah"] = 0
                    map["alhamdulillah"] = 0
                    map["allahuakbar"] = 0
                }
                st.copy(
                    fatimahMode = enabled,
                    randomDhikrMode = false,
                    fatimahStage = 0,
                    countsByPreset = map
                )
            }
        }
    }

    fun toggleRandomDhikrMode(enabled: Boolean) {
        randomHistory.clear()
        viewModelScope.launch {
            container.tasbihRepository.updateState { st ->
                val initialIndex = if (enabled) {
                    pickNextRandomIndex(st.randomDhikrIndex, randomPool.size)
                } else {
                    st.randomDhikrIndex
                }
                st.copy(
                    randomDhikrMode = enabled,
                    fatimahMode = false,
                    randomDhikrIndex = initialIndex
                )
            }
        }
    }

    fun increment(active: TasbihPreset) {
        viewModelScope.launch {
            container.tasbihRepository.updateState { st ->
                if (st.randomDhikrMode) {
                    if (randomHistory.size >= 40) randomHistory.removeFirst()
                    randomHistory.addLast(st.randomDhikrIndex)
                    val nextIdx = pickNextRandomIndex(st.randomDhikrIndex, randomPool.size)
                    return@updateState st.copy(
                        randomDhikrIndex = nextIdx,
                        randomSessionCount = st.randomSessionCount + 1,
                        todayTotal = st.todayTotal + 1,
                        lifetimeTotal = st.lifetimeTotal + 1
                    )
                }

                val map = st.countsByPreset.toMutableMap()
                val nextCount = (map[active.id] ?: 0) + 1
                if (st.fatimahMode) {
                    val stageTarget = if (st.fatimahStage % 3 == 2) 34 else 33
                    if (nextCount >= stageTarget) {
                        val nextStage = (st.fatimahStage + 1) % 3
                        val nextId = when (nextStage) {
                            0 -> "subhanallah"
                            1 -> "alhamdulillah"
                            else -> "allahuakbar"
                        }
                        map[active.id] = 0
                        map[nextId] = 0
                        st.copy(
                            countsByPreset = map,
                            fatimahStage = nextStage,
                            todayTotal = st.todayTotal + 1,
                            lifetimeTotal = st.lifetimeTotal + 1
                        )
                    } else {
                        map[active.id] = nextCount
                        st.copy(
                            countsByPreset = map,
                            todayTotal = st.todayTotal + 1,
                            lifetimeTotal = st.lifetimeTotal + 1
                        )
                    }
                } else {
                    map[active.id] = nextCount
                    st.copy(
                        countsByPreset = map,
                        todayTotal = st.todayTotal + 1,
                        lifetimeTotal = st.lifetimeTotal + 1
                    )
                }
            }
        }
    }

    fun undoOne(active: TasbihPreset) {
        viewModelScope.launch {
            container.tasbihRepository.updateState { st ->
                if (st.randomDhikrMode) {
                    if (st.randomSessionCount <= 0) return@updateState st
                    val prevIdx = if (randomHistory.isNotEmpty()) randomHistory.removeLast() else st.randomDhikrIndex
                    return@updateState st.copy(
                        randomDhikrIndex = prevIdx,
                        randomSessionCount = (st.randomSessionCount - 1).coerceAtLeast(0),
                        todayTotal = (st.todayTotal - 1).coerceAtLeast(0),
                        lifetimeTotal = (st.lifetimeTotal - 1L).coerceAtLeast(0L)
                    )
                }

                val cur = st.countsByPreset[active.id] ?: 0
                if (cur <= 0) return@updateState st
                val map = st.countsByPreset.toMutableMap().apply { put(active.id, cur - 1) }
                st.copy(
                    countsByPreset = map,
                    todayTotal = (st.todayTotal - 1).coerceAtLeast(0),
                    lifetimeTotal = (st.lifetimeTotal - 1L).coerceAtLeast(0L)
                )
            }
        }
    }

    fun resetActive(active: TasbihPreset, currentCount: Int, isRandomMode: Boolean) {
        if (isRandomMode) {
            lastRandomResetBackup = currentCount
            randomHistory.clear()
            viewModelScope.launch {
                container.tasbihRepository.updateState { st ->
                    st.copy(randomSessionCount = 0)
                }
            }
            return
        }
        lastResetBackup = active.id to currentCount
        viewModelScope.launch {
            container.tasbihRepository.updateState { st ->
                val map = st.countsByPreset.toMutableMap().apply { put(active.id, 0) }
                st.copy(countsByPreset = map, fatimahStage = 0)
            }
        }
    }

    fun restoreLastReset(isRandomMode: Boolean) {
        if (isRandomMode) {
            val backup = lastRandomResetBackup ?: return
            lastRandomResetBackup = null
            viewModelScope.launch {
                container.tasbihRepository.updateState { st ->
                    st.copy(randomSessionCount = backup)
                }
            }
            return
        }
        val backup = lastResetBackup ?: return
        lastResetBackup = null
        viewModelScope.launch {
            container.tasbihRepository.updateState { st ->
                val map = st.countsByPreset.toMutableMap().apply { put(backup.first, backup.second) }
                st.copy(countsByPreset = map)
            }
        }
    }

    fun updateTarget(active: TasbihPreset, newTarget: Int) {
        viewModelScope.launch {
            container.tasbihRepository.updateState { st ->
                val updatedCustoms = st.customPresets.map {
                    if (it.id == active.id) it.copy(target = newTarget) else it
                }
                st.copy(customPresets = updatedCustoms)
            }
        }
    }

    fun addCustomPreset(arabic: String, translit: String, translation: String, target: Int) {
        val trimmedAr = arabic.trim()
        if (trimmedAr.isEmpty()) return
        val newPreset = TasbihPreset(
            id = "custom_${UUID.randomUUID().toString().take(8)}",
            arabic = trimmedAr,
            transliteration = translit.trim(),
            translationEn = translation.trim(),
            target = target.coerceAtLeast(0),
            isCustom = true
        )
        viewModelScope.launch {
            container.tasbihRepository.updateState { st ->
                st.copy(
                    customPresets = st.customPresets + newPreset,
                    selectedPresetId = newPreset.id,
                    fatimahMode = false,
                    randomDhikrMode = false
                )
            }
        }
    }

    fun deleteCustomPreset(presetId: String) {
        viewModelScope.launch {
            container.tasbihRepository.updateState { st ->
                val remaining = st.customPresets.filterNot { it.id == presetId }
                val nextSelected = if (st.selectedPresetId == presetId) "subhanallah" else st.selectedPresetId
                st.copy(customPresets = remaining, selectedPresetId = nextSelected)
            }
        }
    }

    companion object {
        fun pickNextRandomIndex(
            currentIndex: Int,
            poolSize: Int,
            random: Random = Random.Default
        ): Int {
            if (poolSize <= 1) return 0
            val offset = random.nextInt(1, poolSize)
            return ((currentIndex.coerceAtLeast(0) + offset) % poolSize)
        }
    }

    class Factory(private val container: AppContainer) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T = TasbihViewModel(container) as T
    }
}
