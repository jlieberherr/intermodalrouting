package ch.ttools.routers.raptors.simple

import ch.ttools.datastructures.pt.Timetable
import ch.ttools.datastructures.pt.Trip
import ch.ttools.routers.raptors.RaptorRoute
import ch.ttools.routers.raptors.StopSequence
import ch.ttools.utils.LogEntryManager
import mu.KotlinLogging
import java.time.LocalDate

private val log = KotlinLogging.logger {}

class SimpleRaptorData(timetableInput: Timetable, date: LocalDate, nbDays: Int = 2) {
    init {
        val datePlusNbDays = date.plusDays(nbDays.toLong())
        val toDate = if (datePlusNbDays <= timetableInput.metaData.endDate) datePlusNbDays else timetableInput.metaData.endDate
        val timetable = timetableInput.filterToDatePeriod(date, toDate)
        timetable.tripPerId.values.groupBy { it.stopSequence }
        // TODO("consider that two trips can only be in the same route if one does not overtake the other")
    }
}


fun getRaptorRoutesPerStopSequence(trips: Collection<Trip>): Map<StopSequence, Set<RaptorRoute>> {
    log.info { LogEntryManager.startLogEntry("partitioning trips to routes") }
    log.info { "# trips in: ${trips.size}" }
    val tripsPerStopSequence = trips.groupBy { it.stopSequence }
    val raptorRoutesPerStopSequence = mutableMapOf<StopSequence, Set<RaptorRoute>>()
    for ((stopSequence, tripsInStopSequnce) in tripsPerStopSequence) {
        val partitionOfTrips = mutableSetOf<MutableSet<Trip>>()
        for (trip in tripsInStopSequnce) {
            var isAdded = false
            for (existingRoute in partitionOfTrips) {
                if (existingRoute.all { it.canBePutToSameRoute(trip) }) {
                    existingRoute.add(trip)
                    isAdded = true
                    break
                }
            }
            if (!isAdded) {
                val newRoute = mutableSetOf<Trip>()
                newRoute.add(trip)
                partitionOfTrips.add(newRoute)
            }
        }
        raptorRoutesPerStopSequence[stopSequence] = partitionOfTrips.map { RaptorRoute(it) }.toSet()
    }
    log.info {
        "# stopSequences: ${raptorRoutesPerStopSequence.size}, " +
                "# raptorRoutes: ${raptorRoutesPerStopSequence.values.map { it.size }.sum()}, " +
                "# trips in routes: ${raptorRoutesPerStopSequence.values.map { it1 -> it1.map { it.trips.size }.sum() }.sum()}"
    }
    log.info { LogEntryManager.endLogEntry() }
    return raptorRoutesPerStopSequence
}


