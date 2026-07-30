package com.hedgehog.hydrate.data.repository

import android.net.Uri
import com.hedgehog.hydrate.data.local.LocalWaterStore
import com.hedgehog.hydrate.data.local.MascotImageStore
import com.hedgehog.hydrate.data.model.WaterData
import com.hedgehog.hydrate.data.model.addCustomPreset
import com.hedgehog.hydrate.data.model.createEntry
import com.hedgehog.hydrate.data.model.deleteEntry
import com.hedgehog.hydrate.data.model.removePreset
import com.hedgehog.hydrate.data.model.updateEntry
import com.hedgehog.hydrate.data.model.updateGoal
import com.hedgehog.hydrate.data.model.withCustomMascot
import com.hedgehog.hydrate.domain.EncouragementProvider
import com.hedgehog.hydrate.domain.EncouragementResult
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WaterRepository @Inject constructor(
    private val localStore: LocalWaterStore,
    private val mascotImageStore: MascotImageStore,
    private val encouragementProvider: EncouragementProvider,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _waterData = MutableStateFlow(WaterData.empty())
    val waterData: StateFlow<WaterData> = _waterData.asStateFlow()

    private val _lastEncouragement = MutableStateFlow<EncouragementResult?>(null)
    val lastEncouragement: StateFlow<EncouragementResult?> = _lastEncouragement.asStateFlow()

    init {
        scope.launch {
            localStore.waterData.collectLatest { cached ->
                _waterData.value = cached
            }
        }
    }

    suspend fun initialize() {
        val local = localStore.read()
        if (local.entries.isEmpty() && local.presets == WaterData.defaultPresets()) {
            localStore.save(WaterData.empty())
        }
    }

    suspend fun logDrink(oz: Int): EncouragementResult {
        val before = _waterData.value
        val after = before.createEntry(oz)
        localStore.save(after)
        _waterData.value = after

        val encouragement = encouragementProvider.forLog(before, after)
        _lastEncouragement.value = encouragement
        return encouragement
    }

    suspend fun updateEntry(entryId: String, oz: Int) {
        val updated = _waterData.value.updateEntry(entryId, oz)
        localStore.save(updated)
        _waterData.value = updated
    }

    suspend fun deleteEntry(entryId: String) {
        val updated = _waterData.value.deleteEntry(entryId)
        localStore.save(updated)
        _waterData.value = updated
    }

    suspend fun updateDailyGoal(goalOz: Int) {
        val updated = _waterData.value.updateGoal(goalOz)
        localStore.save(updated)
        _waterData.value = updated
    }

    suspend fun addCustomPreset(label: String, oz: Int) {
        val updated = _waterData.value.addCustomPreset(label, oz)
        localStore.save(updated)
        _waterData.value = updated
    }

    suspend fun removeCustomPreset(presetId: String) {
        val updated = _waterData.value.removePreset(presetId)
        localStore.save(updated)
        _waterData.value = updated
    }

    suspend fun setCustomMascot(uri: Uri) {
        val path = mascotImageStore.saveFromUri(uri)
        val updated = _waterData.value.withCustomMascot(path)
        localStore.save(updated)
        _waterData.value = updated
    }

    suspend fun clearCustomMascot() {
        mascotImageStore.clear()
        val updated = _waterData.value.withCustomMascot(null)
        localStore.save(updated)
        _waterData.value = updated
    }

    fun clearEncouragement() {
        _lastEncouragement.value = null
    }
}
