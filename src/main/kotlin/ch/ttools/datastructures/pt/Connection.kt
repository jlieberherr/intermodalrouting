package ch.ttools.datastructures.pt

import java.time.LocalDate
import java.time.LocalDateTime

abstract class ConnectionLeg {
    abstract val fromStop: Stop
    abstract val toStop: Stop
    abstract val dep: LocalDateTime
    abstract val arr: LocalDateTime
}

class TripLeg(private val fromTripSection: TripSection, private val toTripSection: TripSection, private val date: LocalDate) : ConnectionLeg() {
    override val fromStop: Stop
        get() = fromTripSection.fromStop
    override val toStop: Stop
        get() = toTripSection.toStop
    override val dep: LocalDateTime
        get() = date.atStartOfDay().plusSeconds(fromTripSection.dep.toLong())
    override val arr: LocalDateTime
        get() = date.atStartOfDay().plusSeconds((toTripSection.arr.toLong()))
}

class FootpathLeg(private val footpath: Footpath, private val startTime: Int, val date: LocalDate) : ConnectionLeg() {
    override val fromStop: Stop
        get() = footpath.fromStop
    override val toStop: Stop
        get() = footpath.toStop
    override val dep: LocalDateTime
        get() = date.atStartOfDay().plusSeconds(startTime.toLong())
    override val arr: LocalDateTime
        get() = dep.plusSeconds(footpath.walkTime.toLong())
}

class Connection(val legs: List<ConnectionLeg>)