package ch.ttools.datastructures.pt

import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime

enum class LegType {
    FOOTPATH,
    PT
}

abstract class ConnectionLeg {
    abstract val legType: LegType
    abstract val fromStop: Stop
    abstract val toStop: Stop
    abstract val dep: LocalDateTime
    abstract val arr: LocalDateTime
    abstract val travelTime: Int
}

class TripLeg(val fromTripSection: TripSection, val toTripSection: TripSection, val date: LocalDate) : ConnectionLeg() {
    init {
        if (fromTripSection.trip == null) throw IllegalStateException("No Trip defined in $fromTripSection.")
        if (toTripSection.trip == null) throw IllegalStateException("No Trip defined in $toTripSection.")
        if (fromTripSection.trip != toTripSection.trip) throw IllegalStateException("Trip within TripSections $fromTripSection and $toTripSection is not the same")
    }

    override val legType = LegType.PT
    override val fromStop = fromTripSection.fromStop
    override val toStop = toTripSection.toStop
    override val dep = date.atStartOfDay().plusSeconds(fromTripSection.dep.toLong())!!
    override val arr = date.atStartOfDay().plusSeconds((toTripSection.arr.toLong()))!!
    // We assure above that the two TripSections are on the same Trip the following make sense
    override val travelTime = toTripSection.arr - fromTripSection.dep
}

class FootpathLeg(val footpath: Footpath, val startTime: LocalDateTime) : ConnectionLeg() {
    override val legType = LegType.FOOTPATH
    override val fromStop = footpath.fromStop
    override val toStop = footpath.toStop
    override val dep = startTime
    override val arr = startTime.plusSeconds(footpath.walkTime.toLong())!!
    override val travelTime = footpath.walkTime
}

class Connection(val legs: List<ConnectionLeg>) {
    init {
        if (legs.isEmpty()) throw IllegalArgumentException("A Connection must have at least one ConnectionLeg.")
        if (legs[0].legType == LegType.FOOTPATH && legs.size > 1) {
            if (legs[0].arr != legs[1].dep)
                throw IllegalStateException("If first Trip is a FootpathLeg arrival (${legs[0].arr}) must equals " +
                        "departure (${legs[1].dep}) of next TripLeg.")
        }
        legs.zipWithNext().map { (leg, nextLeg) ->
            if (leg.legType == LegType.FOOTPATH && nextLeg.legType == LegType.FOOTPATH)
                throw IllegalStateException("Two consecutive FootpathLegs are not allowed.")
            if (leg.toStop != nextLeg.fromStop)
                throw IllegalStateException("fromStop of next ConnectionLeg ($nextLeg) doesn't equal " +
                        "toStop of actual ConnectionLeg ($leg")
            if (nextLeg.legType == LegType.FOOTPATH && leg.arr != nextLeg.dep)
                throw IllegalStateException("Departure of FootpathLeg must equals the arrival of the TripLeg before.")
            if (leg.arr > nextLeg.dep)
                throw IllegalStateException("departure of next ConnectionLeg ($nextLeg) " +
                        "is before arrival of actual ConnectionLeg ($leg")
        }
    }

    val firstStop = legs[0].fromStop
    val lastStop = legs.last().toStop
    val ptLegs = legs.filter { it.legType == LegType.PT }
    val footpathLegs = legs.filter { it.legType == LegType.FOOTPATH }
    val firstPtStop = if (ptLegs.isNotEmpty()) ptLegs[0].fromStop else null
    val lastPtStop = if (ptLegs.isNotEmpty()) ptLegs.last().toStop else null
    val depFirstStop = legs[0].dep
    val arrLastStop = legs.last().arr
    val depFirstPtStop = if (ptLegs.isNotEmpty()) ptLegs[0].dep else null
    val arrLastPtStop = if (ptLegs.isNotEmpty()) ptLegs.last().arr else null
    val travelTime = Duration.between(depFirstStop, arrLastStop).seconds.toInt()
    val ptTravelTime = Duration.between(depFirstPtStop, arrLastPtStop).seconds.toInt()
    val nbPtLegs = ptLegs.size
    val nbFootpathLegs = footpathLegs.size
}