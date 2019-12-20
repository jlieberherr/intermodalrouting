package ch.ttools.routers.raptors

import ch.ttools.datastructures.pt.Stop
import ch.ttools.datastructures.pt.Trip

class StopSequence(val stops: List<Stop>) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as StopSequence

        if (stops != other.stops) return false

        return true
    }

    override fun hashCode(): Int {
        return stops.hashCode()
    }
}

fun getRaptorRoutesPerStopSequence(trips: List<Trip>): Map<StopSequence, List<List<Trip>>>? {
    // TODO("implement this")
    val tripsPerStopSequence = trips.groupBy { it.stopSequence }
    val tripListsPerStopSequence = mutableMapOf<StopSequence, List<List<Trip>>>()
    return null
}