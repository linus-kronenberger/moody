package org.moody.project.habit

import java.util.Calendar

actual fun currentEpochDay(): Long {
    val cal = Calendar.getInstance()
    return SimpleDate.toEpochDay(
        year = cal.get(Calendar.YEAR),
        month = cal.get(Calendar.MONTH) + 1,
        dayOfMonth = cal.get(Calendar.DAY_OF_MONTH),
    )
}
