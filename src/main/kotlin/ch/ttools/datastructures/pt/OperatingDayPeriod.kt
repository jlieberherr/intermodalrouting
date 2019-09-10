package ch.ttools.datastructures.pt

import java.time.LocalDate

/**
 * Defines the operating days of a operating day sequence within the timetable period.
 */
class OperatingDayPeriod(val id: Int, val operatingDays: List<Boolean>) {

    companion object {
        val DEFAULT_OPERATING_DAY_PERIOD = OperatingDayPeriod(1, listOf(true))
    }

    private fun isOperationDay(dayIndex: Int): Boolean = operatingDays[dayIndex]

    fun isOperationDay(date: LocalDate, timetable: Timetable): Boolean {
        return isOperationDay(timetable.getDayIndex(date))
    }

    fun nbOperatingDays() = operatingDays.count { it }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as OperatingDayPeriod

        if (operatingDays != other.operatingDays) return false

        return true
    }

    override fun hashCode(): Int {
        return operatingDays.hashCode()
    }

    override fun toString(): String {
        return "OperatingDayPeriod(id=$id, #OperatingDays=${operatingDays.count { it }})})"
    }
}

fun getConstOperatingDayPeriod(id: Int, nbDays: Int, defaultValue: Boolean = true) =
        OperatingDayPeriod(id, List(nbDays) { defaultValue })