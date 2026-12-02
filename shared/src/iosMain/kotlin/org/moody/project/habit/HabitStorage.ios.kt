package org.moody.project.habit

import kotlinx.serialization.json.Json
import platform.Foundation.NSUserDefaults

private const val HABITS_STORAGE_KEY = "moody_habits_v1"

private val habitJson = Json {
    ignoreUnknownKeys = true
    encodeDefaults = true
}

actual fun createHabitStorage(): HabitStorage = object : HabitStorage {
    override fun load(): List<Habit>? {
        val raw = NSUserDefaults.standardUserDefaults.stringForKey(HABITS_STORAGE_KEY) ?: return null
        return runCatching {
            habitJson.decodeFromString<List<Habit>>(raw)
        }.getOrNull()
    }

    override fun save(habits: List<Habit>) {
        runCatching {
            val encoded = habitJson.encodeToString(habits)
            NSUserDefaults.standardUserDefaults.setObject(encoded, forKey = HABITS_STORAGE_KEY)
        }
    }
}
