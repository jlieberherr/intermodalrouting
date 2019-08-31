package ch.ttools.parsers

import ch.ttools.datastructures.pt.*
import com.conveyal.gtfs.GTFSFeed
import java.util.zip.ZipFile


fun main(args: Array<String>) {
    parseGTFS(args[0]).toTimetable()
}

fun parseGTFS(path: String): GTFSFeed {
    val feed = GTFSFeed()
    feed.loadFromFile(ZipFile(path))
    return feed
}

/**
 * Constructs a [Timetable] object from the [GTFSFeed].
 * @return the timetable.
 */
fun GTFSFeed.toTimetable(): Timetable {
    // if start or end date are not defined in feed-info, pick first and last date from dates of service
    val startDate = this.getFeedInfo()?.feed_start_date ?: this.datesOfService?.min()
    ?: throw IllegalStateException("no start date defined in feed")
    val endDate = this.getFeedInfo()?.feed_end_date ?: this.datesOfService?.max()
    ?: throw IllegalStateException("no end date defined in feed")
    val stops = this.stops.values.map {
        Stop(it.stop_id, it.stop_code ?: "", it.stop_name ?: "", it.stop_lon, it.stop_lon)
    }
    val stopsPerId = stops.map { it.id to it }.toMap()
    val footpaths = this.transfers.values.mapNotNull {
        when (it.transfer_type) {
            2 -> {
                val fromStop = stopsPerId[it.from_stop_id]
                val toStop = stopsPerId[it.to_stop_id]
                if (fromStop != null && toStop != null) {
                    Footpath(fromStop, toStop, it.min_transfer_time)
                } else {
                    null
                }
            }
            else -> null
        }
    }
    val operatorPerId = this.agency.values.map { it.agency_id to Operator(it.agency_id, it.agency_name) }.toMap()

    val tripSectionsPerTripId = mutableMapOf<String, MutableList<TripSection>>()
    this.stop_times.values.forEach {
        val tripId = it.trip_id
        val fromStop = stopsPerId[it.stop_id]
        if (fromStop != null) {
            tripSectionsPerTripId.getOrPut(tripId, ::mutableListOf) += TripSection(fromStop, fromStop, it.arrival_time, it.departure_time)
            // TODO("from-to-stop, dep-arr and operation-day correctly")
        }
    }

    val tripPerId = this.trips.values.map {
        it.trip_id to Trip(it.trip_id, tripSectionsPerTripId.getOrPut(it.trip_id, ::mutableListOf).toList())
    }.toMap()

    return Timetable(
            TimetableMetaData(startDate, endDate),
            stopPerId = stopsPerId,
            footpaths = footpaths,
            operatorPerId = operatorPerId,
            tripPerId = tripPerId
    )
}