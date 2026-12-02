package org.moody.project.habit

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

class HabitStore(
    val todayEpochDay: Long = currentEpochDay(),
    private val storage: HabitStorage = createHabitStorage(),
    initialHabits: List<Habit>? = null,
) {
    val currentWeek: CurrentWeek = CurrentWeek.containing(todayEpochDay)

    var habits by mutableStateOf(
        initialHabits ?: storage.load() ?: sampleHabits(todayEpochDay)
    )
        private set

    private var nextIdCounter = habits.size + 1

    fun addHabit(
        title: String,
        emoji: String = "✨",
        accent: HabitAccent = HabitAccent.OCEAN,
    ): Habit? {
        val trimmed = title.trim()
        if (trimmed.isEmpty()) return null
        val habit = Habit(
            id = "habit-${todayEpochDay}-${nextIdCounter++}",
            title = trimmed,
            emoji = emoji,
            accent = accent,
        )
        updateHabits(listOf(habit) + habits)
        return habit
    }

    /**
     * Toggles a specific day in the current week:
     * 0 -> 1, or any positive count -> 0.
     */
    fun toggleDay(habitId: String, epochDay: Long) {
        updateHabits(
            habits.map { habit ->
                if (habit.id != habitId) return@map habit
                val updated = habit.completionsByDay.toMutableMap()
                val current = updated[epochDay] ?: 0
                if (current > 0) {
                    updated.remove(epochDay)
                } else {
                    updated[epochDay] = 1
                }
                habit.copy(completionsByDay = updated)
            }
        )
    }

    /**
     * Increments completion count for a specific day (defaults to today).
     */
    fun incrementDay(habitId: String, epochDay: Long = todayEpochDay) {
        updateHabits(
            habits.map { habit ->
                if (habit.id != habitId) return@map habit
                val updated = habit.completionsByDay.toMutableMap()
                updated[epochDay] = (updated[epochDay] ?: 0) + 1
                habit.copy(completionsByDay = updated)
            }
        )
    }

    fun deleteHabit(habitId: String) {
        updateHabits(habits.filterNot { it.id == habitId })
    }

    fun totalWeeklyCheckIns(): Int =
        habits.sumOf { it.weeklyCount(currentWeek) }

    fun dailyTotalsInWeek(): List<Pair<WeekDayInfo, Int>> =
        currentWeek.days.map { day ->
            day to habits.sumOf { it.countOnDay(day.epochDay) }
        }

    private fun updateHabits(newList: List<Habit>) {
        habits = newList
        storage.save(newList)
    }
}
