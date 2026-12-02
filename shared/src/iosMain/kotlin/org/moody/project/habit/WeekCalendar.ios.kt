package org.moody.project.habit

import platform.Foundation.NSCalendar
import platform.Foundation.NSCalendarUnitDay
import platform.Foundation.NSCalendarUnitMonth
import platform.Foundation.NSCalendarUnitYear
import platform.Foundation.NSDate

actual fun currentEpochDay(): Long {
    val calendar = NSCalendar.currentCalendar
    val now = NSDate()
    val components = calendar.components(
        NSCalendarUnitYear or NSCalendarUnitMonth or NSCalendarUnitDay,
        fromDate = now,
    )
    return SimpleDate.toEpochDay(
        year = components.year.toInt(),
        month = components.month.toInt(),
        dayOfMonth = components.day.toInt(),
    )
}
