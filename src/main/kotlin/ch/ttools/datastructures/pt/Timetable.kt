package ch.ttools.datastructures.pt

import java.time.LocalDate
import java.time.Period

/**
 * Container for meta-data of a [Timetable].
 */
class TimetableMetaData(val startDate: LocalDate, val endDate: LocalDate)

/**
 * Represents a public transit timetable.
 */
class Timetable(val metaData: TimetableMetaData,
                val tripPerId: Map<String, Trip> = mapOf(),
                val stopPerId: Map<String, Stop> = mapOf(),
                val footpaths: List<Footpath> = listOf(),
                val operatorPerId: Map<String, Operator> = mapOf(),
                val operatingDayPeriodPerId: Map<Int, OperatingDayPeriod> = mapOf()) {
    init {
        fun <T> checkContained(setToBeContained: Set<T>, setToContain: Set<T>,
                               classToTest: String?, colNameToBeContained: String, colNameToContain: String) {
            val diff = setToBeContained.minus(setToContain)
            if (diff.isNotEmpty()) {
                throw IllegalStateException("There are ${diff.size} ${classToTest}s in " +
                        "$colNameToBeContained which are not in $colNameToContain: ${diff.joinToString()}")
            }
        }

        val allStopsInStopPerId = stopPerId.values.toSet()
        val allStopsInTrips = tripPerId.values.flatMap { t ->
            t.tripSections.flatMap { tS ->
                listOf(tS.fromStop, tS.toStop)
            }
        }.toSet()
        checkContained(allStopsInTrips, allStopsInStopPerId, Stop::class.simpleName, ::tripPerId.name, ::stopPerId.name)

        val allStopsInFootpaths = footpaths.flatMap { fp -> listOf(fp.fromStop, fp.toStop) } .toSet()
        checkContained(allStopsInFootpaths, allStopsInStopPerId, Stop::class.simpleName,
                ::footpaths.name, ::stopPerId.name)

        val allOperatorsInTrips = tripPerId.values.flatMap { t ->
            t.tripSections.map { tS ->
                tS.operator
            }
        }.toSet()
        checkContained(allOperatorsInTrips, operatorPerId.values.toSet(),
                Operator::class.simpleName, ::tripPerId.name, ::operatorPerId.name)
//        TODO("check consistency of timetable. i.e.: "
//                "is every operating-period in a trip in operatingDayPeriodPerId?"
//                "does the operating-period have the correct length?, " +
    }

    fun getNbDays(): Int {
        return Period.between(startDate, endDate).days + 1
    }

    val startDate = metaData.startDate
    val endDate = metaData.endDate

}