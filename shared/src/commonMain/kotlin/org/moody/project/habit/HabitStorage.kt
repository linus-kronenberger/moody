package org.moody.project.habit

interface HabitStorage {
    fun load(): List<Habit>?
    fun save(habits: List<Habit>)
}

class InMemoryHabitStorage(
    private var cached: List<Habit>? = null,
) : HabitStorage {
    override fun load(): List<Habit>? = cached
    override fun save(habits: List<Habit>) {
        cached = habits
    }
}

expect fun createHabitStorage(): HabitStorage
