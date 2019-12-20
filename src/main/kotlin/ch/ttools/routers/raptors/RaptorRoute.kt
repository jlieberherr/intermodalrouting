package ch.ttools.routers.raptors

import ch.ttools.datastructures.pt.Stop

class RaptorRoute(val stops: List<Stop>) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as RaptorRoute

        if (stops != other.stops) return false

        return true
    }

    override fun hashCode(): Int {
        return stops.hashCode()
    }
}