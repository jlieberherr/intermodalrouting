package ch.ttools.routers.raptors.simple

import ch.ttools.datastructures.pt.Stop
import ch.ttools.routers.NbLegsEarliestArrPair
import ch.ttools.routers.RoutingCore
import ch.ttools.utils.LogEntryManager
import ch.ttools.utils.hHMMSSToSeconds
import ch.ttools.utils.secondsToHHMMSS
import mu.KotlinLogging
import kotlin.math.min

private val log = KotlinLogging.logger {}

class SimpleRaptorCore(private val raptorData: SimpleRaptorData, private val maxNbTransfers: Int = 15) : RoutingCore<NbLegsEarliestArrPair> {

    private val earliestArrPerRoundAndStop = Array(maxNbTransfers) { IntArray(raptorData.indexPerUsedStop.size) { Int.MAX_VALUE } }
    private val earliestArrPerStop = IntArray(raptorData.indexPerUsedStop.size) { Int.MAX_VALUE }
    var earliestArrAtTarget = Int.MAX_VALUE
    private val markedStopIndices = mutableSetOf<Int>()
    private val routeElementIndexPerAccumulatedRouteIndex = mutableMapOf<Int, Int>()

    fun init() {
        log.info { LogEntryManager.startLogEntry("init search bags") }
        earliestArrPerRoundAndStop.onEach { it.onEach { Int.MAX_VALUE } }
        earliestArrPerStop.onEach { Int.MAX_VALUE }
        markedStopIndices.clear()
        log.info { LogEntryManager.endLogEntry() }
    }

    override fun route(fromStop: Stop, toStop: Stop, desDep: Int): List<NbLegsEarliestArrPair> {
        log.info { LogEntryManager.startLogEntry("route from $fromStop to $toStop at ${secondsToHHMMSS(desDep)}") }
        val sourceStopIndex = raptorData.indexPerUsedStop[fromStop]
                ?: error("routing from source $fromStop is not possible")
        val targetStopIndex = raptorData.indexPerUsedStop[toStop] ?: error("routing to target $toStop is not possible")

        if (sourceStopIndex == targetStopIndex) return listOf()

        // step 0: init sourceStops and stops reachable from sourceStop by a footpath
        earliestArrPerRoundAndStop[0][sourceStopIndex] = desDep
        earliestArrPerStop[sourceStopIndex] = desDep
        markedStopIndices.add(sourceStopIndex)
        val nbOutgoinFootpaths = raptorData.getNbOutgoinFootpaths(sourceStopIndex)
        (0 until nbOutgoinFootpaths).forEach { fpIndex ->
            val startIndexInFootpathsArray = raptorData.getStartIndexInFootpathsArray(sourceStopIndex, fpIndex)
            val toStopIndex = raptorData.getToStopIndex(startIndexInFootpathsArray)
            if (toStopIndex != sourceStopIndex) {
                val footpathTime = raptorData.getFootpathTime(startIndexInFootpathsArray)
                // we assume here that toStop is only reachable once from sourceStop
                val newArrTime = desDep + footpathTime
                earliestArrPerRoundAndStop[0][toStopIndex] = newArrTime
                earliestArrPerStop[toStopIndex] = newArrTime
                if (toStopIndex == targetStopIndex) earliestArrAtTarget = newArrTime
                markedStopIndices.add(toStopIndex)
            }
        }

        (1 until maxNbTransfers).forEach { k ->
            // step 1: accumulate RouteElements accessible from marked Stops
            routeElementIndexPerAccumulatedRouteIndex.clear()
            markedStopIndices.forEach { markedStopIndex ->
                val nbRoutesAtStop = raptorData.getNbRoutes(markedStopIndex)
                val startIndexOfStopInStopRoutesArray = raptorData.getStartIndexOfStopInStopRoutes(markedStopIndex)
                (0 until nbRoutesAtStop).forEach { routeAtStopIndex ->
                    val routeIndex = raptorData.getRouteIndex(startIndexOfStopInStopRoutesArray, routeAtStopIndex)
                    val routeElementIndex = raptorData.getIndexOfFirstStopInRoute(routeIndex, markedStopIndex)
                    if (routeElementIndexPerAccumulatedRouteIndex.containsKey(routeIndex)) {
                        if (routeElementIndex < routeElementIndexPerAccumulatedRouteIndex[routeIndex]!!) { // TODO(handle this better)
                            routeElementIndexPerAccumulatedRouteIndex[routeIndex] = routeElementIndex
                        }
                    } else {
                        routeElementIndexPerAccumulatedRouteIndex[routeIndex] = routeElementIndex
                    }
                }
            }
            markedStopIndices.clear()

            // step 2: traverse accumulated Routes from marked RouteElement to last RouteElement
            routeElementIndexPerAccumulatedRouteIndex.forEach { routeIndex, firstRouteElementIndex ->
                var actTripIndex = -1 // start index of actual trip in stopTimesArray
                val nbRouteElements = raptorData.getNbStopsInRoute(routeIndex)
                (firstRouteElementIndex..nbRouteElements).forEach { actRouteElementIndex ->
                    val actStopIndex = raptorData.getStopIndexOfRouteElementIndex(routeIndex, actRouteElementIndex)
                    if (actTripIndex != -1) {
                        val arrTime = raptorData.getArrTime(actTripIndex, actRouteElementIndex)
                        if (arrTime < min(earliestArrPerStop[actStopIndex], earliestArrAtTarget)) {
                            earliestArrPerRoundAndStop[k][actStopIndex] = arrTime
                            earliestArrPerStop[actStopIndex] = arrTime
                            earliestArrAtTarget = arrTime
                            // TODO(check this)
                            markedStopIndices.add(actStopIndex)
                        }
                    }
                    val earliestPossibleDepTime = earliestArrPerRoundAndStop[k - 1][actStopIndex]
                    if (actTripIndex == -1) actTripIndex = raptorData.getEarliestTrip(routeIndex, actRouteElementIndex, earliestPossibleDepTime)
                    else {
                        if (earliestPossibleDepTime <= raptorData.getDepTime(actTripIndex, actRouteElementIndex)) {
                            actTripIndex = raptorData.getEarliestTrip(routeIndex, actRouteElementIndex, earliestPossibleDepTime)
                        }
                    }
                }
            }

            // step 3: process footpaths from marked stops
            markedStopIndices.forEach { markedStopIndex ->
                val nbOutgoingFootpaths = raptorData.getNbOutgoinFootpaths(markedStopIndex)
                val startIndexOfStopInFootpathsArray = raptorData.getStartIndexOfStopInFootpathsArray(markedStopIndex)
                (0 until nbOutgoinFootpaths).forEach { footpathIndex ->
                    val toStopIndex = raptorData.getToStopIndex(startIndexOfStopInFootpathsArray, footpathIndex)
                    val walkingTime = raptorData.getFootpathTime(startIndexOfStopInFootpathsArray, footpathIndex)
                    val arrTimeAtToStop = earliestArrPerRoundAndStop[k][markedStopIndex] + walkingTime
                    earliestArrPerRoundAndStop[k][toStopIndex] = min(earliestArrPerRoundAndStop[k][toStopIndex], arrTimeAtToStop)
                    if (toStopIndex == targetStopIndex) earliestArrAtTarget = min(earliestArrAtTarget, arrTimeAtToStop)
                    markedStopIndices.add(toStopIndex)
                }
            }
            // TODO(break if possible)
        }
        val res = (1 until maxNbTransfers).map { nbTransfers -> NbLegsEarliestArrPair(nbTransfers, earliestArrPerRoundAndStop[nbTransfers][targetStopIndex]) }.filter { it.earliestArrTime < Int.MAX_VALUE }
        log.info { LogEntryManager.endLogEntry() }
        return res
    }

    fun route(fromStop: Stop, toStop: Stop, desDepTimeHHMMSS: String): List<NbLegsEarliestArrPair> {
        return route(fromStop, toStop, hHMMSSToSeconds(desDepTimeHHMMSS))
    }
}