package org.moody.project

import org.moody.project.habit.CurrentWeek
import org.moody.project.habit.HabitAccent
import org.moody.project.habit.HabitStore
import org.moody.project.habit.InMemoryHabitStorage
import org.moody.project.habit.SimpleDate
import org.moody.project.habit.Weekday
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class HabitTrackerTest {

    @Test
    fun currentWeekAlwaysRunsMondayToSunday() {
        // 2026-12-02 is a Wednesday
        val wednesdayEpoch = SimpleDate.toEpochDay(2026, 12, 2)
        val week = CurrentWeek.containing(wednesdayEpoch)

        assertEquals(7, week.days.size)
        assertEquals(Weekday.MONDAY, week.days.first().weekday)
        assertEquals(Weekday.SUNDAY, week.days.last().weekday)
        assertEquals(30, week.monday.dayOfMonth)
        assertEquals(11, week.monday.month)
        assertEquals(6, week.sunday.dayOfMonth)
        assertEquals(12, week.sunday.month)
        assertTrue(week.days[2].isToday)
        assertEquals("Mo, 30. Nov – So, 6. Dez", week.formattedRange())
    }

    @Test
    fun addToggleIncrementAndDeleteHabitsUpdatesWeeklyCounts() {
        val today = SimpleDate.toEpochDay(2026, 12, 2) // Wednesday
        val storage = InMemoryHabitStorage()
        val store = HabitStore(
            todayEpochDay = today,
            storage = storage,
            initialHabits = emptyList(),
        )

        assertNull(store.addHabit("   "))
        assertEquals(0, store.habits.size)

        val habit = store.addHabit(
            title = "Morgen-Meditation",
            emoji = "🧘",
            accent = HabitAccent.VIOLET,
        )!!
        assertEquals(1, store.habits.size)
        assertEquals(0, store.totalWeeklyCheckIns())

        // Toggle Monday and Tuesday on
        val monday = store.currentWeek.days[0].epochDay
        val tuesday = store.currentWeek.days[1].epochDay
        store.toggleDay(habit.id, monday)
        store.toggleDay(habit.id, tuesday)
        assertEquals(2, store.habits.first().weeklyCount(store.currentWeek))

        // Increment today twice
        store.incrementDay(habit.id, today)
        store.incrementDay(habit.id, today)
        assertEquals(4, store.habits.first().weeklyCount(store.currentWeek))
        assertEquals(2, store.habits.first().countOnDay(today))
        assertEquals(4, store.totalWeeklyCheckIns())

        // Toggle Monday off
        store.toggleDay(habit.id, monday)
        assertEquals(3, store.habits.first().weeklyCount(store.currentWeek))

        // Persisted in storage
        assertEquals(1, storage.load()?.size)

        // Delete routine
        store.deleteHabit(habit.id)
        assertEquals(0, store.habits.size)
        assertEquals(0, store.totalWeeklyCheckIns())
    }
}
