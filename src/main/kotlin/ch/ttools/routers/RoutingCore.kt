package ch.ttools.routers

import ch.ttools.datastructures.pt.Stop
import java.time.LocalDateTime

interface RoutingCore<T> {
    fun route(fromStop: Stop, toStop: Stop, desDep: LocalDateTime): List<T>
}

data class NbLegsEarliestArrPair(val nbLegs: Int, val earliestArrTime: Int)