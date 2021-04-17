package ch.ttools.datastructures.pt

import ch.ttools.parsers.*
import ch.ttools.utils.CSV_DELIMITER
import ch.ttools.utils.LogEntryManager
import ch.ttools.utils.getCSVParser
import mu.KotlinLogging
import org.apache.commons.csv.CSVFormat
import org.apache.commons.csv.CSVPrinter
import java.io.File
import java.io.FileWriter
import java.nio.file.Path
import java.nio.file.Paths
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import kotlin.reflect.KClass
import kotlin.reflect.full.findAnnotation
import kotlin.reflect.full.memberProperties

private val log = KotlinLogging.logger {}

/**
 * Container for meta-data of a [Timetable].
 */

class TimetableMetaData(@CSVColumn("start_date", 1) val startDate: LocalDate,
                        @CSVColumn("end_date", 2) val endDate: LocalDate) {

    companion object {
        fun createFromCSVFile(pathToFolder: String, fileName: String): TimetableMetaData {
            val parser = getCSVParser(pathToFolder, fileName)
            val records = parser.records
            if (records.size != 1) throw IllegalStateException("csv for ${TimetableMetaData::class.simpleName} has ${records.size} lines, but must have exactly one line.")
            val theRecord = records[0]
            val colNameStartDate = TimetableMetaData::startDate.findAnnotation<CSVColumn>()?.columnName
                    ?: error("cannont be null")
            val colNameEndDate = TimetableMetaData::endDate.findAnnotation<CSVColumn>()?.columnName
                    ?: error("cannont be null")
            return TimetableMetaData(LocalDate.parse(theRecord[colNameStartDate]), LocalDate.parse(theRecord[colNameEndDate]))
        }
    }

    fun getNbDays(): Int {
        return getDayIndex(endDate) + 1
    }

    fun getDayIndex(date: LocalDate): Int {
        if (date < startDate || date > endDate) throw IllegalArgumentException("$date is not between $startDate and $endDate")
        return ChronoUnit.DAYS.between(startDate, date).toInt()
    }

    override fun toString(): String {
        return "TimetableMetaData(startDate=$startDate, endDate=$endDate)"
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as TimetableMetaData

        if (startDate != other.startDate) return false
        if (endDate != other.endDate) return false

        return true
    }

    override fun hashCode(): Int {
        var result = startDate.hashCode()
        result = 31 * result + endDate.hashCode()
        return result
    }
}

/**
 * Represents a public transport timetable.
 */
class Timetable(@CSVFile("meta_data", TimetableMetaData::class, 1) val metaData: TimetableMetaData,
                @CSVFile("trips", Trip::class, 7) val tripPerId: Map<String, Trip> = mapOf(),
                @CSVFile("stops", Stop::class, 2) val stopPerId: Map<String, Stop> = mapOf(),
                @CSVFile("footpaths", Footpath::class, 3) val footpaths: List<Footpath> = listOf(),
                @CSVFile("operators", Operator::class, 4) val operatorPerId: Map<String, Operator> = mapOf(),
                @CSVFile("operating_day_periods", OperatingDayPeriod::class, 5) val operatingDayPeriodPerId: Map<Int, OperatingDayPeriod> = mapOf(),
                @CSVFile("trip_connectors", TripConnector::class, 8) val tripConnectors: List<TripConnector> = listOf()) {
    init {
        log.info { LogEntryManager.startLogEntry("validating Timetable") }
        fun <T> checkContained(setToBeContained: Set<T>, setToContain: Set<T>,
                               classToTest: String?, colNameToBeContained: String, colNameToContain: String) {
            val diff = setToBeContained.minus(setToContain)
            if (diff.isNotEmpty()) {
                throw IllegalStateException("There are ${diff.size} ${classToTest}s in " +
                        "$colNameToBeContained which are not in $colNameToContain: ${diff.joinToString()}")
            }
        }

        val allStopsInStopPerId = stopPerId.values.toSet()
        val allStopsInTrips = tripPerId.values.flatMap { t ->
            t.tripSections.flatMap { tS ->
                listOf(tS.fromStop, tS.toStop)
            }
        }.toSet()
        checkContained(allStopsInTrips, allStopsInStopPerId, Stop::class.simpleName, ::tripPerId.name, ::stopPerId.name)

        val allStopsInFootpaths = footpaths.flatMap { fp -> listOf(fp.fromStop, fp.toStop) }.toSet()
        checkContained(allStopsInFootpaths, allStopsInStopPerId,
                Stop::class.simpleName, ::footpaths.name, ::stopPerId.name)

        val allTripSectionsInTripConnectors =
                tripConnectors.flatMap { listOf(it.fromTripSection, it.toTripSection) }.toSet()
        checkContained(allTripSectionsInTripConnectors, tripPerId.values.flatMap { it.tripSections }.toSet(),
                TripSection::class.simpleName, ::tripPerId.name, ::tripConnectors.name)

        // if all TripSections in a TripConnector are in a TripSection of a Trip,
        // all Stops in a TripConnector are in stopPerId
        // (because we test before, that all Stops in a TripSection of a Trip are in stopPerId).

        val allOperatorsInTrips = tripPerId.values.map { it.operator }.toSet()
        checkContained(allOperatorsInTrips, operatorPerId.values.toSet(),
                Operator::class.simpleName, ::tripPerId.name, ::operatorPerId.name)

        val occurringTimeZones = operatorPerId.values.groupingBy { it.timeZone }.eachCount()
        if (occurringTimeZones.size > 1) {
            log.warn { "Time zone not unique: $occurringTimeZones" }
        }

        val allOperationDayPeriodsInTrips = tripPerId.values.map { it.operatingDays }.toSet()
        checkContained(allOperationDayPeriodsInTrips, operatingDayPeriodPerId.values.toSet(),
                OperatingDayPeriod::class.simpleName, ::tripPerId.name, ::operatingDayPeriodPerId.name)

        operatingDayPeriodPerId.values.forEach { oDP ->
            if (oDP.operatingDays.size != this.getNbDays())
                throw IllegalStateException("$oDP " + "contains ${oDP.operatingDays.size} days, " +
                        "but ${Timetable::class.simpleName} contains ${getNbDays()} days")
        }
        log.info { LogEntryManager.endLogEntry() }
    }

    class Builder {
        var metaData: TimetableMetaData? = null
        var stopPerId: Map<String, Stop>? = null
        var footpaths: List<Footpath>? = null
        var operatorPerId: Map<String, Operator>? = null
        var operatingDayPeriodPerId: Map<Int, OperatingDayPeriod>? = null
        var tripSectionsPerTripId: Map<String, List<TripSection>>? = null
        var tripPerId: Map<String, Trip>? = null
        var tripConnectors: List<TripConnector>? = null
        fun build(): Timetable {
            return Timetable(
                    metaData ?: error("metaData must be specified"),
                    tripPerId ?: mapOf(),
                    stopPerId ?: mapOf(),
                    footpaths ?: listOf(),
                    operatorPerId ?: mapOf(),
                    operatingDayPeriodPerId ?: mapOf(),
                    tripConnectors ?: listOf()
            )
        }
    }

    fun getNbDays(): Int {
        return metaData.getNbDays()
    }

    fun getDayIndex(date: LocalDate): Int {
        return metaData.getDayIndex(date)
    }

    @CSVFile("trip_sections", TripSection::class, 6)
    val allTripSections = tripPerId.values.flatMap { it.tripSections }

    override fun toString(): String {
        return "Timetable(startDate=${metaData.startDate}, endDate=${metaData.endDate}, " +
                "#Stops=${stopPerId.size}, " +
                "#Footpaths=${footpaths.size}, " +
                "#Trips=${tripPerId.size}, " +
                "#TripSections=${allTripSections.size}, " +
                "#TripConnectors=${tripConnectors.size} " +
                "#Operators=${operatorPerId.size}, " +
                "#OperatingDayPeriods=${operatingDayPeriodPerId.size})"
    }

    fun compress(): Timetable {
        log.info { LogEntryManager.startLogEntry("compressing Timetable") }
        log.info { "Timetable before compression:$this" }
        if (tripPerId.isEmpty()) {
            log.info { "No Trips, nothing to compress." }
            log.info { LogEntryManager.endLogEntry() }
            return this
        } else {
            data class TripIdentifier(val tripSections: List<TripSection>, val operator: Operator, val tripType: TripType)

            val newTripPerId = mutableMapOf<String, Trip>()
            val maxSoFar = operatingDayPeriodPerId.keys.maxOrNull() ?: 0
            val newOperatingDayPeriodPerId = mutableMapOf<Int, OperatingDayPeriod>()
            val idPerBitfield = operatingDayPeriodPerId.map { (k, v) -> v.operatingDays to k }.toMap().toMutableMap()
            tripPerId.values.groupBy { TripIdentifier(it.tripSections, it.operator, it.tripType) }.forEach { (tripIdentifier, collectionOfEquivalentTrips) ->
                if (collectionOfEquivalentTrips.size == 1) {
                    val uniqueTrip = collectionOfEquivalentTrips[0]
                    newTripPerId[uniqueTrip.id] = uniqueTrip
                    newOperatingDayPeriodPerId[uniqueTrip.operatingDays.id] = uniqueTrip.operatingDays
                } else {
                    val potNewTripId = collectionOfEquivalentTrips.map { it.id }.sorted().joinToString(separator = "_")
                    val newTripId = if (!tripPerId.containsKey(potNewTripId)) potNewTripId else collectionOfEquivalentTrips[0].id
                    val newBitField = combineOr(collectionOfEquivalentTrips.map { it.operatingDays.operatingDays })
                    val potODPId = idPerBitfield[newBitField]
                    if (potODPId != null) {
                        val oldODP = operatingDayPeriodPerId[potODPId]
                        if (oldODP != null) newOperatingDayPeriodPerId[potODPId] = oldODP
                        // if not, must exist already in newOperatingDayPeriodPerId
                    }
                    val newODPId = potODPId ?: run {
                        val newId = maxOf(maxSoFar, newOperatingDayPeriodPerId.keys.maxOrNull() ?: 0) + 1
                        val newODP = OperatingDayPeriod(newId, newBitField)
                        newOperatingDayPeriodPerId[newId] = newODP
                        idPerBitfield[newODP.operatingDays] = newId
                        newId
                    }
                    val newTrip = Trip(
                            newTripId,
                            tripIdentifier.tripSections.map { it.clone() },
                            tripIdentifier.operator,
                            newOperatingDayPeriodPerId[newODPId]!!,
                            tripIdentifier.tripType
                    )
                    newTripPerId[newTripId] = newTrip
                }
            }
            val ttCompressed = Timetable(metaData, HashMap(newTripPerId), stopPerId, footpaths, operatorPerId, HashMap(newOperatingDayPeriodPerId), tripConnectors)
            log.info { "Timetable after compression: $ttCompressed" }
            log.info { LogEntryManager.endLogEntry() }
            return ttCompressed
        }
    }

    fun filterToDatePeriod(fromDate: LocalDate, toDate: LocalDate): Timetable {
        log.info { LogEntryManager.startLogEntry("filtering timetable from $fromDate to $toDate") }
        if (this.metaData.startDate > fromDate) throw IllegalArgumentException("fromDate ($fromDate) is not >= startDate (${this.metaData.startDate}) of Timetable")
        if (this.metaData.endDate < toDate) throw IllegalArgumentException("toDate ($toDate) is not <= endDate (${this.metaData.endDate}) of Timetable")

        val newOperatingDayPeriodsPerId = operatingDayPeriodPerId.filter { (_, oDP) ->
            oDP.hasOperatingDayInPeriod(fromDate, toDate, this)
        }.map { (id, oDP) ->
            id to oDP.cutOperatingDayPeriod(fromDate, toDate, this)
        }.toMap()

        val newTripsPerid = tripPerId.filter { (_, aTrip) ->
            aTrip.operatingDays.hasOperatingDayInPeriod(fromDate, toDate, this)
        }.map { (id, trip) ->
            id to Trip(
                    id,
                    trip.tripSections.map { TripSection(it.fromStop, it.toStop, it.dep, it.arr, it.boardingAllowed, it.alightingAllowed) },
                    trip.operator,
                    newOperatingDayPeriodsPerId[trip.operatingDays.id] ?: error("cannot be null"),
                    trip.tripType)
        }.toMap()
        val tt = Timetable(
                TimetableMetaData(fromDate, toDate),
                newTripsPerid,
                stopPerId,
                footpaths,
                operatorPerId,
                newOperatingDayPeriodsPerId,
                tripConnectors
        )
        log.info { LogEntryManager.endLogEntry() }
        return tt
    }

    private fun writeElementsToCsv(type: KClass<out Any>, elements: Collection<*>, fullFilePath: Path) {
        val mProps = type.memberProperties
        // test uniqueness
        val orderIndices = mProps.filter { elProp ->
            elProp.findAnnotation<CSVColumn>() != null
        }.map { elProp -> elProp.findAnnotation<CSVColumn>()?.orderIndex }
        if (orderIndices.size != orderIndices.toSet().size) throw IllegalStateException("orderIndex in $type is not unique: $orderIndices.")

        val headers = getSortedHeaders(mProps)
        CSVPrinter(FileWriter(fullFilePath.toString()), CSVFormat.DEFAULT.withDelimiter(CSV_DELIMITER).withHeader(*headers)).use { csvWriter ->
            elements.forEach { el ->
                val csvRow = el?.javaClass?.kotlin?.memberProperties?.filter { elProp ->
                    elProp.findAnnotation<CSVColumn>() != null
                }?.sortedBy { elProp -> elProp.findAnnotation<CSVColumn>()?.orderIndex }?.map { elProp -> formatToString(elProp.get(el)) }
                csvWriter.printRecord(csvRow)
            }
        }
    }

    /**
     * Writes the [Timetable] to CSV-files.
     * @param pathToFolder Folder in which the CSV-files are written.
     */
    fun toCsv(pathToFolder: String) {
        log.info { LogEntryManager.startLogEntry("writing Timetable to CSV-files") }
        val dir = File(pathToFolder)
        if (!dir.exists()) dir.mkdir()
        Timetable::class.memberProperties.filter { ttProp -> ttProp.findAnnotation<CSVFile>() != null }.forEach { ttProp ->
            val fullFileName = Paths.get(pathToFolder, ttProp.findAnnotation<CSVFile>()?.fileName + ".csv")
            val type = ttProp.findAnnotation<CSVFile>()?.type ?: error("Type must be defined.")
            when (val elements = ttProp.get(this)) {
                is List<*> -> {
                    writeElementsToCsv(type, elements, fullFileName)
                }
                is Map<*, *> -> {
                    writeElementsToCsv(type, elements.values, fullFileName)
                }
                is TimetableMetaData -> writeElementsToCsv(type, listOf(elements), fullFileName)
                else -> throw IllegalStateException("type serialization is not implemented yet: ${elements!!::class}")
            }
        }
        log.info { LogEntryManager.endLogEntry() }
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as Timetable

        if (metaData != other.metaData) return false
        if (tripPerId != other.tripPerId) return false
        if (stopPerId != other.stopPerId) return false
        if (setOf(footpaths) != setOf(other.footpaths)) return false
        if (operatorPerId != other.operatorPerId) return false
        if (operatingDayPeriodPerId != other.operatingDayPeriodPerId) return false
        if (setOf(tripConnectors) != setOf(other.tripConnectors)) return false

        return true
    }

    override fun hashCode(): Int {
        var result = metaData.hashCode()
        result = 31 * result + tripPerId.hashCode()
        result = 31 * result + stopPerId.hashCode()
        result = 31 * result + setOf(footpaths).hashCode()
        result = 31 * result + operatorPerId.hashCode()
        result = 31 * result + operatingDayPeriodPerId.hashCode()
        result = 31 * result + setOf(tripConnectors).hashCode()
        return result
    }
}

/**
 * Creates a [Timetable] from CSV-files.
 * @param pathToFolder Folder from which the CSV-files are read.
 * @return The corresponding [Timetable] instance.
 */
fun fromCsv(pathToFolder: String): Timetable {

    log.info { LogEntryManager.startLogEntry("reading Timetable from CSV-files") }
    val builder = Timetable.Builder()

    Timetable::class.memberProperties.filter { ttProp -> ttProp.findAnnotation<CSVFile>() != null }.sortedBy { ttProp ->
        ttProp.findAnnotation<CSVFile>()?.orderIndex
    }.forEach { ttProp ->
        val csvAnnotation = ttProp.findAnnotation<CSVFile>()
        val type = csvAnnotation?.type
        val fileName = csvAnnotation?.fileName ?: error("name cannot be null")
        when (type?.qualifiedName) {
            TimetableMetaData::class.qualifiedName -> {
                builder.metaData = TimetableMetaData.createFromCSVFile(pathToFolder, fileName)
            }
            Stop::class.qualifiedName -> builder.stopPerId = Stop.createFromCSVFile(pathToFolder, fileName)
            Footpath::class.qualifiedName -> builder.footpaths = Footpath.createFromCSVFile(pathToFolder, fileName, builder.stopPerId
                    ?: error("Stops must be read before Footpaths"))
            Operator::class.qualifiedName -> builder.operatorPerId = Operator.createFromCSVFile(pathToFolder, fileName)
            OperatingDayPeriod::class.qualifiedName -> builder.operatingDayPeriodPerId = OperatingDayPeriod.createFromCSVFile(pathToFolder, fileName)
            TripSection::class.qualifiedName -> builder.tripSectionsPerTripId = TripSection.createFromCSVFile(pathToFolder, fileName, builder.stopPerId
                    ?: error("Stops must be read before TripSections"))
            Trip::class.qualifiedName -> builder.tripPerId = Trip.createFromCSVFile(pathToFolder, fileName,
                    builder.tripSectionsPerTripId ?: error("TripSections must be read before Trips"),
                    builder.operatorPerId ?: error("Operators must be read before Trips"),
                    builder.operatingDayPeriodPerId ?: error("OperatingDayPeriods must be read before Trips")
            )
            TripConnector::class.qualifiedName -> builder.tripConnectors = TripConnector.createFromCSVFile(pathToFolder,
                    fileName,
                    builder.tripPerId ?: error("Trips must be read before TripConnectors"),
                    builder.operatingDayPeriodPerId ?: error("OperatingDayPeriods must be read before TripConnectors"))
            else -> error("no implementation for csv-reading of ${type?.qualifiedName} / $fileName")
        }

    }
    val tt = builder.build()
    log.info { LogEntryManager.endLogEntry() }
    return tt
}

fun main(args: Array<String>) {
    val pathGTFSIn = args[0]
    val pathCsvOut = args[1]
    val ttFromGTFS = parseGTFS(pathGTFSIn).toTimetable()
    println(ttFromGTFS)
    ttFromGTFS.toCsv(pathCsvOut)
    val ttFromCvs = fromCsv(pathCsvOut)
    println(ttFromCvs)
}
