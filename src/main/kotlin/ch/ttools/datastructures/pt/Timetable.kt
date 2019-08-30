package ch.ttools.datastructures.pt

import java.time.LocalDate
import java.time.Period

/**
 * Represents a public transit timetable
 */
class Timetable(val startDate: LocalDate,
                val endDate: LocalDate,
                val tripsPerId: Map<String, Trip> = mapOf(),
                val stopsPerId: Map<String, Stop> = mapOf(),
                val footpaths: List<Footpath> = listOf(),
                val operatorsPerId: Map<String, Operator> = mapOf(),
                val operatingDayPeriodsPerId: Map<Int, OperatingDayPeriod> = mapOf()) {

    fun getNbDays(): Int {
        return Period.between(startDate, endDate).days + 1
    }

}