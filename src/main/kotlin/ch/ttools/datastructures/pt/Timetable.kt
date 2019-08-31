package ch.ttools.datastructures.pt

import java.time.LocalDate
import java.time.Period

/**
 * Represents a public transit timetable
 */

class TimetableMetaData(val startDate: LocalDate, val endDate: LocalDate)

class Timetable(val metaData: TimetableMetaData,
                val tripPerId: Map<String, Trip> = mapOf(),
                val stopPerId: Map<String, Stop> = mapOf(),
                val footpaths: List<Footpath> = listOf(),
                val operatorPerId: Map<String, Operator> = mapOf(),
                val operatingDayPeriodPerId: Map<Int, OperatingDayPeriod> = mapOf()) {

    init {
//        TODO("check consistency of timetable. i.e.: " +
//                "is every stop in a trip in stopPerId?, " +
//                "does the operating-period have the correct length?, " +
//                "is the from-stop in the next trip-section identical with the to-stop in the last trip-section?" +
//                "is dep <= arr?, " +
//                "is dep of the next trip-section >= arr of the last trip-section?")
    }

    fun getNbDays(): Int {
        return Period.between(startDate, endDate).days + 1
    }

    val startDate = metaData.startDate
    val endDate = metaData.endDate

}