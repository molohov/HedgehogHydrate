package com.hedgehog.hydrate.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.hedgehog.hydrate.data.model.WaterData
import com.squareup.moshi.Moshi
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.waterDataStore: DataStore<Preferences> by preferencesDataStore(name = "water_cache")

@Singleton
class LocalWaterStore @Inject constructor(
    @ApplicationContext private val context: Context,
    private val moshi: Moshi,
) {
    private val dataKey = stringPreferencesKey("water_json")
    private val pendingSyncKey = stringPreferencesKey("pending_sync")
    private val adapter = moshi.adapter(WaterData::class.java)

    val waterData: Flow<WaterData> = context.waterDataStore.data.map { prefs ->
        prefs[dataKey]?.let { json ->
            runCatching { adapter.fromJson(json) }.getOrNull()
        } ?: WaterData.empty()
    }

    val pendingSync: Flow<Boolean> = context.waterDataStore.data.map { prefs ->
        prefs[pendingSyncKey] == "true"
    }

    suspend fun read(): WaterData {
        return waterData.first()
    }

    suspend fun save(data: WaterData, markPendingSync: Boolean = false) {
        context.waterDataStore.edit { prefs ->
            prefs[dataKey] = adapter.toJson(data)
            if (markPendingSync) {
                prefs[pendingSyncKey] = "true"
            } else {
                prefs.remove(pendingSyncKey)
            }
        }
    }

    suspend fun setPendingSync(pending: Boolean) {
        context.waterDataStore.edit { prefs ->
            if (pending) {
                prefs[pendingSyncKey] = "true"
            } else {
                prefs.remove(pendingSyncKey)
            }
        }
    }

    suspend fun clear() {
        context.waterDataStore.edit { it.clear() }
    }
}
