package ch.ttools.datastructures.pt

import java.time.LocalDate
import java.time.Period

/**
 * Container for meta-data of a [Timetable].
 */
class TimetableMetaData(val startDate: LocalDate, val endDate: LocalDate)

/**
 * Represents a public transit timetable
 */
class Timetable(val metaData: TimetableMetaData,
                val tripPerId: Map<String, Trip> = mapOf(),
                val stopPerId: Map<String, Stop> = mapOf(),
                val footpaths: List<Footpath> = listOf(),
                val operatorPerId: Map<String, Operator> = mapOf(),
                val operatingDayPeriodPerId: Map<Int, OperatingDayPeriod> = mapOf()) {

    init {
//        TODO("check consistency of timetable. i.e.: "
//                "is every stop in a trip or in a footpath in stopPerId?, "
//                "is every operating-period in a trip in operatingDayPeriodPerId?"
//                "does the operating-period have the correct length?, " +
//                "is every operator in a trip in operatorPerId?"
    }

    fun getNbDays(): Int {
        return Period.between(startDate, endDate).days + 1
    }

    val startDate = metaData.startDate
    val endDate = metaData.endDate

}