package ch.ttools.datastructures.pt

import java.time.LocalDate
import java.time.Period

/**
 * Represents a public transit timetable
 */

class TimetableMetaData(val startDate: LocalDate, val endDate: LocalDate)

class Timetable(metaData: TimetableMetaData,
                val tripsPerId: Map<String, Trip> = mapOf(),
                val stopsPerId: Map<String, Stop> = mapOf(),
                val footpaths: List<Footpath> = listOf(),
                val operatorsPerId: Map<String, Operator> = mapOf(),
                val operatingDayPeriodsPerId: Map<Int, OperatingDayPeriod> = mapOf()) {

    fun getNbDays(): Int {
        return Period.between(startDate, endDate).days + 1
    }

    val startDate = metaData.startDate
    val endDate = metaData.endDate

}