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
    val metaData = TimetableMetaData(startDate, endDate)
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

    val operatorPerTripId = this.trips.values.map { it.trip_id to operatorPerId[this.routes[it.route_id]?.agency_id] }.toMap()

    val everyDayODP = metaData.getConstOperatingDayPeriod(1)
    val tripSectionsPerTripId = mutableMapOf<String, MutableList<TripSection>>()
    this.stop_times.values.groupBy { it.trip_id }.forEach { it ->
        val tripId = it.key
        val stopTimes = it.value.sortedBy { it.stop_sequence }
        val firstDep = stopTimes[0].departure_time
        val shift = firstDep - (firstDep.nonNegativeModulo(NUMBER_SECONDS_PER_DAY))
        if (tripId != null) {
            stopTimes.zipWithNext().forEach {
                val fromStop = stopsPerId[it.first.stop_id]
                if (fromStop != null) {
                    val toStop = stopsPerId[it.second.stop_id]
                    if (toStop != null) {
                        tripSectionsPerTripId.getOrPut(tripId, ::mutableListOf) += TripSection(
                                fromStop,
                                toStop,
                                it.first.departure_time - shift,
                                it.second.arrival_time - shift,
                                everyDayODP, // TODO("not implemented yet; respect time shift!!)
                                when (it.first.pickup_type) {
                                    0, 2, 3 -> true
                                    else -> false
                                },
                                when (it.second.drop_off_type) {
                                    0, 2, 3 -> true
                                    else -> false
                                },
                                operatorPerTripId[tripId] ?: Operator.DEFAULT_OPERATOR
                        )
                    }
                }
            }
        }
    }

    val tripPerId = this.trips.values.map {
        it.trip_id to Trip(it.trip_id, tripSectionsPerTripId.getOrPut(it.trip_id, ::mutableListOf).toList())
    }.toMap()

    return Timetable(
            metaData,
            stopPerId = stopsPerId,
            footpaths = footpaths,
            operatorPerId = operatorPerId,
            tripPerId = tripPerId,
            operatingDayPeriodPerId = mapOf(everyDayODP.id to everyDayODP)
    )
}