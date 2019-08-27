package ch.ttools.datastructures.pt

import com.conveyal.gtfs.GTFSFeed
import java.time.LocalDate

/**
 * Represents a public transit timetable.
 */
class Timetable {
    val stops: List<Stop>
    val startDate: LocalDate
    val endDate: LocalDate

    constructor(gtfsFeed: GTFSFeed) {
        /**
         * Constructs a [Timetable] object from a [gtfsFeed].
         * @return the timetable.
         */
        // if start or end date are not defined in feed-info, pick first and last date from dates of service
        startDate = gtfsFeed.getFeedInfo()?.feed_start_date ?: gtfsFeed.datesOfService?.min()
                ?: throw IllegalStateException("no start date defined in feed")
        endDate = gtfsFeed.getFeedInfo()?.feed_end_date ?: gtfsFeed.datesOfService?.max()
                ?: throw IllegalStateException("no end date defined in feed")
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