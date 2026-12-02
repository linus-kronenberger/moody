package org.moody.project.habit

import android.content.Context
import kotlinx.serialization.json.Json
import java.io.File

private var appContextRef: Context? = null

fun initAndroidHabitStorage(context: Context) {
    appContextRef = context.applicationContext
}

private val habitJson = Json {
    ignoreUnknownKeys = true
    encodeDefaults = true
}

actual fun createHabitStorage(): HabitStorage {
    val context = appContextRef ?: return InMemoryHabitStorage()
    val file = File(context.filesDir, "moody_habits_v1.json")
    return object : HabitStorage {
        override fun load(): List<Habit>? {
            if (!file.exists()) return null
            return runCatching {
                habitJson.decodeFromString<List<Habit>>(file.readText())
            }.getOrNull()
        }

        override fun save(habits: List<Habit>) {
            runCatching {
                file.writeText(habitJson.encodeToString(habits))
            }
        }
    }
}
