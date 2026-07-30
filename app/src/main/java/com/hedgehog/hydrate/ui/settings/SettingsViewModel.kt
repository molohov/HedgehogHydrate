package com.hedgehog.hydrate.ui.settings

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hedgehog.hydrate.data.model.WaterPreset
import com.hedgehog.hydrate.data.repository.WaterRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SettingsUiState(
    val dailyGoalOz: Int = 64,
    val presets: List<WaterPreset> = emptyList(),
    val customMascotPath: String? = null,
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val repository: WaterRepository,
) : ViewModel() {

    val uiState = repository.waterData.map { data ->
        SettingsUiState(
            dailyGoalOz = data.dailyGoalOz,
            presets = data.presets,
            customMascotPath = data.customMascotPath,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SettingsUiState(),
    )

    fun updateGoal(goalText: String) {
        val goal = goalText.toIntOrNull() ?: return
        if (goal < 1) return
        viewModelScope.launch {
            repository.updateDailyGoal(goal)
        }
    }

    fun addPreset(label: String, ozText: String) {
        val oz = ozText.toIntOrNull() ?: return
        if (label.isBlank() || oz < 1) return
        viewModelScope.launch {
            repository.addCustomPreset(label, oz)
        }
    }

    fun removePreset(presetId: String) {
        viewModelScope.launch {
            repository.removeCustomPreset(presetId)
        }
    }

    fun setCustomMascot(uri: Uri) {
        viewModelScope.launch {
            runCatching { repository.setCustomMascot(uri) }
        }
    }

    fun clearCustomMascot() {
        viewModelScope.launch {
            repository.clearCustomMascot()
        }
    }
}
