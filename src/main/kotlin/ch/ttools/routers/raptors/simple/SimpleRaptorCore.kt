package ch.ttools.routers.raptors.simple

import ch.ttools.datastructures.pt.Stop
import ch.ttools.routers.NbLegsEarliestArrPair
import ch.ttools.routers.RoutingCore
import java.time.LocalDateTime

class SimpleRaptorCore(val raptorData: SimpleRaptorData, maxNbTransfers: Int = 15) : RoutingCore<NbLegsEarliestArrPair> {

    val earliestArrPerRoundAndStop = Array(maxNbTransfers) { IntArray(raptorData.indexPerUsedStop.size) { Int.MAX_VALUE } }
    val earliestArrPerStop = IntArray(raptorData.indexPerUsedStop.size) { Int.MAX_VALUE }

    fun init() {
        earliestArrPerRoundAndStop.onEach { it.onEach { Int.MAX_VALUE } }
        earliestArrPerStop.onEach { Int.MAX_VALUE }
    }

    override fun route(fromStop: Stop, toStop: Stop, desDep: LocalDateTime): List<NbLegsEarliestArrPair> {
        return listOf()
    }
}