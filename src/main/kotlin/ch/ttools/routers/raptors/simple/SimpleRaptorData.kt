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

class SimpleRaptorData(
    val routesArray: IntArray = intArrayOf(),
    val routeStopsArray: IntArray = intArrayOf(),
    val stopTimesArray: IntArray = intArrayOf(),
    val stopsArray: IntArray = intArrayOf(),
    val stopRoutesArray: IntArray = intArrayOf(),
    val footpathsArray: IntArray = intArrayOf(),
    val indexPerUsedStop: Map<Stop, Int> = mapOf()
) {
    companion object {
        const val NB_ENRIES_PER_ROUTESARRAY_BLOCK = 4
        // (0) number of Trips in this RaptorRoute
        // (1) number of Stops in this RaptorRoute
        // (2) index in routeStopsArray of first Stop in this RaptorRoute
        // (3) index in stopTimesArray of first Trip in this RaptorRoute

        const val NB_ENTRIES_PER_ROUTESTOPSARRAY_BLOCK = 1
        // (0) index of Stop

        const val NB_ENTRIES_PER_STOPTIMESARRAY_BLOCK = 2
        // (0) departure time
        // (1) arrival time

        const val NB_ENTRIES_PER_STOPSARRAY_BLOCK = 5
        // (0) number of RaptorRoutes at this Stop
        // (1) number of outgoing Footpaths at this Stop
        // (2) index in stopRoutesArray of first RaptorRoute at this Stop
        // (3) index in footpathsArray of first outgoing Footpath at this Stop
        // (4) minimal transfer at this Stop

        const val NB_ENTRIES_PER_STOPROUTESARRAY_BLOCK = 2
        // (0) index of RaptorRoute
        // (1) index of first RaptorRouteElement in RaptorRoute at this Stop

        const val NB_ENTRIES_PER_FOOTPATHSARRAY_BLOCK = 2
        // (0) index of to-Stop
        // (1) walking time (in seconds)
    }

    fun getNbOfTripsInRoute(routeIndex: Int): Int {
        return routesArray[NB_ENRIES_PER_ROUTESARRAY_BLOCK * routeIndex]
    }

    fun getNbOfStopsInRoute(routeIndex: Int): Int {
        return routesArray[NB_ENRIES_PER_ROUTESARRAY_BLOCK * routeIndex + 1]
    }

    fun getNbOfRoutesAtStop(stopIndex: Int): Int {
        return stopsArray[NB_ENTRIES_PER_STOPSARRAY_BLOCK * stopIndex]
    }

    fun getNbOfOutgoinFootpathsAtStop(stopIndex: Int): Int {
        return stopsArray[NB_ENTRIES_PER_STOPSARRAY_BLOCK * stopIndex + 1]
    }

    fun getStartIndexOfStopBlockInStopRoutes(stopIndex: Int): Int {
        return stopsArray[NB_ENTRIES_PER_STOPSARRAY_BLOCK * stopIndex + 2]
    }

    fun getStartIndexOfStopBlockInFootpathsArray(stopIndex: Int): Int {
        return stopsArray[NB_ENTRIES_PER_STOPSARRAY_BLOCK * stopIndex + 3]
    }

    fun getMinimalTransferTime(stopIndex: Int): Int {
        return stopsArray[NB_ENTRIES_PER_STOPSARRAY_BLOCK * stopIndex + 4]
    }

    /**
     * @return the index of the [routeAtStopIndex]-th RaptorRoute at the Stop corresponding to [startIndexOfStopBlockInStopRoutesArray].
     */
    fun getRouteIndexOutOfStopRoutesArray(startIndexOfStopBlockInStopRoutesArray: Int, routeAtStopIndex: Int): Int {
        return stopRoutesArray[startIndexOfStopBlockInStopRoutesArray + NB_ENTRIES_PER_STOPROUTESARRAY_BLOCK * routeAtStopIndex]
    }

    /**
     * @return the index of the first RaptorRouteElement of the [routeAtStopIndex]-th RaptorRoute at the Stop corresponding to [startIndexOfStopBlockInStopRoutesArray].
     */
    fun getFirstRouteElementIndexOfStopOutOfStopRoutesArray(
        startIndexOfStopBlockInStopRoutesArray: Int,
        routeAtStopIndex: Int
    ): Int {
        return stopRoutesArray[startIndexOfStopBlockInStopRoutesArray + NB_ENTRIES_PER_STOPROUTESARRAY_BLOCK * routeAtStopIndex + 1]
    }

    fun getStartIndexOfRouteInStopTimesArray(routeIndex: Int): Int {
        return routesArray[NB_ENRIES_PER_ROUTESARRAY_BLOCK * routeIndex + 3]
    }

    fun getStartIndexOfRouteBlockInRouteStopsArray(routeIndex: Int): Int {
        return routesArray[NB_ENRIES_PER_ROUTESARRAY_BLOCK * routeIndex + 2]
    }

    fun getArrTime(startIndexOfTripInStopTimesArray: Int, routeElementIndex: Int): Int {
        // Note that it is not checked that routeElementIndex > 0 and < (number of Stops in corresponding Trip)
        return stopTimesArray[startIndexOfTripInStopTimesArray + NB_ENTRIES_PER_STOPTIMESARRAY_BLOCK * routeElementIndex - 1]
    }

    fun getDepTime(startIndexOfTripInStopTimesArray: Int, routeElementIndex: Int): Int {
        // Note that it is not checked that routeElementIndex >= 0 and < (number of Stops in corresponding Trip - 1)
        return stopTimesArray[startIndexOfTripInStopTimesArray + NB_ENTRIES_PER_STOPTIMESARRAY_BLOCK * routeElementIndex]
    }

    /**
     * @return the index of the to-Stop of the [footpathIndex]-th Footpath outgoing from the Stop corresponding to [startIndexOfStopBlockInFootpathsArray]
     */
    fun getToStopIndex(startIndexOfStopBlockInFootpathsArray: Int, footpathIndex: Int): Int {
        return footpathsArray[startIndexOfStopBlockInFootpathsArray + NB_ENTRIES_PER_FOOTPATHSARRAY_BLOCK * footpathIndex]
    }

    /**
     * @return the walk time of the to-Stop of the [footpathIndex]-th Footpath outgoing from the Stop corresponding to [startIndexOfStopBlockInFootpathsArray]
     */
    fun getWalkTime(startIndexOfStopBlockInFootpathsArray: Int, footpathIndex: Int): Int {
        return footpathsArray[startIndexOfStopBlockInFootpathsArray + NB_ENTRIES_PER_FOOTPATHSARRAY_BLOCK * footpathIndex + 1]
    }

    fun getStopIndexOfRouteElementIndex(routeIndex: Int, routeElementIndex: Int): Int {
        return routeStopsArray[getStartIndexOfRouteBlockInRouteStopsArray(routeIndex) + NB_ENTRIES_PER_ROUTESTOPSARRAY_BLOCK * routeElementIndex]
    }

    /**
     * Calculates the earliest Trip in the Route indexed by [routeIndex] on which one can board not before [earliestDepTime] in the RouteElement indexed by [routeElementIndex].
     * @return the index of the first entry in the block corresponding to this earliest Trip in stopTimesArray, or -1 if this Trip does not exists.
     */
    fun getEarliestTrip(routeIndex: Int, routeElementIndex: Int, earliestDepTime: Int): Int {
        if (routeElementIndex < 0) throw IllegalStateException("routeElementIndex must be non-negative, but is $routeElementIndex")
        val nbStopsInRoute = getNbOfStopsInRoute(routeIndex)
        if (routeElementIndex >= nbStopsInRoute - 1) throw IllegalStateException("routeElementIndex must be < than ${nbStopsInRoute - 1} but is $routeElementIndex")
        var actTripIndex = 0
        val nbTripsInRoute = getNbOfTripsInRoute(routeIndex)
        var startIndexOfActTrip = getStartIndexOfRouteInStopTimesArray(routeIndex)
        while (actTripIndex < nbTripsInRoute) {
            if (getDepTime(startIndexOfActTrip, routeElementIndex) >= earliestDepTime) return startIndexOfActTrip
            actTripIndex += 1
            startIndexOfActTrip += (2 * (nbStopsInRoute - 1))
        }
        return -1
    }

}

fun Timetable.createSimpleRaptorData(date: LocalDate, nbDays: Int = 2): SimpleRaptorData {
    log.info { LogEntryManager.startLogEntry("creating SimpleRaptorData from Timetable for $date plus $nbDays") }
    val datePlusNbDays = date.plusDays(nbDays.toLong())
    val toDate = if (datePlusNbDays <= this.metaData.endDate) datePlusNbDays else this.metaData.endDate
    val timetable = this.filterToDatePeriod(date, toDate)
    val raptorRoutesPerSequence = getRaptorRoutesPerStopSequence(timetable.tripPerId.values)
    val raptorRoutes = raptorRoutesPerSequence.values.flatten()
    // collect all Stops reached by a RaptorRoute or by a Footpath from RaptorRoute-reached Stop
    val usedStopsInRoutes = raptorRoutesPerSequence.keys.flatMap { it.stops }.toSet()
    val usedToStops = timetable.footpaths.filter { it.fromStop in usedStopsInRoutes }.map { it.toStop }.toSet()
    val usedStops = usedStopsInRoutes.union(usedToStops).toList()
    val indexPerUsedStop = usedStops.mapIndexed { i, s -> s to i }.toMap()
    val routesArrayRouteStopsArrayStopTimesArrayTriple =
        getRoutesArrayRouteStopsArrayStopTimesArrayTriple(raptorRoutes, indexPerUsedStop)
    val routesArray = routesArrayRouteStopsArrayStopTimesArrayTriple.routesArray
    val routeStopsArray = routesArrayRouteStopsArrayStopTimesArrayTriple.routeStopsArray
    val stopTimesArray = routesArrayRouteStopsArrayStopTimesArrayTriple.stopTimesArray
    val stopsArrayStopRoutesArrayFootpathsArray =
        getStopsArrayStopRoutesArrayFootpathsArrayTriple(raptorRoutes, timetable.footpaths, indexPerUsedStop)
    val stopsArray = stopsArrayStopRoutesArrayFootpathsArray.stopsArray
    val stopRoutesArray = stopsArrayStopRoutesArrayFootpathsArray.stopRoutesArray
    val footpathsArray = stopsArrayStopRoutesArrayFootpathsArray.footpathsArray
    log.info { LogEntryManager.endLogEntry() }
    return SimpleRaptorData(
        routesArray = routesArray, routeStopsArray = routeStopsArray,
        stopTimesArray = stopTimesArray, stopsArray = stopsArray, stopRoutesArray = stopRoutesArray,
        footpathsArray = footpathsArray, indexPerUsedStop = indexPerUsedStop
    )
}

class StopsArrayStopRoutesArrayFootpathsArrayTriple(
    val stopsArray: IntArray,
    val stopRoutesArray: IntArray,
    val footpathsArray: IntArray
)

data class RaptorRouteElement(val raptorRoute: RaptorRoute, val index: Int)

/**
 * @return List with the first RaptorRouteElement for every RaptorRoute contained in [raptorRouteElements].
 */
fun getFirstRaptorRouteElements(raptorRouteElements: List<RaptorRouteElement>): List<RaptorRouteElement> {
    return raptorRouteElements.map { rE ->
        RaptorRouteElement(
            rE.raptorRoute,
            raptorRouteElements.filter { it.raptorRoute == rE.raptorRoute }.minOf { it.index })
    }.distinct().toList()
}

fun getStopsArrayStopRoutesArrayFootpathsArrayTriple(
    raptorRoutes: List<RaptorRoute>,
    footpaths: List<Footpath>,
    indexPerUsedStop: Map<Stop, Int>
): StopsArrayStopRoutesArrayFootpathsArrayTriple {
    // according to the second part in appendix A of https://www.microsoft.com/en-us/research/wp-content/uploads/2012/01/raptor_alenex.pdf
    log.info { LogEntryManager.startLogEntry("creating Stops, StopRoutes and Transfers array") }
    val indexPerRaptorRoute = raptorRoutes.mapIndexed { index, raptorRoute -> raptorRoute to index }.toMap()

    val minimalTransferTimePerUsedStop =
        footpaths.filter { it.fromStop == it.toStop && indexPerUsedStop.containsKey(it.fromStop) }
            .associate { it.fromStop to it.walkTime }
    val minimalTransferTimePerUsedStopIndex =
        indexPerUsedStop.map { e -> e.value to minimalTransferTimePerUsedStop.getOrElse(e.key) { 0 } }.toMap()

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
    val stopsArray = IntArray(SimpleRaptorData.NB_ENTRIES_PER_STOPSARRAY_BLOCK * indexPerUsedStop.size) { -1 }
    val stopRoutesArray =
        IntArray(SimpleRaptorData.NB_ENTRIES_PER_STOPROUTESARRAY_BLOCK * raptorRouteElementsPerStop.values.flatten().size) { -1 }
    val footpathsArray =
        IntArray(SimpleRaptorData.NB_ENTRIES_PER_FOOTPATHSARRAY_BLOCK * outgoingFootpathsPerStop.values.flatten().size) { -1 }
    var stopRoutesArrayIndex = 0
    var footpathsArrayIndex = 0
    indexPerUsedStop.toList().sortedBy { it.second }.forEach { stopIndexPair ->
        val stop = stopIndexPair.first
        val stopIndex = stopIndexPair.second
        val raptorRouteElementsAtStop = raptorRouteElementsPerStop[stop]?.toList() ?: listOf()
        val firstRaptorRouteElementsAtStop = getFirstRaptorRouteElements(raptorRouteElementsAtStop)
        val outgoingFootpathsAtStop = outgoingFootpathsPerStop[stop]?.toList() ?: listOf()
        stopsArray[SimpleRaptorData.NB_ENTRIES_PER_STOPSARRAY_BLOCK * stopIndex] = firstRaptorRouteElementsAtStop.size
        stopsArray[SimpleRaptorData.NB_ENTRIES_PER_STOPSARRAY_BLOCK * stopIndex + 1] = outgoingFootpathsAtStop.size
        stopsArray[SimpleRaptorData.NB_ENTRIES_PER_STOPSARRAY_BLOCK * stopIndex + 2] = stopRoutesArrayIndex
        stopsArray[SimpleRaptorData.NB_ENTRIES_PER_STOPSARRAY_BLOCK * stopIndex + 3] = footpathsArrayIndex
        stopsArray[SimpleRaptorData.NB_ENTRIES_PER_STOPSARRAY_BLOCK * stopIndex + 4] =
            minimalTransferTimePerUsedStopIndex.getOrElse(stopIndex) { 0 }
        firstRaptorRouteElementsAtStop.forEach { firstRaptorRouteElement ->
            stopRoutesArray[stopRoutesArrayIndex] = indexPerRaptorRoute[firstRaptorRouteElement.raptorRoute]
                ?: error("${firstRaptorRouteElement.raptorRoute} not in indexPerRaptorRoute")
            stopRoutesArrayIndex += 1
            stopRoutesArray[stopRoutesArrayIndex] = firstRaptorRouteElement.index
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
    log.info(
        "size of stopsArray: ${stopsArray.size}, " +
                "size of stopRoutesArray: ${stopRoutesArray.size}, " +
                "size of footpathsArray: ${footpathsArray.size}"
    )
    log.info { LogEntryManager.endLogEntry() }
    return StopsArrayStopRoutesArrayFootpathsArrayTriple(stopsArray, stopRoutesArray, footpathsArray)
}

class RoutesArrayRouteStopsArrayStopTimesArrayTriple(
    val routesArray: IntArray,
    val routeStopsArray: IntArray,
    val stopTimesArray: IntArray
)

fun getRoutesArrayRouteStopsArrayStopTimesArrayTriple(
    raptorRoutes: List<RaptorRoute>,
    indexPerUsedStop: Map<Stop, Int>
): RoutesArrayRouteStopsArrayStopTimesArrayTriple {
    // according to the first part in appendix A of https://www.microsoft.com/en-us/research/wp-content/uploads/2012/01/raptor_alenex.pdf
    log.info { LogEntryManager.startLogEntry("creating Routes, RouteStops and StopTimes arrays") }
    val routesArray = IntArray(SimpleRaptorData.NB_ENRIES_PER_ROUTESARRAY_BLOCK * raptorRoutes.size) { -1 }
    val routeStopsArray =
        IntArray(SimpleRaptorData.NB_ENTRIES_PER_ROUTESTOPSARRAY_BLOCK * raptorRoutes.flatMap { it.stopSequence.stops }.size) { -1 }
    val stopTimesArray =
        IntArray(raptorRoutes.sumOf { (SimpleRaptorData.NB_ENTRIES_PER_STOPTIMESARRAY_BLOCK * (it.stopSequence.stops.size - 1)) * it.trips.size }) { -1 }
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
    log.info(
        "size of routesArray: ${routesArray.size}, " +
                "size of routeStopsArray: ${routeStopsArray.size}, " +
                "size of stopTimesArray: ${stopTimesArray.size}"
    )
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


