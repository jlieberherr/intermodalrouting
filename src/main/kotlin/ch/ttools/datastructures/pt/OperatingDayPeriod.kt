package ch.ttools.datastructures.pt

import java.time.LocalDate
import java.time.Period

/**
 * Defines the operating days of a operating day sequence within the timetable period.
 */
class OperatingDayPeriod(val id: Int, val operatingDays: BooleanArray) {

    companion object {
        val DEFAULT_OPERATING_DAY_PERIOD = OperatingDayPeriod(1, booleanArrayOf(true))
    }

    private fun isOperationDay(dayIndex: Int): Boolean = operatingDays[dayIndex]

    fun isOperationDay(date: LocalDate, timetable: Timetable): Boolean {
        if (!(timetable.startDate <= date && date <= timetable.endDate))
            throw IllegalArgumentException("$date must be between ${timetable.startDate} and ${timetable.endDate}")
        return isOperationDay(Period.between(timetable.startDate, date).days)
    }
}