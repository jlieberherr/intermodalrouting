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

class SimpleRaptorCore(private val raptorData: SimpleRaptorData, private val maxNbLegs: Int = 15) :
    RoutingCore<NbLegsEarliestArrPair> {

    private val earliestReadyToBoardTimePerNbLegsAndStop =
        Array(maxNbLegs + 1) { IntArray(raptorData.indexPerUsedStop.size) { Int.MAX_VALUE } }   // earliest possible ready-to-board-time (including minimal transfer time at stop)
    private val earliestReadyToBoardTimePerStop =
        IntArray(raptorData.indexPerUsedStop.size) { Int.MAX_VALUE }  // earliest possible ready-to-board-time (including minimal transfer time at stop)
    private val earliestArrAtTargetPerNbLegs =
        IntArray(maxNbLegs + 1) { Int.MAX_VALUE }  // earliest arrival time at target per nbLegs
    private var earliestArrAtTarget = Int.MAX_VALUE // earliest arrival time at target
    private val markedStopIndices = mutableSetOf<Int>()
    private val stopIndicesToMarkFromFootpaths = mutableSetOf<Int>()
    private val firstRouteElementIndexPerAccumulatedRouteIndex = mutableMapOf<Int, Int>()

    private fun init() {
        log.info { LogEntryManager.startLogEntry("init search bags") }
        earliestReadyToBoardTimePerNbLegsAndStop.onEach { it.onEach { Int.MAX_VALUE } }
        earliestReadyToBoardTimePerStop.onEach { Int.MAX_VALUE }
        earliestArrAtTargetPerNbLegs.onEach { Int.MAX_VALUE }
        earliestArrAtTarget = Int.MAX_VALUE
        markedStopIndices.clear()
        log.info { LogEntryManager.endLogEntry() }
    }

    override fun route(fromStop: Stop, toStop: Stop, desDep: Int): List<NbLegsEarliestArrPair> {
        // according to https://www.microsoft.com/en-us/research/wp-content/uploads/2012/01/raptor_alenex.pdf
        log.info { LogEntryManager.startLogEntry("route from $fromStop to $toStop at ${secondsToHHMMSS(desDep)}") }
        init()
        val sourceStopIndex = raptorData.indexPerUsedStop[fromStop] ?: return listOf()
        val targetStopIndex = raptorData.indexPerUsedStop[toStop] ?: return listOf()

        if (sourceStopIndex == targetStopIndex) return listOf(
            NbLegsEarliestArrPair(
                0,
                desDep
            )
        ) // in the following we can assume that sourceStopIndex != targetStopIndex

        // step 0: init sourceStops and stops reachable from sourceStop by a footpath
        earliestReadyToBoardTimePerNbLegsAndStop[0][sourceStopIndex] = desDep
        earliestReadyToBoardTimePerStop[sourceStopIndex] = desDep
        markedStopIndices.add(sourceStopIndex)
        // the following loop is not in the paper
        val nbOutgoinFootpathsAtSourceStop = raptorData.getNbOfOutgoinFootpathsAtStop(sourceStopIndex)
        (0 until nbOutgoinFootpathsAtSourceStop).forEach { footpathIndex ->
            val startIndexOfStopBlockInFootpathsArray =
                raptorData.getStartIndexOfStopBlockInFootpathsArray(sourceStopIndex)
            val toStopIndex = raptorData.getToStopIndex(startIndexOfStopBlockInFootpathsArray, footpathIndex)
            if (toStopIndex != sourceStopIndex) {
                val walkTime = raptorData.getWalkTime(startIndexOfStopBlockInFootpathsArray, footpathIndex)
                // we assume here that toStop is only reachable once from sourceStop
                val newArrTime = desDep + walkTime
                earliestReadyToBoardTimePerNbLegsAndStop[0][toStopIndex] = newArrTime
                earliestReadyToBoardTimePerStop[toStopIndex] = newArrTime
                if (toStopIndex == targetStopIndex) {
                    earliestArrAtTargetPerNbLegs[0] = newArrTime
                    earliestArrAtTarget = newArrTime
                }
                markedStopIndices.add(toStopIndex)
            }
        }

        for (nbLegs in 1..maxNbLegs) {
            // step 1: accumulate first RouteElements in Route which are accessible from marked Stops
            // in the paper the first Stop, not the first RouteElement is collected. It can be that one Stop occurs more than once in a Route, hence it is better to work with RouteElements
            firstRouteElementIndexPerAccumulatedRouteIndex.clear()
            markedStopIndices.forEach { markedStopIndex ->
                val nbRoutesAtStop = raptorData.getNbOfRoutesAtStop(markedStopIndex)
                val startIndexOfStopInStopRoutesArray = raptorData.getStartIndexOfStopBlockInStopRoutes(markedStopIndex)
                (0 until nbRoutesAtStop).forEach { routeIndexAtStop ->
                    val routeIndex = raptorData.getRouteIndexOutOfStopRoutesArray(
                        startIndexOfStopInStopRoutesArray,
                        routeIndexAtStop
                    )
                    val firstRouteElementIndex = raptorData.getFirstRouteElementIndexOfStopOutOfStopRoutesArray(
                        startIndexOfStopInStopRoutesArray,
                        routeIndexAtStop
                    )
                    if (firstRouteElementIndex < firstRouteElementIndexPerAccumulatedRouteIndex.getOrElse(routeIndex) { Int.MAX_VALUE }) {
                        firstRouteElementIndexPerAccumulatedRouteIndex[routeIndex] = firstRouteElementIndex
                    }
                }
            }
            markedStopIndices.clear()

            // step 2: traverse accumulated Routes from marked RouteElement to last RouteElement
            firstRouteElementIndexPerAccumulatedRouteIndex.forEach { (routeIndex, firstRouteElementIndex) ->
                var actTripIndex = -1 // start index of actual trip in stopTimesArray
                val nbRouteElements = raptorData.getNbOfStopsInRoute(routeIndex)
                ((firstRouteElementIndex) until (nbRouteElements - 1)).forEach { actRouteElementIndex ->
                    val actStopIndex = raptorData.getStopIndexOfRouteElementIndex(routeIndex, actRouteElementIndex)
                    // step 2a: update ready-to-board-time at reached stops
                    if (firstRouteElementIndex < actRouteElementIndex) {
                        if (actTripIndex != -1) {
                            val arrTime = raptorData.getArrTime(actTripIndex, actRouteElementIndex)
                            val readyToBoardTime =
                                arrTime + raptorData.getMinimalTransferTime(actStopIndex) // in the paper the minimal transfer time is not added at this point (?)
                            if (readyToBoardTime < min(
                                    earliestReadyToBoardTimePerStop[actStopIndex],
                                    earliestArrAtTarget
                                )
                            ) {
                                earliestReadyToBoardTimePerNbLegsAndStop[nbLegs][actStopIndex] = readyToBoardTime
                                earliestReadyToBoardTimePerStop[actStopIndex] = readyToBoardTime
                                if (actStopIndex == targetStopIndex) {
                                    earliestArrAtTargetPerNbLegs[nbLegs] = arrTime
                                    earliestArrAtTarget = arrTime
                                }
                                markedStopIndices.add(actStopIndex)
                            }
                        }
                    }
                    // step 2b: hop on if possible
                    val earliestPossibleDepTime = earliestReadyToBoardTimePerNbLegsAndStop[nbLegs - 1][actStopIndex]
                    if (actTripIndex == -1) actTripIndex =
                        raptorData.getEarliestTrip(routeIndex, actRouteElementIndex, earliestPossibleDepTime)
                    else {
                        if (earliestPossibleDepTime <= raptorData.getDepTime(actTripIndex, actRouteElementIndex)) {
                            actTripIndex =
                                raptorData.getEarliestTrip(routeIndex, actRouteElementIndex, earliestPossibleDepTime)
                        }
                    }
                }
            }

            // step 3: process footpaths from marked stops
            if (markedStopIndices.isEmpty()) break
            stopIndicesToMarkFromFootpaths.clear()
            markedStopIndices.forEach { markedStopIndex ->
                val nbOfOutgoingFootpaths = raptorData.getNbOfOutgoinFootpathsAtStop(markedStopIndex)
                val startIndexOfStopInFootpathsArray =
                    raptorData.getStartIndexOfStopBlockInFootpathsArray(markedStopIndex)
                (0 until nbOfOutgoingFootpaths).forEach { footpathIndex ->
                    val toStopIndex = raptorData.getToStopIndex(startIndexOfStopInFootpathsArray, footpathIndex)
                    val walkingTime = raptorData.getWalkTime(startIndexOfStopInFootpathsArray, footpathIndex)
                    val arrTimeAtToStop =
                        earliestReadyToBoardTimePerNbLegsAndStop[nbLegs][markedStopIndex] + walkingTime
                    earliestReadyToBoardTimePerNbLegsAndStop[nbLegs][toStopIndex] =
                        min(earliestReadyToBoardTimePerNbLegsAndStop[nbLegs][toStopIndex], arrTimeAtToStop)
                    earliestReadyToBoardTimePerStop[toStopIndex] =
                            // in the paper earliestReadyToBoardTimePerStop is not updated at this point (?)
                        min(earliestReadyToBoardTimePerStop[toStopIndex], arrTimeAtToStop)
                    if (toStopIndex == targetStopIndex) {
                        earliestArrAtTarget = min(earliestArrAtTarget, arrTimeAtToStop)
                        earliestArrAtTargetPerNbLegs[nbLegs] = earliestArrAtTarget
                        stopIndicesToMarkFromFootpaths.add(toStopIndex)
                    }
                }
            }
            markedStopIndices.addAll(stopIndicesToMarkFromFootpaths)
        }
        val res = (0 until maxNbLegs).map { nbTransfers ->
            NbLegsEarliestArrPair(
                nbTransfers,
                earliestArrAtTargetPerNbLegs[nbTransfers]
            )
        }.filter { it.earliestArrTime < Int.MAX_VALUE }
        log.info { LogEntryManager.endLogEntry() }
        return res
    }

    fun route(fromStop: Stop, toStop: Stop, desDepTimeHHMMSS: String): List<NbLegsEarliestArrPair> {
        return route(fromStop, toStop, hHMMSSToSeconds(desDepTimeHHMMSS))
    }
}