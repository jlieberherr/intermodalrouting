package ch.ttools.datastructures.pt

import ch.ttools.parsers.CSVColumn
import ch.ttools.routers.raptors.StopSequence
import ch.ttools.utils.getCSVParser
import mu.KotlinLogging
import kotlin.reflect.full.findAnnotation

private val log = KotlinLogging.logger {}

/**
 * Represents a public transport trip (i.e. a vehicle running over a sequence of [TripSection]s).
 *
 * For the sake of consistency:
 * - The to-[Stop] of a [TripSection] must equal the from-[Stop] of the next [TripSection].
 * - The departure-time of a [TripSection] must be <= than the arrival-time.
 * - The arrival-time of a [TripSection] must be <= than the departure-time of the next [TripSection].
 * - The departure-time of the first [TripSection] must be >= 0.
 * - All times refer to the time zone of the [Operator] of the first [TripSection].
 */
class Trip(@CSVColumn("id", 1) val id: String,
           val tripSections: List<TripSection>,
           @CSVColumn("operator_id", 2) val operator: Operator = Operator.DEFAULT_OPERATOR,
           @CSVColumn("operating_day_period_id", 3) val operatingDays: OperatingDayPeriod = OperatingDayPeriod.DEFAULT_OPERATING_DAY_PERIOD,
           @CSVColumn("trip_type", 4) val tripType: TripType = TripType.UNDEFINED) {

    companion object {

        fun createFromCSVFile(pathToFolder: String, fileName: String,
                              tripSectionsPerTripId: Map<String, List<TripSection>>,
                              operatorPerId: Map<String, Operator>,
                              operatingDayPeriodPerId: Map<Int, OperatingDayPeriod>): Map<String, Trip> {
            val colNameTripId = Trip::id.findAnnotation<CSVColumn>()?.columnName ?: error("cannont be null")
            val colNameOperator = Trip::operator.findAnnotation<CSVColumn>()?.columnName ?: error("cannont be null")
            val colNameOperatingDayPeriod = Trip::operatingDays.findAnnotation<CSVColumn>()?.columnName
                    ?: error("cannont be null")
            val colNameTripType = Trip::tripType.findAnnotation<CSVColumn>()?.columnName ?: error("cannot be null")


            return getCSVParser(pathToFolder, fileName).map { rec ->
                val id = rec[colNameTripId]
                id to
                        Trip(
                                id,
                                tripSectionsPerTripId[id] ?: error("no TripSections for tripId $id"),
                                operatorPerId[rec[colNameOperator]]
                                        ?: error("no Operator for id ${rec[colNameOperator]}"),
                                operatingDayPeriodPerId[rec[colNameOperatingDayPeriod].toInt()]
                                        ?: error("no OperatingDayPeriod for id ${rec[colNameOperatingDayPeriod]}"),
                                TripType.getById(rec[colNameTripType].toInt())
                        )
            }.toMap()
        }
    }

    init {
        tripSections.forEachIndexed { ind, tS ->
            if (tS.dep > tS.arr) throw IllegalStateException("dep (${tS.dep}) in " +
                    "$ind-th TripSection of Trip $id is after arr (${tS.arr})")
        }
        tripSections.zipWithNext().forEachIndexed { ind, (actTS, nextTS) ->
            if (actTS.arr > nextTS.dep) throw IllegalStateException("arr (${actTS.arr}) of $ind-th " +
                    "TripSection in Trip $id is after dep (${nextTS.dep}) of ${ind + 1}-th TripSection")
            if (actTS.toStop != nextTS.fromStop) throw IllegalStateException("to-Stop (${actTS.toStop} of $ind-th " +
                    "TripSection in Trip $id doesn't equal from-Stop (${nextTS.fromStop}) of ${ind + 1}-th TripSection")
        }
        if (tripSections.isEmpty()) log.warn { "Trip with id=$id has no TripSections." }
        else {
            if (tripSections[0].dep < 0) throw IllegalStateException("departure-time of first " +
                    "${TripSection::class.simpleName} in ${Trip::class.simpleName} with ${::id.name} $id " +
                    "must be >= 0, but is ${tripSections[0].dep}.")
        }
        tripSections.forEachIndexed { index, tS ->
            tS.trip = this
            tS.indexInTrip = index
        }
    }

    val firstStop = if (tripSections.isNotEmpty()) tripSections[0].fromStop else null
    val lastStop = if (tripSections.isNotEmpty()) tripSections.last().toStop else null

    val depFirstStop = if (tripSections.isNotEmpty()) tripSections[0].dep else null
    val arrLastStop = if (tripSections.isNotEmpty()) tripSections.last().arr else null

    val stopSequence = StopSequence(if (tripSections.isNotEmpty()) tripSections.map { it.fromStop } + tripSections.last().toStop else listOf())

    fun canBePutToSameRaptorRoute(otherTrip: Trip): Boolean {
        if (stopSequence != otherTrip.stopSequence) return false
        val nbSections = tripSections.size

        val depDiffs = tripSections.map { it.dep }.zip(otherTrip.tripSections.map { it.dep }).map { (f, s) -> s - f }
        val nbDepOfSecondAfterDepOfFirst = depDiffs.filter { it > 0 }.size
        val nbDepOfSecondBeforeDepOfFirst = depDiffs.filter { it < 0 }.size
        val nbDepOfSecondEqualsDepOfFirst = depDiffs.filter { it == 0 }.size
        if (
                nbDepOfSecondAfterDepOfFirst != nbSections &&
                nbDepOfSecondBeforeDepOfFirst != nbSections &&
                nbDepOfSecondEqualsDepOfFirst != nbSections
        ) return false

        val arrDiffs = tripSections.map { it.arr }.zip(otherTrip.tripSections.map { it.arr }).map { (f, s) -> s - f }
        val nbArrOfSecondAfterArrOfFirst = arrDiffs.filter { it > 0 }.size
        val nbArrOfSecondBeforeArrOfFirst = arrDiffs.filter { it < 0 }.size
        val nbArrOfSecondEqualsArrOfFirst = arrDiffs.filter { it == 0 }.size

        if (
                nbArrOfSecondAfterArrOfFirst != nbSections &&
                nbArrOfSecondBeforeArrOfFirst != nbSections &&
                nbArrOfSecondEqualsArrOfFirst != nbSections
        ) return false

        return true
    }

    override fun toString(): String {
        return "Trip(id='$id', " +
                "tripType=$tripType, " +
                "#TripSections=${tripSections.size}, " +
                "firstStop=$firstStop, depFirstStop=$depFirstStop, " +
                "lastStop=$lastStop, arrLastStop=$arrLastStop, " +
                "#OperatingDays=${operatingDays.nbOperatingDays()})"
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as Trip

        if (tripSections != other.tripSections) return false
        if (operator != other.operator) return false
        if (tripType != other.tripType) return false
        if (operatingDays != other.operatingDays) return false
        return true
    }

    override fun hashCode(): Int {
        var result = tripSections.hashCode()
        result = 31 * result + operator.hashCode()
        result = 31 * result + operatingDays.hashCode()
        result = 31 * result + tripType.hashCode()
        return result
    }
}

/**
 * Trip types.
 * According to the route_type's in gtfs, @see <a href="https://developers.google.com/transit/gtfs/reference#tripstxt">gtfs reference</a>
 */
enum class TripType(val id: Int, val typeName: String) {
    TRAM(0, "Tram"),
    SUBWAY(1, "Subway"),
    RAIL(2, "Rail"),
    BUS(3, "Bus"),
    FERRY(4, "Ferry"),
    CABLE_CAR(5, "Cable car"),
    GONDOLA(6, "Gondola"),
    FUNICULAR(7, "Funicular"),
    UNDEFINED(99, "undefined");

    override fun toString(): String {
        return "TripType(id=$id, typeName='$typeName')"
    }

    companion object {
        private val byId = values().map { it.id to it }.toMap()
        fun getById(id: Int): TripType {
            return byId[id] ?: UNDEFINED
        }
    }

}

/**
 * Represents a section of a [Trip].
 * Departs in [fromStop] at [dep]sec after midnight and arrives in [toStop] at [arr]sec after midnight.
 *
 * A [TripSection] may only belong to one [Trip] at the most.
 */
class TripSection(fromStop: Stop,
                  toStop: Stop,
                  @CSVColumn("dep", 5) val dep: Int,
                  @CSVColumn("arr", 6) val arr: Int,
                  @CSVColumn("boarding_allowed", 7) val boardingAllowed: Boolean = true,
                  @CSVColumn("alighting_allowed", 8) val alightingAllowed: Boolean = true)
    : Section(fromStop, toStop) {

    companion object {

        fun createFromCSVFile(pathToFolder: String, fileName: String, stopPerid: Map<String, Stop>): Map<String, List<TripSection>> {
            val colNameTripId = TripSection::trip.findAnnotation<CSVColumn>()?.columnName ?: error("cannont be null")
            val colNameFromStopId = TripSection::fromStop.findAnnotation<CSVColumn>()?.columnName
                    ?: error("cannont be null")
            val colNameToStopId = TripSection::toStop.findAnnotation<CSVColumn>()?.columnName
                    ?: error("cannont be null")
            val colNameDep = TripSection::dep.findAnnotation<CSVColumn>()?.columnName ?: error("cannont be null")
            val colNameArr = TripSection::arr.findAnnotation<CSVColumn>()?.columnName ?: error("cannont be null")
            val colNameBoardingAllowed = TripSection::boardingAllowed.findAnnotation<CSVColumn>()?.columnName
                    ?: error("cannont be null")
            val colNameAlightingAllowed = TripSection::alightingAllowed.findAnnotation<CSVColumn>()?.columnName
                    ?: error("cannont be null")

            return getCSVParser(pathToFolder, fileName).map { rec ->
                rec[colNameTripId] to
                        TripSection(
                                stopPerid[rec[colNameFromStopId]]
                                        ?: error("no Stop defined with id ${rec[colNameFromStopId]}"),
                                stopPerid[rec[colNameToStopId]]
                                        ?: error("no Stop defined with id ${rec[colNameToStopId]}"),
                                rec[colNameDep].toInt(),
                                rec[colNameArr].toInt(),
                                rec[colNameBoardingAllowed]!!.toBoolean(),
                                rec[colNameAlightingAllowed]!!.toBoolean()
                        )
            }.groupBy({ it.first }, { it.second })
        }
    }

    @CSVColumn("trip_id", 1)
    var trip: Trip? = null
        set(trip) {
            when {
                trip == null -> throw IllegalArgumentException("${null} ist not permitted.")
                field != null -> throw IllegalAccessException("Field was already initialized. Verify that " +
                        "this ${TripSection::class.simpleName} was not assigned to another ${Trip::class.simpleName} already")
                else -> field = trip
            }
        }

    @CSVColumn("index", 2)
    var indexInTrip: Int? = null
        set(indexInTrip) {
            when {
                field != null -> throw IllegalAccessException("Field can be initialized only once.")
                else -> field = indexInTrip
            }
        }

    override fun toString(): String {
        return "TripSection(" +
                (if (trip == null) "" else "tripId=${trip?.id}, ") +
                "fromStop=$fromStop, toStop=$toStop, dep=$dep, arr=$arr" +
                (if (boardingAllowed) "" else ", boardingAllowed=$boardingAllowed") +
                (if (alightingAllowed) "" else ", alightingAllowed=$alightingAllowed") + ")"
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as TripSection

        if (fromStop != other.fromStop) return false
        if (toStop != other.toStop) return false
        if (dep != other.dep) return false
        if (arr != other.arr) return false
        if (boardingAllowed != other.boardingAllowed) return false
        if (alightingAllowed != other.alightingAllowed) return false

        return true
    }

    override fun hashCode(): Int {
        var result = fromStop.hashCode()
        result = 31 * result + toStop.hashCode()
        result = 31 * result + dep
        result = 31 * result + arr
        result = 31 * result + boardingAllowed.hashCode()
        result = 31 * result + alightingAllowed.hashCode()
        return result
    }

    fun clone(): TripSection = TripSection(this.fromStop, this.toStop, this.dep, this.arr, this.boardingAllowed, this.alightingAllowed)
}

/**
 * Represents a connector from a [TripSection] to another, such that travellers.
 * Travellers can switch from [fromTripSection] to [toTripSection] without transfer.
 *
 * The to-[Stop] of [fromTripSection] must equals the from-[Stop] of [toTripSection].
 *
 * The [operatingDays] refers to the arrival-time of the [fromTripSection] (which can be > 24 * 60 * 60).
 * Implicitly we assume that - respecting the [operatingDays] - the departure of the [toTripSection] must be after
 * the arrival of [fromTripSection].
 */
class TripConnector(val fromTripSection: TripSection,
                    val toTripSection: TripSection,
                    @CSVColumn("operating_day_period_id", 5) val operatingDays: OperatingDayPeriod = OperatingDayPeriod.DEFAULT_OPERATING_DAY_PERIOD) {

    companion object {
        fun createFromCSVFile(pathToFolder: String, fileName: String, tripPerId: Map<String, Trip>, operatingDayPeriodPerId: Map<Int, OperatingDayPeriod>): List<TripConnector> {
            val colNameFromTrip = TripConnector::fromTrip.findAnnotation<CSVColumn>()?.columnName
                    ?: error("cannont be null")
            val colNameFromTripSectionIndex = TripConnector::fromTripSectionIndex.findAnnotation<CSVColumn>()?.columnName
                    ?: error("cannont be null")
            val colNameToTrip = TripConnector::toTrip.findAnnotation<CSVColumn>()?.columnName
                    ?: error("cannont be null")
            val colNameToTripSectionIndex = TripConnector::toTripSectionIndex.findAnnotation<CSVColumn>()?.columnName
                    ?: error("cannont be null")
            val colNameOperatindDayPeriod = TripConnector::operatingDays.findAnnotation<CSVColumn>()?.columnName
                    ?: error("cannont be null")
            return getCSVParser(pathToFolder, fileName).map { rec ->
                TripConnector(
                        (tripPerId[rec[colNameFromTrip]]
                                ?: error("no Trip with id ${rec[colNameFromTrip]}")).tripSections[rec[colNameFromTripSectionIndex].toInt()],
                        (tripPerId[rec[colNameToTrip]]
                                ?: error("no Trip with id ${rec[colNameToTrip]}")).tripSections[rec[colNameToTripSectionIndex].toInt()],
                        operatingDayPeriodPerId[rec[colNameOperatindDayPeriod].toInt()]
                                ?: error("no OperatingDayPeriod with id ${rec[colNameOperatindDayPeriod]}")
                )
            }
        }
    }

    init {
        fromTripSection.trip ?: throw IllegalStateException("Trip in fromTripSection is null.")
        toTripSection.trip ?: throw IllegalStateException("Trip in fromTripSection is null.")
        if (fromTripSection.toStop != toTripSection.fromStop)
            throw IllegalStateException("${fromTripSection::toStop.name} (${fromTripSection.toStop}) in " +
                    "${::fromTripSection.name} doesn't equal ${toTripSection::fromStop.name} " +
                    "(${toTripSection.fromStop}) in ${::toTripSection.name}.")
        if (!fromTripSection.alightingAllowed) throw
        IllegalStateException("Cannot define a TripConnector from a TripSection on which alighting is not allowed ($fromTripSection).")
        if (!toTripSection.boardingAllowed) throw
        IllegalStateException("Cannot define a TripConnector to a TripSection on which boarding is not allowed ($toTripSection).")
    }

    @CSVColumn("from_trip_id", 1)
    val fromTrip = fromTripSection.trip
    @CSVColumn("from_trip_section_index", 2)
    val fromTripSectionIndex = fromTripSection.indexInTrip

    @CSVColumn("to_trip_id", 3)
    val toTrip = fromTripSection.trip
    @CSVColumn("to_trip_section_index", 4)
    val toTripSectionIndex = toTripSection.indexInTrip

    override fun toString(): String {
        return "TripConnector(fromTripSection=$fromTripSection, toTripSection=$toTripSection, " +
                "#OperatinDays=${operatingDays.nbOperatingDays()})"
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as TripConnector

        if (fromTripSection != other.fromTripSection) return false
        if (toTripSection != other.toTripSection) return false
        if (operatingDays != other.operatingDays) return false
        if (fromTrip != other.fromTrip) return false
        if (fromTripSectionIndex != other.fromTripSectionIndex) return false
        if (toTrip != other.toTrip) return false
        if (toTripSectionIndex != other.toTripSectionIndex) return false

        return true
    }

    override fun hashCode(): Int {
        var result = fromTripSection.hashCode()
        result = 31 * result + toTripSection.hashCode()
        result = 31 * result + operatingDays.hashCode()
        result = 31 * result + (fromTrip?.hashCode() ?: 0)
        result = 31 * result + (fromTripSectionIndex ?: 0)
        result = 31 * result + (toTrip?.hashCode() ?: 0)
        result = 31 * result + (toTripSectionIndex ?: 0)
        return result
    }


}

