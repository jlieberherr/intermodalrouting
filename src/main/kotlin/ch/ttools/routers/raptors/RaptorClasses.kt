package ch.ttools.routers.raptors

import ch.ttools.datastructures.pt.Stop
import ch.ttools.datastructures.pt.Trip

data class StopSequence(val stops: List<Stop>)

data class RaptorRoute(val trips: Set<Trip>) {
    init {
        if (trips.size >= 2) {
            val lTrips = trips.toList()
            val stopSequence = lTrips[0].stopSequence
            for (i in 1 until lTrips.size) {
                if (lTrips[i].stopSequence != stopSequence) {
                    throw IllegalStateException("stopSequences in $trips are not unique")
                }
            }
            for (i in 0 until lTrips.size - 1) {
                for (j in 1 until lTrips.size) {
                    if (!(lTrips[i].canBePutToSameRaptorRoute(lTrips[j])))
                        throw IllegalStateException("Trip ${lTrips[i]} and ${lTrips[j]} cannot be put to same RaptorRoute")
                }
            }
        }
    }

    val stopSequence = if (trips.isEmpty()) StopSequence(listOf()) else trips.toList()[0].stopSequence
    val nbTrips = trips.size
}