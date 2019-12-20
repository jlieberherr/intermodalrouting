package ch.ttools.datastructures.pt

import ch.ttools.parsers.CSVColumn
import ch.ttools.utils.getCSVParser
import ch.ttools.utils.rangeTo
import java.time.LocalDate
import kotlin.reflect.full.findAnnotation

/**
 * Defines the operating days of an operating day sequence within the timetable period.
 */
class OperatingDayPeriod(@CSVColumn("id", 1) val id: Int, @CSVColumn("operation_days", 2) val operatingDays: List<Boolean>) {

    companion object {
        val DEFAULT_OPERATING_DAY_PERIOD = OperatingDayPeriod(1, listOf(true))

        fun createFromCSVFile(pathToFolder: String, fileName: String): Map<Int, OperatingDayPeriod> {
            val colNameId = OperatingDayPeriod::id.findAnnotation<CSVColumn>()?.columnName ?: error("cannot be null")
            val colNameOperatingDays = OperatingDayPeriod::operatingDays.findAnnotation<CSVColumn>()?.columnName
                    ?: error("cannot be null")
            return getCSVParser(pathToFolder, fileName).map { rec ->
                val id = rec[colNameId].toInt()
                id to OperatingDayPeriod(id, rec[colNameOperatingDays].map {
                    when (it) {
                        '1' -> true
                        '0' -> false
                        else -> throw IllegalStateException("must be 1 or 0")
                    }
                })
            }.toMap()
        }
    }

    private fun isOperationDay(dayIndex: Int): Boolean = operatingDays[dayIndex]

    fun isOperationDay(date: LocalDate, timetable: Timetable): Boolean {
        return isOperationDay(timetable.getDayIndex(date))
    }

    fun nbOperatingDays() = operatingDays.count { it }

    fun hasOperatingDayInPeriod(fromDate: LocalDate, toDate: LocalDate, timetable: Timetable): Boolean {
        return (fromDate..toDate).any { isOperationDay(it, timetable) }
    }

    fun cutOperatingDayPeriod(fromDate: LocalDate, toDate: LocalDate, timetable: Timetable): OperatingDayPeriod {
        return OperatingDayPeriod(id, operatingDays.subList(timetable.getDayIndex(fromDate), timetable.getDayIndex(toDate) + 1))
    }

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

fun combineOr(bitFields: Collection<List<Boolean>>): List<Boolean> {
    if (bitFields.isEmpty()) throw IllegalArgumentException("Must contain at least one bit-field.")
    val sizes = bitFields.map { it.size }.toSet()
    if (sizes.size != 1) throw IllegalArgumentException("All OperatingDayPeriods must have same size.")
    val size = sizes.toList()[0]

    val bitField = MutableList(size) { false }
    bitFields.forEach { bF -> (0 until size).forEach { ind -> if (bF[ind]) bitField[ind] = true } }

    return bitField
}
