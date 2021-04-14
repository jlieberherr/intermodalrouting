package ch.ttools.parsers

import ch.ttools.datastructures.pt.*
import ch.ttools.utils.LogEntryManager
import ch.ttools.utils.rangeTo
import com.conveyal.gtfs.GTFSFeed
import com.conveyal.gtfs.model.Service
import mu.KotlinLogging
import java.time.DayOfWeek
import java.util.zip.ZipFile

private val log = KotlinLogging.logger {}

fun main(args: Array<String>) {
    val ttOriginal = parseGTFS(args[0]).toTimetable()
    ttOriginal.compress()
}

fun parseGTFS(path: String): GTFSFeed {
    log.info { LogEntryManager.startLogEntry("reading GTFS-feed from $path") }
    val feed = GTFSFeed()
    feed.loadFromFile(ZipFile(path))
    log.info { LogEntryManager.endLogEntry() }
    return feed
}

/**
 * Constructs a [Timetable] object from the [GTFSFeed].
 * @return the timetable.
 */
fun GTFSFeed.toTimetable(): Timetable {
    log.info { LogEntryManager.startLogEntry("transforming GTFS-feed to Timetable") }
    // if start or end date are not defined in feed-info, pick first and last date from dates of service
    val startDate = this.getFeedInfo()?.feed_start_date
            ?: this.services.values.map { it.calendar }.map { it.start_date }.min()
            ?: throw IllegalStateException("cannot find a useful start date in feed")
    val endDate = this.getFeedInfo()?.feed_end_date
            ?: this.services.values.map { it.calendar }.map { it.end_date }.max()
            ?: throw IllegalStateException("cannot find a useful end date in feed")
    val stops = this.stops.values.map {
        Stop(it.stop_id, it.stop_code ?: "", it.stop_name ?: "", it.stop_lon, it.stop_lat)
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

    val operatorPerTripId = this.trips.values.map {
        it.trip_id to operatorPerId[this.routes[it.route_id]?.agency_id]
    }.toMap()

    val routeTypePerTripId = this.trips.values.map {
        it.trip_id to this.routes[it.route_id]?.route_type
    }.toMap()

    val serviceIdPerTripId = this.trips.values.map { it.trip_id to it.service_id }.toMap()

    val bitFieldPerOldId = mutableMapOf<String, List<Boolean>>()
    // we work with a list because "equals" in arrays does not respect the content
    this.services.map { (oldId, service) ->
        if (bitFieldPerOldId.containsKey(oldId)) throw IllegalStateException("$oldId not unique.")
        bitFieldPerOldId[oldId] = createBitFieldFromService(metaData, service)
    }
    val (bitFieldPerNewId, newIdPerOldId) = aggregateSortAndReindexBitFields(bitFieldPerOldId)
    val operatingDayPeriodPerNewId = bitFieldPerNewId.map {
        it.key to OperatingDayPeriod(it.key, it.value)
    }.toMap()
    val tripSectionsPerTripId = mutableMapOf<String, MutableList<TripSection>>()
    log.info { LogEntryManager.startLogEntry("processing stop_times") }
    this.stop_times.values.groupBy { it.trip_id }.forEach { it ->
        val tripId = it.key
        val stopTimes = it.value.sortedBy { it.stop_sequence }
        stopTimes.zipWithNext().forEach {
            val fromStop = stopsPerId[it.first.stop_id]
            if (fromStop != null) {
                val toStop = stopsPerId[it.second.stop_id]
                if (toStop != null) {
                    tripSectionsPerTripId.getOrPut(tripId, ::mutableListOf) += TripSection(
                            fromStop,
                            toStop,
                            it.first.departure_time,
                            it.second.arrival_time,
                            when (it.first.pickup_type) {
                                0, 2, 3 -> true
                                else -> false
                            },
                            when (it.second.drop_off_type) {
                                0, 2, 3 -> true
                                else -> false
                            }
                    )
                }
            }
        }
    }
    log.info { LogEntryManager.endLogEntry() }
    log.info { LogEntryManager.startLogEntry("processing trips") }
    val tripPerId = this.trips.values.map {
        val serviceId = serviceIdPerTripId[it.trip_id]
                ?: throw IllegalStateException("No service_id for trip_id ${it.trip_id}.")
        val newOperatingDayPeriodId: Int = newIdPerOldId[serviceId] ?: error("There must be a new id for every old id.")
        val actOperatingDayPeriod = operatingDayPeriodPerNewId[newOperatingDayPeriodId]
                ?: error("There must be a OperatingDayPeriod for every new id.")
        it.trip_id to Trip(
                it.trip_id,
                tripSectionsPerTripId.getOrPut(it.trip_id, ::mutableListOf).toList(),
                operatingDays = actOperatingDayPeriod,
                operator = operatorPerTripId[it.trip_id] ?: error("No Operator for Trip ${it.trip_id}"),
                tripType = TripType.getById(routeTypePerTripId[it.trip_id] ?: TripType.UNDEFINED.id)
        )
    }.toMap()
    log.info { LogEntryManager.endLogEntry() }

    val tt = Timetable(
            metaData,
            stopPerId = stopsPerId,
            footpaths = footpaths,
            operatorPerId = operatorPerId,
            tripPerId = tripPerId,
            operatingDayPeriodPerId = operatingDayPeriodPerNewId
    )
    log.info { "Timetable statistics: $tt" }
    log.info { LogEntryManager.endLogEntry() }
    return tt
}

fun createBitFieldFromService(metaData: TimetableMetaData, service: Service): List<Boolean> {
    val firstDayOfService = service.calendar.start_date
    val indexFirstDay = metaData.getDayIndex(firstDayOfService)
    val lastDayOfService = service.calendar.end_date
    metaData.getDayIndex(lastDayOfService) // to assure that last date of service is within timetable period
    val bitField = BooleanArray(metaData.getNbDays()) { false }.toMutableList()
    (firstDayOfService..lastDayOfService).withIndex().forEach { (ind, date) ->
        bitField[ind + indexFirstDay] = when (date.dayOfWeek) {
            DayOfWeek.SUNDAY -> service.calendar.sunday == 1
            DayOfWeek.MONDAY -> service.calendar.monday == 1
            DayOfWeek.TUESDAY -> service.calendar.tuesday == 1
            DayOfWeek.WEDNESDAY -> service.calendar.wednesday == 1
            DayOfWeek.THURSDAY -> service.calendar.thursday == 1
            DayOfWeek.FRIDAY -> service.calendar.friday == 1
            DayOfWeek.SATURDAY -> service.calendar.saturday == 1
            else -> throw IllegalArgumentException("Not a valid day of week: ${date.dayOfWeek}")
        }
    }
    service.calendar_dates.values.forEach { calendarDate ->
        val dayIndex = metaData.getDayIndex(calendarDate.date)
        bitField[dayIndex] = when (calendarDate.exception_type) {
            1 -> true
            2 -> false
            else -> throw IllegalStateException("exception_type must be 0 or 1, but is ${calendarDate.exception_type}")
        }
    }
    return bitField
}

data class AggregateAndReindexBitFieldsResult(val bitFieldPerNewId: Map<Int, List<Boolean>>,
                                              val newIdPerOldId: Map<String, Int>)

fun aggregateSortAndReindexBitFields(bitFieldPerOldId: Map<String, List<Boolean>>): AggregateAndReindexBitFieldsResult {
    val gpd = bitFieldPerOldId.toList().groupBy(
            keySelector = { (_, bF) -> bF },
            valueTransform = { (id, _) -> id }).toList().sortedBy { aBF -> -aBF.first.count { it } }

    val newIdPerOldId = mutableMapOf<String, Int>()
    val bFPerNewId = mutableMapOf<Int, List<Boolean>>()

    gpd.forEachIndexed { newId, (bF, oldIds) ->
        bFPerNewId[newId] = bF
        oldIds.forEach { oldId -> newIdPerOldId[oldId] = newId }
    }
    return AggregateAndReindexBitFieldsResult(bFPerNewId, newIdPerOldId)
}