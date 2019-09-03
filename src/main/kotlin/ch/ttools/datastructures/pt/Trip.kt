package ch.ttools.datastructures.pt

/**
 * Represents a public transit trip (i.e. a vehicle running over a sequence of [TripSection]s).
 *
 * N.B. Various consistency checks are performed.
 */
class Trip(val id: String, val tripSections: List<TripSection>, val tripType: TripType = TripType.UNDEFINED) {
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
    }
}

/**
 * Trip types.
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
    UNDEFINED(99, "undefined")
}

/**
 * Represents a section of a [Trip].
 * Departes in [fromStop] at [dep]sec after midnight and arrives in [toStop] at [arr]sec after midnight.
 */
class TripSection(fromStop: Stop,
                  toStop: Stop,
                  val dep: Int,
                  val arr: Int,
                  val operatingDays: OperatingDayPeriod = OperatingDayPeriod.DEFAULT_OPERATING_DAY_PERIOD,
                  val boardingAllowed: Boolean = true,
                  val alightingAllowed: Boolean = true,
                  val operator: Operator = Operator.DEFAULT_OPERATOR)
    : Section(fromStop, toStop)

class TripConnector(val fromTripSection: TripSection,
                    val toTripSection: TripSection,
                    val operatingDays: OperatingDayPeriod = OperatingDayPeriod.DEFAULT_OPERATING_DAY_PERIOD) {
    init {
        if (fromTripSection.toStop != toTripSection.fromStop)
            throw IllegalStateException("${fromTripSection::toStop.name} (${fromTripSection.toStop}) in " +
                    "${::fromTripSection.name} doesn't equal ${toTripSection::fromStop.name} " +
                    "(${toTripSection.fromStop}) in ${::toTripSection.name}")
        // TODO("test that dep is after arr")
    }
}

