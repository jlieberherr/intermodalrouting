package ch.ttools.routers

import ch.ttools.datastructures.pt.Stop

interface RoutingCore<T> {
    fun route(fromStop: Stop, toStop: Stop, desDep: Int): List<T>
}

data class NbLegsEarliestArrPair(val nbLegs: Int, val earliestArrTime: Int)