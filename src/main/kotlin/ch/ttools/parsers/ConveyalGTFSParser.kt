package ch.ttools.parsers

import ch.ttools.datastructures.pt.Stop
import ch.ttools.datastructures.pt.Timetable
import ch.ttools.datastructures.pt.TimetableMetaData
import ch.ttools.datastructures.pt.TripSection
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
        Stop(
                it.stop_id,
                it.stop_code ?: "",
                it.stop_name ?: "",
                it.stop_lon, it.stop_lon)

    }
    val stopsPerId = stops.map { it.id to it }.toMap()
    val tripSectionsPerTripId = mutableMapOf<String, MutableList<TripSection>>()
    this.stop_times.values.forEach {
        val tripId = it.trip_id
        val fromStop = stopsPerId[it.stop_id]
        if (fromStop != null) {
            tripSectionsPerTripId.getOrPut(tripId, ::mutableListOf) += TripSection(fromStop, fromStop, it.arrival_time, it.departure_time)
        }
    }
    return Timetable(TimetableMetaData(startDate, endDate), stopsPerId = stopsPerId)
}