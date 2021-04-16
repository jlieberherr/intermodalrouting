package ch.ttools.routers.raptors.simple

import ch.ttools.datastructures.pt.Footpath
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
    // (1) number of Trips in this RaptorRoute
    // (2) number of Stops in this RaptorRoute
    // (3) index in routeStopsArray of first Stop in this RaptorRoute
    // (4) index in stopTimesArray of first Trip in this RaptorRoute

    private val routeStopsArray: IntArray
    // (1) index of Stop

    private val stopTimesArray: IntArray
    // (1) departure time
    // (2) arrival time

    private val stopsArray: IntArray
    // (1) number of RaptorRoutes at this Stop
    // (2) number of outgoing Footpaths at this Stop
    // (3) index in stopRoutesArray of first RaptorRoute at this stop
    // (4) index in footpathsArray of first outgoing Footpath at this stop

    private val stopRoutesArray: IntArray
    // (1) index of RaptorRoute
    // (2) index of corresponding Stop in RaptorRoute

    private val footpathsArray: IntArray
    // (1) index of to-Stop
    // (2) walking time (in seconds)

    init {
        log.info { LogEntryManager.startLogEntry("creating SimpleRaptorData for $date plus $nbDays") }
        val datePlusNbDays = date.plusDays(nbDays.toLong())
        val toDate = if (datePlusNbDays <= timetableInput.metaData.endDate) datePlusNbDays else timetableInput.metaData.endDate
        val timetable = timetableInput.filterToDatePeriod(date, toDate)
        timetable.tripPerId.values.groupBy { it.stopSequence }
        val raptorRoutesPerSequence = getRaptorRoutesPerStopSequence(timetable.tripPerId.values)
        val raptorRoutes = raptorRoutesPerSequence.values.flatten()
        // collect all Stops reached by a RaptorRoute or by a Footpath from RaptorRoute-reached Stop
        val usedStopsInRoutes = raptorRoutesPerSequence.keys.flatMap { it.stops }.toSet()
        val usedToStops = timetable.footpaths.filter { it.fromStop in usedStopsInRoutes }.map { it.toStop }.toSet()
        val usedStops = usedStopsInRoutes.union(usedToStops).toList()
        indexPerUsedStop = usedStops.mapIndexed { i, s -> s to i }.toMap()
        val routesArrayRouteStopsArrayStopTimesArrayTriple = getRoutesArrayRouteStopsArrayStopTimesArrayTriple(raptorRoutes, indexPerUsedStop)
        routesArray = routesArrayRouteStopsArrayStopTimesArrayTriple.routesArray
        routeStopsArray = routesArrayRouteStopsArrayStopTimesArrayTriple.routeStopsArray
        stopTimesArray = routesArrayRouteStopsArrayStopTimesArrayTriple.stopTimesArray
        val stopsArrayStopRoutesArrayFootpathsArray = getStopsArrayStopRoutesArrayFootpathsArrayTriple(raptorRoutes, timetable.footpaths, indexPerUsedStop)
        stopsArray = stopsArrayStopRoutesArrayFootpathsArray.stopsArray
        stopRoutesArray = stopsArrayStopRoutesArrayFootpathsArray.stopRoutesArray
        footpathsArray = stopsArrayStopRoutesArrayFootpathsArray.footpathsArray
        log.info { LogEntryManager.endLogEntry() }
    }
}

class StopsArrayStopRoutesArrayFootpathsArrayTriple(val stopsArray: IntArray, val stopRoutesArray: IntArray, val footpathsArray: IntArray)

fun getStopsArrayStopRoutesArrayFootpathsArrayTriple(raptorRoutes: List<RaptorRoute>, footpaths: List<Footpath>, indexPerUsedStop: Map<Stop, Int>): StopsArrayStopRoutesArrayFootpathsArrayTriple {
    // according to the second part in appendix A of https://www.microsoft.com/en-us/research/wp-content/uploads/2012/01/raptor_alenex.pdf
    log.info { LogEntryManager.startLogEntry("creating Stops, StopRoutes and Transfers array") }
    val indexPerRaptorRoute = raptorRoutes.mapIndexed { index, raptorRoute -> raptorRoute to index }.toMap()

    data class RaptorRouteElement(val raptorRoute: RaptorRoute, val index: Int)

    val raptorRouteElementsPerStop = mutableMapOf<Stop, MutableList<RaptorRouteElement>>()
    raptorRoutes.forEach { raptorRoute ->
        raptorRoute.stopSequence.stops.forEachIndexed { ind, stop ->
            raptorRouteElementsPerStop.getOrPut(stop) { mutableListOf() }.add(RaptorRouteElement(raptorRoute, ind))
        }
    }
    val outgoingFootpathsPerStop = mutableMapOf<Stop, MutableList<Footpath>>()
    footpaths.forEach { footpath ->
        outgoingFootpathsPerStop.getOrPut(footpath.fromStop) { mutableListOf() }.add(footpath)
    }
    val stopsArray = IntArray(indexPerUsedStop.size * 4) { -1 }
    val stopRoutesArray = IntArray(2 * raptorRouteElementsPerStop.values.flatten().size) { -1 }
    val footpathsArray = IntArray(2 * outgoingFootpathsPerStop.values.flatten().size) { -1 }
    var stopRoutesArrayIndex = 0
    var footpathsArrayIndex = 0
    indexPerUsedStop.toList().sortedBy { it.second }.forEach { stopIndexPair ->
        val stop = stopIndexPair.first
        val stopIndex = stopIndexPair.second
        val raptorRouteElementsAtStop = raptorRouteElementsPerStop[stop]?.toList() ?: listOf()
        val outgoingFootpathsAtStop = outgoingFootpathsPerStop[stop]?.toList() ?: listOf()
        stopsArray[4 * stopIndex] = raptorRouteElementsAtStop.size
        stopsArray[4 * stopIndex + 1] = outgoingFootpathsAtStop.size
        stopsArray[4 * stopIndex + 2] = stopRoutesArrayIndex
        stopsArray[4 * stopIndex + 3] = footpathsArrayIndex
        raptorRouteElementsAtStop.forEach { raptorRouteElement ->
            stopRoutesArray[stopRoutesArrayIndex] = indexPerRaptorRoute[raptorRouteElement.raptorRoute]
                    ?: error("${raptorRouteElement.raptorRoute} not in indexPerRaptorRoute")
            stopRoutesArrayIndex += 1
            stopRoutesArray[stopRoutesArrayIndex] = raptorRouteElement.index
            stopRoutesArrayIndex += 1
        }
        outgoingFootpathsAtStop.forEach { outgoingFootpath ->
            footpathsArray[footpathsArrayIndex] = indexPerUsedStop[outgoingFootpath.toStop]
                    ?: error("${outgoingFootpath.toStop} is not in indexPerUsedStop")
            footpathsArrayIndex += 1
            footpathsArray[footpathsArrayIndex] = outgoingFootpath.walkTime
            footpathsArrayIndex += 1
        }
    }
    log.info("size of stopsArray: ${stopsArray.size}, " +
            "size of stopRoutesArray: ${stopRoutesArray.size}, " +
            "size of footpathsArray: ${footpathsArray.size}")
    log.info { LogEntryManager.endLogEntry() }
    return StopsArrayStopRoutesArrayFootpathsArrayTriple(stopsArray, stopRoutesArray, footpathsArray)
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
    log.info("size of routesArray: ${routesArray.size}, " +
            "size of routeStopsArray: ${routeStopsArray.size}, " +
            "size of stopTimesArray: ${stopTimesArray.size}")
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


