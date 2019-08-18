package ch.ttools.datastructures.pt

import com.conveyal.gtfs.GTFSFeed

/**
 * Represents a public transit timetable.
 */
class Timetable {
    val stops: List<Stop>

    constructor(gtfsFeed: GTFSFeed) {
        /**
         * Constructs a [Timetable] object from a [gtfsFeed].
         * @return the timetable.
         */
        this.stops = gtfsFeed.stops.values.map {
            Stop(
                    it.stop_id,
                    it.stop_code ?: "",
                    it.stop_name ?: "",
                    it.stop_lon, it.stop_lon)

        }
        val stopPerStopId: Map<String, Stop> = this.stops.map { it.id to it }.toMap()
        val tripSectionsPerTripId = mutableMapOf<String, MutableList<TripSection>>()
        gtfsFeed.stop_times.values.forEach {
            val tripId = it.trip_id
            val fromStop = stopPerStopId[it.stop_id]
            if (fromStop != null) {
                tripSectionsPerTripId.getOrPut(tripId, ::mutableListOf) += TripSection(fromStop, fromStop, it.arrival_time, it.departure_time)
            }
        }
        println(tripSectionsPerTripId.size)
        println(tripSectionsPerTripId.values.flatten().size)
    }
}