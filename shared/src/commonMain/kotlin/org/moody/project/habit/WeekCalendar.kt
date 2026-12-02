package org.moody.project.habit

enum class Weekday(
    val shortLabel: String,
    val fullLabel: String,
    val isoIndex: Int, // 0 = Monday .. 6 = Sunday
) {
    MONDAY("Mo", "Montag", 0),
    TUESDAY("Di", "Dienstag", 1),
    WEDNESDAY("Mi", "Mittwoch", 2),
    THURSDAY("Do", "Donnerstag", 3),
    FRIDAY("Fr", "Freitag", 4),
    SATURDAY("Sa", "Samstag", 5),
    SUNDAY("So", "Sonntag", 6),
    ;

    companion object {
        fun fromEpochDay(epochDay: Long): Weekday {
            // 1970-01-01 was a Thursday (isoIndex = 3)
            val index = (((epochDay + 3) % 7 + 7) % 7).toInt()
            return entries[index]
        }
    }
}

data class SimpleDate(
    val year: Int,
    val month: Int,
    val dayOfMonth: Int,
    val epochDay: Long,
) {
    val weekday: Weekday
        get() = Weekday.fromEpochDay(epochDay)

    fun shortGermanDate(): String = "$dayOfMonth. ${monthShortName(month)}"

    companion object {
        /**
         * Converts days since 1970-01-01 to Gregorian (year, month, day)
         * using Howard Hinnant's civil-from-days algorithm.
         */
        fun fromEpochDay(epochDay: Long): SimpleDate {
            val z = epochDay + 719468L
            val era = (if (z >= 0) z else z - 146096L) / 146097L
            val doe = z - era * 146097L
            val yoe = (doe - doe / 1460L + doe / 36524L - doe / 146096L) / 365L
            val y = yoe + era * 400L
            val doy = doe - (365L * yoe + yoe / 4L - yoe / 100L)
            val mp = (5L * doy + 2L) / 153L
            val d = doy - (153L * mp + 2L) / 5L + 1L
            val m = mp + (if (mp < 10L) 3L else -9L)
            val year = (y + (if (m <= 2L) 1L else 0L)).toInt()
            return SimpleDate(
                year = year,
                month = m.toInt(),
                dayOfMonth = d.toInt(),
                epochDay = epochDay,
            )
        }

        fun toEpochDay(year: Int, month: Int, dayOfMonth: Int): Long {
            val y = year.toLong() - if (month <= 2) 1L else 0L
            val era = (if (y >= 0) y else y - 399L) / 400L
            val yoe = y - era * 400L
            val m = month.toLong()
            val doy = (153L * (m + if (m > 2) -3L else 9L) + 2L) / 5L + dayOfMonth.toLong() - 1L
            val doe = yoe * 365L + yoe / 4L - yoe / 100L + doy
            return era * 146097L + doe - 719468L
        }

        private fun monthShortName(month: Int): String = when (month) {
            1 -> "Jan"
            2 -> "Feb"
            3 -> "Mär"
            4 -> "Apr"
            5 -> "Mai"
            6 -> "Jun"
            7 -> "Jul"
            8 -> "Aug"
            9 -> "Sep"
            10 -> "Okt"
            11 -> "Nov"
            12 -> "Dez"
            else -> ""
        }
    }
}

data class WeekDayInfo(
    val date: SimpleDate,
    val isToday: Boolean,
    val isFuture: Boolean,
) {
    val weekday: Weekday get() = date.weekday
    val epochDay: Long get() = date.epochDay
}

data class CurrentWeek(
    val days: List<WeekDayInfo>,
    val todayEpochDay: Long,
) {
    val monday: SimpleDate get() = days.first().date
    val sunday: SimpleDate get() = days.last().date

    fun formattedRange(): String =
        "${monday.weekday.shortLabel}, ${monday.shortGermanDate()} – ${sunday.weekday.shortLabel}, ${sunday.shortGermanDate()}"

    companion object {
        fun containing(todayEpochDay: Long): CurrentWeek {
            val todayWeekday = Weekday.fromEpochDay(todayEpochDay)
            val mondayEpochDay = todayEpochDay - todayWeekday.isoIndex.toLong()
            val days = (0L..6L).map { offset ->
                val day = mondayEpochDay + offset
                WeekDayInfo(
                    date = SimpleDate.fromEpochDay(day),
                    isToday = day == todayEpochDay,
                    isFuture = day > todayEpochDay,
                )
            }
            return CurrentWeek(days = days, todayEpochDay = todayEpochDay)
        }
    }
}

expect fun currentEpochDay(): Long
