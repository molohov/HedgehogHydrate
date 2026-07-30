package com.hedgehog.hydrate.data.model

import com.squareup.moshi.JsonClass
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.util.UUID

@JsonClass(generateAdapter = true)
data class WaterPreset(
    val id: String,
    val label: String,
    val oz: Int,
    val builtin: Boolean = false,
)

@JsonClass(generateAdapter = true)
data class WaterEntry(
    val id: String,
    val timestamp: String,
    val oz: Int,
    val day: String,
)

@JsonClass(generateAdapter = true)
data class WaterData(
    val version: Int = 1,
    val dailyGoalOz: Int = 64,
    val presets: List<WaterPreset> = defaultPresets(),
    val entries: List<WaterEntry> = emptyList(),
    /** Absolute path to a user-imported mascot image, or null for the default drawing. */
    val customMascotPath: String? = null,
) {
    companion object {
        fun defaultPresets(): List<WaterPreset> = listOf(
            WaterPreset("preset-3oz", "3 oz", 3, builtin = true),
            WaterPreset("preset-8oz", "8 oz", 8, builtin = true),
            WaterPreset("preset-10oz", "10 oz", 10, builtin = true),
            WaterPreset("preset-12oz", "12 oz", 12, builtin = true),
        )

        fun empty(): WaterData = WaterData()
    }
}

data class DayTotal(
    val day: LocalDate,
    val totalOz: Int,
    val label: String,
)

fun WaterData.totalForDay(day: LocalDate, zoneId: ZoneId = ZoneId.systemDefault()): Int {
    val key = day.toString()
    return entries.filter { it.day == key }.sumOf { it.oz }
}

fun WaterData.todayTotal(zoneId: ZoneId = ZoneId.systemDefault()): Int {
    return totalForDay(LocalDate.now(zoneId), zoneId)
}

fun WaterData.entriesForDay(day: LocalDate, zoneId: ZoneId = ZoneId.systemDefault()): List<WaterEntry> =
    entries.filter { it.day == day.toString() }
        .sortedByDescending { it.timestamp }

fun WaterData.rollingSevenDayTotals(zoneId: ZoneId = ZoneId.systemDefault()): List<DayTotal> {
    val today = LocalDate.now(zoneId)
    return (6 downTo 0).map { offset ->
        val day = today.minusDays(offset.toLong())
        val total = totalForDay(day, zoneId)
        val label = when (offset) {
            0 -> "Today"
            1 -> "Yesterday"
            else -> day.dayOfWeek.name.take(3).lowercase().replaceFirstChar { it.uppercase() }
        }
        DayTotal(day = day, totalOz = total, label = label)
    }
}

fun WaterData.createEntry(oz: Int, zoneId: ZoneId = ZoneId.systemDefault()): WaterData {
    val now = Instant.now()
    val day = LocalDate.ofInstant(now, zoneId)
    val entry = WaterEntry(
        id = UUID.randomUUID().toString(),
        timestamp = now.toString(),
        oz = oz,
        day = day.toString(),
    )
    return copy(entries = entries + entry)
}

fun WaterData.updateEntry(entryId: String, oz: Int): WaterData {
    val clamped = oz.coerceAtLeast(1)
    if (entries.none { it.id == entryId }) return this
    return copy(
        entries = entries.map { entry ->
            if (entry.id == entryId) entry.copy(oz = clamped) else entry
        },
    )
}

fun WaterData.deleteEntry(entryId: String): WaterData {
    if (entries.none { it.id == entryId }) return this
    return copy(entries = entries.filterNot { it.id == entryId })
}

fun WaterData.updateGoal(goalOz: Int): WaterData {
    return copy(dailyGoalOz = goalOz.coerceAtLeast(1))
}

fun WaterData.addCustomPreset(label: String, oz: Int): WaterData {
    val preset = WaterPreset(
        id = UUID.randomUUID().toString(),
        label = label.trim(),
        oz = oz.coerceAtLeast(1),
        builtin = false,
    )
    return copy(presets = presets + preset)
}

fun WaterData.removePreset(presetId: String): WaterData {
    val preset = presets.find { it.id == presetId } ?: return this
    if (preset.builtin) return this
    return copy(presets = presets.filterNot { it.id == presetId })
}

fun WaterData.withCustomMascot(path: String?): WaterData {
    return copy(customMascotPath = path)
}

fun WaterData.goalProgressPercent(zoneId: ZoneId = ZoneId.systemDefault()): Int {
    if (dailyGoalOz <= 0) return 0
    val percent = (todayTotal(zoneId).toFloat() / dailyGoalOz.toFloat()) * 100f
    return percent.coerceAtMost(999f).toInt()
}
