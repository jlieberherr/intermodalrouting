package ch.ttools.routers.raptors.simple

import ch.ttools.datastructures.pt.Stop
import ch.ttools.datastructures.pt.Timetable
import ch.ttools.datastructures.pt.Trip
import ch.ttools.routers.raptors.RaptorRoute
import ch.ttools.routers.raptors.StopSequence
import ch.ttools.utils.LogEntryManager
import mu.KotlinLogging
import java.time.LocalDate

private val log = KotlinLogging.logger {}

class SimpleRaptorData(timetableInput: Timetable, date: LocalDate, nbDays: Int = 2) {
    private val indexPerUsedStop: Map<Stop, Int>
    private val routesArray: IntArray
    private val routeStopsArray: IntArray
    private val stopTimesArray: IntArray

    init {
        log.info { LogEntryManager.startLogEntry("creating SimpleRaptorData for $date plus $nbDays") }
        val datePlusNbDays = date.plusDays(nbDays.toLong())
        val toDate = if (datePlusNbDays <= timetableInput.metaData.endDate) datePlusNbDays else timetableInput.metaData.endDate
        val timetable = timetableInput.filterToDatePeriod(date, toDate)
        timetable.tripPerId.values.groupBy { it.stopSequence }
        val raptorRoutesPerSequence = getRaptorRoutesPerStopSequence(timetable.tripPerId.values)
        val usedStops = raptorRoutesPerSequence.keys.flatMap { it.stops }.toSet().toList()
        indexPerUsedStop = usedStops.mapIndexed { i, s -> s to i }.toMap()
        val routesArrayRouteStopsArrayStopTimesArrayTriple = getRoutesArrayRouteStopsArrayStopTimesArrayTriple(raptorRoutesPerSequence.values.flatten(), indexPerUsedStop)
        routesArray = routesArrayRouteStopsArrayStopTimesArrayTriple.routesArray
        routeStopsArray = routesArrayRouteStopsArrayStopTimesArrayTriple.routeStopsArray
        stopTimesArray = routesArrayRouteStopsArrayStopTimesArrayTriple.stopTimesArray
        log.info("size of routesArray: ${routesArray.size} " +
                "size of routeStopsArray: ${routeStopsArray.size} " +
                "size of stopTimesArray: ${stopTimesArray.size}")
        log.info { LogEntryManager.endLogEntry() }
    }
}

class RoutesArrayRouteStopsArrayStopTimesArrayTriple(val routesArray: IntArray, val routeStopsArray: IntArray, val stopTimesArray: IntArray)

fun getRoutesArrayRouteStopsArrayStopTimesArrayTriple(raptorRoutes: List<RaptorRoute>, indexPerUsedStop: Map<Stop, Int>): RoutesArrayRouteStopsArrayStopTimesArrayTriple {
    // according to the first part in appendix A of https://www.microsoft.com/en-us/research/wp-content/uploads/2012/01/raptor_alenex.pdf
    log.info { LogEntryManager.startLogEntry("creating Routes, RouteStops and StopTimes arrays") }
    val routesArray = IntArray(raptorRoutes.size * 4) { -1 }
    val routeStopsArray = IntArray(raptorRoutes.flatMap { it.stopSequence.stops }.size) { -1 }
    val stopTimesArray = IntArray(raptorRoutes.map { (2 * it.stopSequence.stops.size - 2) * it.trips.size }.sum()) { -1 }
    var routesArrayIndex = 0
    var routeStopsArrayIndex = 0
    var stopTimesArrayIndex = 0
    raptorRoutes.forEach { raptorRoute ->

        val trips = raptorRoute.trips
        routesArray[routesArrayIndex] = trips.size
        routesArrayIndex += 1

        val stops = raptorRoute.stopSequence.stops
        routesArray[routesArrayIndex] = stops.size
        routesArrayIndex += 1

        routesArray[routesArrayIndex] = routeStopsArrayIndex
        routesArrayIndex += 1

        routesArray[routesArrayIndex] = stopTimesArrayIndex
        routesArrayIndex += 1

        stops.forEach { stop ->
            routeStopsArray[routeStopsArrayIndex] = indexPerUsedStop[stop]
                    ?: error("$stop is not a key in indexPerUsedStop")
            routeStopsArrayIndex += 1
        }
        trips.sortedBy { it.tripSections[0].dep }.forEach { trip ->
            trip.tripSections.forEach { tripSection ->
                stopTimesArray[stopTimesArrayIndex] = tripSection.dep
                stopTimesArrayIndex += 1
                stopTimesArray[stopTimesArrayIndex] = tripSection.arr
                stopTimesArrayIndex += 1
            }
        }
    }
    log.info { LogEntryManager.endLogEntry() }
    return RoutesArrayRouteStopsArrayStopTimesArrayTriple(routesArray, routeStopsArray, stopTimesArray)
}

fun getRaptorRoutesPerStopSequence(trips: Collection<Trip>): Map<StopSequence, Set<RaptorRoute>> {
    log.info { LogEntryManager.startLogEntry("partitioning trips to routes") }
    log.info { "# trips in: ${trips.size}" }
    val uniqueTripsIn = trips.toSet()
    log.info { "# unique trips in: ${uniqueTripsIn.size}" }
    val tripsPerStopSequence = trips.groupBy { it.stopSequence }
    val raptorRoutesPerStopSequence = mutableMapOf<StopSequence, Set<RaptorRoute>>()
    for ((stopSequence, tripsInStopSequnce) in tripsPerStopSequence) {
        val partitionOfTrips = mutableSetOf<MutableSet<Trip>>()
        for (trip in tripsInStopSequnce) {
            var isAdded = false
            for (existingRoute in partitionOfTrips) {
                if (existingRoute.all { it.canBePutToSameRaptorRoute(trip) }) {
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
    val tripsOut = raptorRoutesPerStopSequence.values.flatten().map { it.trips }.flatten().toSet()
    if (uniqueTripsIn != tripsOut) throw IllegalStateException("trips in and out not the same")
    log.info {
        "# stopSequences: ${raptorRoutesPerStopSequence.size}, " +
                "# raptorRoutes: ${raptorRoutesPerStopSequence.values.flatten().size}, " +
                "# trips out: ${tripsOut.size}"
    }
    log.info { LogEntryManager.endLogEntry() }
    return raptorRoutesPerStopSequence
}


