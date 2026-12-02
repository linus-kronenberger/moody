package org.moody.project.habit

import kotlinx.serialization.Serializable

@Serializable
enum class HabitAccent(val label: String) {
    OCEAN("Ozean"),
    EMERALD("Smaragd"),
    VIOLET("Violett"),
    ROSE("Rosé"),
    AMBER("Bernstein"),
    SKY("Himmel"),
}

@Serializable
data class Habit(
    val id: String,
    val title: String,
    val emoji: String = "✨",
    val accent: HabitAccent = HabitAccent.OCEAN,
    val completionsByDay: Map<Long, Int> = emptyMap(),
) {
    fun countOnDay(epochDay: Long): Int = completionsByDay[epochDay] ?: 0

    fun weeklyCount(week: CurrentWeek): Int =
        week.days.sumOf { day -> countOnDay(day.epochDay) }

    fun completedDaysInWeek(week: CurrentWeek): Int =
        week.days.count { day -> countOnDay(day.epochDay) > 0 }
}

fun sampleHabits(todayEpochDay: Long): List<Habit> {
    val week = CurrentWeek.containing(todayEpochDay)
    val mon = week.days[0].epochDay
    val tue = week.days[1].epochDay
    val wed = week.days[2].epochDay
    val thu = week.days[3].epochDay
    return listOf(
        Habit(
            id = "habit-meditation",
            title = "Morgen-Meditation",
            emoji = "🧘",
            accent = HabitAccent.VIOLET,
            completionsByDay = buildMap {
                put(mon, 1)
                put(tue, 1)
                if (wed <= todayEpochDay) put(wed, 1)
                if (thu <= todayEpochDay) put(thu, 1)
            },
        ),
        Habit(
            id = "habit-water",
            title = "2L Wasser trinken",
            emoji = "💧",
            accent = HabitAccent.OCEAN,
            completionsByDay = buildMap {
                put(mon, 2)
                put(tue, 1)
                if (wed <= todayEpochDay) put(wed, 2)
            },
        ),
        Habit(
            id = "habit-reading",
            title = "20 Min. Lesen",
            emoji = "📖",
            accent = HabitAccent.EMERALD,
            completionsByDay = buildMap {
                put(mon, 1)
                if (wed <= todayEpochDay) put(wed, 1)
            },
        ),
        Habit(
            id = "habit-walk",
            title = "Abendspaziergang",
            emoji = "🌿",
            accent = HabitAccent.AMBER,
            completionsByDay = buildMap {
                put(tue, 1)
            },
        ),
    )
}
