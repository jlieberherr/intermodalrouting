package ch.ttools.datastructures.pt

import java.time.LocalDate
import java.time.Period
import java.util.*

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

    fun nbOperatingDays() = operatingDays.count { it }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as OperatingDayPeriod

        if (!operatingDays.contentEquals(other.operatingDays)) return false

        return true
    }

    override fun hashCode(): Int {
        return operatingDays.contentHashCode()
    }

    override fun toString(): String {
        return "OperatingDayPeriod(id=$id, operatingDays=${Arrays.toString(operatingDays)})"
    }
}

fun getConstOperatingDayPeriod(id: Int, nbDays: Int, defaultValue: Boolean = true) =
        OperatingDayPeriod(id, BooleanArray(nbDays) { defaultValue })