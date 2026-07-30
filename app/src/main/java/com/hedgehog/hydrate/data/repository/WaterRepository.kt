package com.hedgehog.hydrate.data.repository

import com.hedgehog.hydrate.data.auth.GoogleAuthManager
import com.hedgehog.hydrate.data.drive.DriveDataSource
import com.hedgehog.hydrate.data.local.LocalWaterStore
import com.hedgehog.hydrate.data.model.WaterData
import com.hedgehog.hydrate.data.model.addCustomPreset
import com.hedgehog.hydrate.data.model.createEntry
import com.hedgehog.hydrate.data.model.removePreset
import com.hedgehog.hydrate.data.model.updateGoal
import com.hedgehog.hydrate.domain.EncouragementProvider
import com.hedgehog.hydrate.domain.EncouragementResult
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject
import javax.inject.Singleton

sealed class SyncStatus {
    data object Idle : SyncStatus()
    data object Syncing : SyncStatus()
    data class Error(val message: String) : SyncStatus()
    data object Success : SyncStatus()
}

@Singleton
class WaterRepository @Inject constructor(
    private val localStore: LocalWaterStore,
    private val driveDataSource: DriveDataSource,
    private val authManager: GoogleAuthManager,
    private val encouragementProvider: EncouragementProvider,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val syncMutex = Mutex()

    private val _waterData = MutableStateFlow(WaterData.empty())
    val waterData: StateFlow<WaterData> = _waterData.asStateFlow()

    private val _syncStatus = MutableStateFlow<SyncStatus>(SyncStatus.Idle)
    val syncStatus: StateFlow<SyncStatus> = _syncStatus.asStateFlow()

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
        authManager.refreshSignedInAccount()
        if (authManager.isSignedIn()) {
            syncFromDrive()
        } else {
            val local = localStore.read()
            if (local.entries.isEmpty() && local.presets == WaterData.defaultPresets()) {
                localStore.save(WaterData.empty())
            }
        }
    }

    suspend fun syncFromDrive() {
        if (!authManager.isSignedIn()) return
        syncMutex.withLock {
            _syncStatus.value = SyncStatus.Syncing
            val result = driveDataSource.readData()
            result.fold(
                onSuccess = { remote ->
                    if (remote != null) {
                        localStore.save(remote, markPendingSync = false)
                        _waterData.value = remote
                    } else {
                        val local = localStore.read()
                        _waterData.value = local
                        driveDataSource.writeData(local)
                        localStore.setPendingSync(false)
                    }
                    _syncStatus.value = SyncStatus.Success
                },
                onFailure = { error ->
                    _syncStatus.value = SyncStatus.Error(error.message ?: "Sync failed")
                },
            )
        }
    }

    suspend fun logDrink(oz: Int): EncouragementResult {
        val before = _waterData.value
        val after = before.createEntry(oz)
        localStore.save(after, markPendingSync = true)
        _waterData.value = after

        val encouragement = encouragementProvider.forLog(before, after)
        _lastEncouragement.value = encouragement

        uploadIfSignedIn()
        return encouragement
    }

    suspend fun updateDailyGoal(goalOz: Int) {
        val updated = _waterData.value.updateGoal(goalOz)
        localStore.save(updated, markPendingSync = true)
        _waterData.value = updated
        uploadIfSignedIn()
    }

    suspend fun addCustomPreset(label: String, oz: Int) {
        val updated = _waterData.value.addCustomPreset(label, oz)
        localStore.save(updated, markPendingSync = true)
        _waterData.value = updated
        uploadIfSignedIn()
    }

    suspend fun removeCustomPreset(presetId: String) {
        val updated = _waterData.value.removePreset(presetId)
        localStore.save(updated, markPendingSync = true)
        _waterData.value = updated
        uploadIfSignedIn()
    }

    suspend fun flushPendingSync() {
        if (!authManager.isSignedIn()) return
        uploadIfSignedIn(force = true)
    }

    private suspend fun uploadIfSignedIn(force: Boolean = false) {
        if (!authManager.isSignedIn()) return
        syncMutex.withLock {
            val pending = localStore.pendingSync.first()
            if (!force && !pending) return
            _syncStatus.value = SyncStatus.Syncing
            val snapshot = _waterData.value
            val result = driveDataSource.writeData(snapshot)
            result.fold(
                onSuccess = {
                    localStore.setPendingSync(false)
                    _syncStatus.value = SyncStatus.Success
                },
                onFailure = { error ->
                    localStore.setPendingSync(true)
                    _syncStatus.value = SyncStatus.Error(error.message ?: "Upload failed")
                },
            )
        }
    }

    fun clearEncouragement() {
        _lastEncouragement.value = null
    }
}
