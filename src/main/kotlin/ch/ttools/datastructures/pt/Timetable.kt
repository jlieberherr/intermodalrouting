package ch.ttools.datastructures.pt

import java.lang.IllegalStateException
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
// TODO("TimeZone???")
    init {
        // check if all Stops in Trips occur in Stop-definition
        val allStopsInTrips = tripPerId.values.flatMap { t -> t.tripSections.flatMap { tS -> listOf(tS.fromStop, tS.toStop) } }.toSet()
        val stopsInTripsNotInStopPerId = allStopsInTrips.minus(stopPerId.values)
        if (stopsInTripsNotInStopPerId.isNotEmpty()) {
            throw IllegalStateException("There are ${stopsInTripsNotInStopPerId.size} Stops in " +
                    "${::tripPerId.name} which are not in " +
                    "${::stopPerId.name}: ${stopsInTripsNotInStopPerId.joinToString()}")
        }
        // check if all Stops in Footpaths occur in Stop-definition
        val allStopsInFootpaths = footpaths.flatMap { fp -> listOf(fp.fromStop, fp.toStop) } .toSet()
        val stopsInFootpathsNotInStopPerId = allStopsInFootpaths.minus(stopPerId.values)
        if (stopsInFootpathsNotInStopPerId.isNotEmpty()) {
            throw IllegalStateException("There are ${stopsInFootpathsNotInStopPerId.size} Stops in " +
                    "${::footpaths.name} which are not in " +
                    "${::stopPerId.name}: ${stopsInFootpathsNotInStopPerId.joinToString()}")
        }
//        TODO("check consistency of timetable. i.e.: "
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