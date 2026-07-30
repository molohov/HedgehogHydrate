package com.hedgehog.hydrate.ui.home

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hedgehog.hydrate.data.model.DayTotal
import com.hedgehog.hydrate.data.model.WaterData
import com.hedgehog.hydrate.data.model.WaterEntry
import com.hedgehog.hydrate.data.model.WaterPreset
import com.hedgehog.hydrate.data.model.entriesForDay
import com.hedgehog.hydrate.data.model.goalProgressPercent
import com.hedgehog.hydrate.data.model.rollingSevenDayTotals
import com.hedgehog.hydrate.data.model.todayTotal
import com.hedgehog.hydrate.data.repository.WaterRepository
import com.hedgehog.hydrate.domain.EncouragementProvider
import com.hedgehog.hydrate.domain.EncouragementResult
import com.hedgehog.hydrate.domain.MascotMood
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

data class HomeUiState(
    val todayOz: Int = 0,
    val goalOz: Int = 64,
    val progressPercent: Int = 0,
    val remainingOz: Int = 64,
    val presets: List<WaterPreset> = WaterData.defaultPresets(),
    val todayEntries: List<WaterEntry> = emptyList(),
    val sevenDayTotals: List<DayTotal> = WaterData.empty().rollingSevenDayTotals(),
    val encouragement: EncouragementResult? = null,
    val mascotMood: MascotMood = MascotMood.Idle,
    val customMascotPath: String? = null,
    val snackbarMessage: String? = null,
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: WaterRepository,
    private val encouragementProvider: EncouragementProvider,
) : ViewModel() {

    private val snackbarMessage = MutableStateFlow<String?>(null)

    val uiState: StateFlow<HomeUiState> = combine(
        repository.waterData,
        repository.lastEncouragement,
        snackbarMessage,
    ) { data, encouragement, snackbar ->
        val today = data.todayTotal()
        val goal = data.dailyGoalOz
        val mood = encouragement?.mood ?: encouragementProvider.mascotMoodForProgress(data)
        HomeUiState(
            todayOz = today,
            goalOz = goal,
            progressPercent = data.goalProgressPercent(),
            remainingOz = (goal - today).coerceAtLeast(0),
            presets = data.presets,
            todayEntries = data.entriesForDay(LocalDate.now()),
            sevenDayTotals = data.rollingSevenDayTotals(),
            encouragement = encouragement,
            mascotMood = mood,
            customMascotPath = data.customMascotPath,
            snackbarMessage = snackbar,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HomeUiState(),
    )

    fun logDrink(oz: Int) {
        viewModelScope.launch {
            val result = repository.logDrink(oz)
            snackbarMessage.value = result.message
        }
    }

    fun updateEntry(entryId: String, oz: Int) {
        viewModelScope.launch {
            repository.updateEntry(entryId, oz)
            snackbarMessage.value = "Updated to $oz oz"
        }
    }

    fun deleteEntry(entryId: String) {
        viewModelScope.launch {
            repository.deleteEntry(entryId)
            snackbarMessage.value = "Drink removed"
        }
    }

    fun setCustomMascot(uri: Uri) {
        viewModelScope.launch {
            runCatching { repository.setCustomMascot(uri) }
                .onSuccess { snackbarMessage.value = "Hedgehog picture updated" }
                .onFailure { snackbarMessage.value = "Couldn't import that picture" }
        }
    }

    fun clearSnackbar() {
        snackbarMessage.value = null
        repository.clearEncouragement()
    }
}
