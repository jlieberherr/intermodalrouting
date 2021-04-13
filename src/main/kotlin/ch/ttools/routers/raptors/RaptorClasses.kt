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
        }
        // TODO("check that no trip overtakes another and test this. Eventually some of the tests in SimpleRaptorDataTest should be moved to RaptorClassesTest")
    }

    val stopSequence = if (trips.isEmpty()) StopSequence(listOf()) else trips.toList()[0].stopSequence
    val nbTrips = trips.size
}