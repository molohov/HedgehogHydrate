package com.hedgehog.hydrate.domain

import com.hedgehog.hydrate.data.model.WaterData
import com.hedgehog.hydrate.data.model.goalProgressPercent
import com.hedgehog.hydrate.data.model.todayTotal
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.random.Random

enum class MascotMood {
    Idle,
    HappySip,
    GoalReached,
}

data class EncouragementResult(
    val message: String,
    val mood: MascotMood,
)

@Singleton
class EncouragementProvider @Inject constructor() {
    private val generalMessages = listOf(
        "Sip sip! You're doing great!",
        "My quills are proud of you!",
        "Hydration high-five!",
        "Another splash closer to your goal!",
        "Tiny sips, big hedgehog energy!",
        "Glug glug — keep it up!",
    )

    private val firstSipMessages = listOf(
        "First sip of the day! Let's go!",
        "Day started with a drink — I like your style!",
        "Morning sip unlocked!",
    )

    private val halfwayMessages = listOf(
        "Halfway there! You're blooming!",
        "50% done — my spines are sparkling!",
        "Midway milestone! Keep sipping!",
    )

    private val goalMessages = listOf(
        "Goal reached! Best hedgehog ever!",
        "You did it! Time for a happy hedgehog dance!",
        "Daily goal crushed — I'm doing a little roll!",
    )

    fun forLog(before: WaterData, after: WaterData): EncouragementResult {
        val beforeTotal = before.todayTotal()
        val afterTotal = after.todayTotal()
        val goal = after.dailyGoalOz

        val mood = when {
            afterTotal >= goal -> MascotMood.GoalReached
            else -> MascotMood.HappySip
        }

        val message = when {
            beforeTotal == 0 && afterTotal > 0 -> firstSipMessages.random()
            beforeTotal < goal / 2 && afterTotal >= goal / 2 && afterTotal < goal -> halfwayMessages.random()
            afterTotal >= goal -> goalMessages.random()
            else -> generalMessages.random()
        }

        return EncouragementResult(message = message, mood = mood)
    }

    fun mascotMoodForProgress(data: WaterData): MascotMood {
        val total = data.todayTotal()
        val goal = data.dailyGoalOz
        return when {
            total >= goal -> MascotMood.GoalReached
            total > 0 -> MascotMood.Idle
            else -> MascotMood.Idle
        }
    }

    private fun <T> List<T>.random(): T = this[Random.nextInt(size)]
}
