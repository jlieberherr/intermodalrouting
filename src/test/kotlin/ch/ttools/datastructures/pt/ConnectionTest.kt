package ch.ttools.datastructures.pt

import ch.ttools.utils.NUMBER_SECONDS_PER_DAY
import java.time.LocalDate
import java.time.LocalDateTime
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class ConnectionTest {

    @Test
    fun testConnectionFootpathLeg() {
        val fromStop = Stop("1")
        val toStop = Stop("2")
        val aFootpath = Footpath(fromStop, toStop, 120)
        val startTime = LocalDateTime.of(2019, 9, 12, 13, 48, 23)
        val fLeg = FootpathLeg(aFootpath, startTime)
        assertEquals(LegType.FOOTPATH, fLeg.legType)
        assertEquals(aFootpath, fLeg.footpath)
        assertEquals(startTime, fLeg.startTime)
        assertEquals(startTime, fLeg.dep)
        assertEquals(startTime.plusSeconds(aFootpath.walkTime.toLong()), fLeg.arr)
        assertEquals(aFootpath.fromStop, fLeg.fromStop)
        assertEquals(aFootpath.toStop, fLeg.toStop)
        assertEquals(120, fLeg.travelTime)
    }

    @Test
    fun testConnectionTripLeg() {
        val stop1 = Stop("1")
        val stop2 = Stop("2")
        val stop3 = Stop("3")
        val stop4 = Stop("4")
        val tripSection1 = TripSection(stop1, stop2, 110, 120)
        val tripSection2 = TripSection(stop2, stop3, 130, 140)
        val tripSection3 = TripSection(stop3, stop4, 150, 160)
        Trip("1", listOf(tripSection1, tripSection2, tripSection3))
        val date = LocalDate.of(2019, 9, 12)
        val tLeg = TripLeg(tripSection1, tripSection3, date)
        assertEquals(LegType.PT, tLeg.legType)
        assertEquals(stop1, tLeg.fromStop)
        assertEquals(stop4, tLeg.toStop)
        assertEquals(tripSection1, tLeg.fromTripSection)
        assertEquals(tripSection3, tLeg.toTripSection)
        assertEquals(date.atStartOfDay().plusSeconds(tripSection1.dep.toLong()), tLeg.dep)
        assertEquals(date.atStartOfDay().plusSeconds(tripSection3.arr.toLong()), tLeg.arr)
        assertEquals(50, tLeg.travelTime)
        assertEquals(date, tLeg.date)
    }

    @Test
    fun testConnectionTripLegFailsNoTripDefined() {
        val stop1 = Stop("1")
        val stop2 = Stop("2")
        val tripSection1 = TripSection(stop1, stop2, 110, 120)
        val date = LocalDate.of(2019, 9, 12)
        assertFailsWith<IllegalStateException> { TripLeg(tripSection1, tripSection1, date) }
    }

    @Test
    fun testConnectionTripLegFailsNotSameTrip() {
        val stop1 = Stop("1")
        val stop2 = Stop("2")
        val stop3 = Stop("3")
        val tripSection1 = TripSection(stop1, stop2, 110, 120)
        val tripSection2 = TripSection(stop2, stop3, 130, 140)
        Trip("1", listOf(tripSection1))
        Trip("2", listOf(tripSection2))
        val date = LocalDate.of(2019, 9, 12)
        assertFailsWith<IllegalStateException> { TripLeg(tripSection1, tripSection2, date) }
    }

    @Test
    fun testConnectionConstructor() {
        val date = LocalDate.of(2019, 9, 12)
        val stop0 = Stop("0")
        val stop1 = Stop("1")
        val stop2 = Stop("2")
        val stop3 = Stop("3")
        val stop4 = Stop("4")
        val stop5 = Stop("5")
        val stop6 = Stop("6")
        val footpath0 = Footpath(stop0, stop1, 10)
        val leg0 = FootpathLeg(footpath0, date.atStartOfDay().plusSeconds(100))
        val tripSection1 = TripSection(stop1, stop2, 110, 120)
        val tripSection2 = TripSection(stop2, stop3, 130, 140)
        Trip("1", listOf(tripSection1, tripSection2))
        val leg1 = TripLeg(tripSection1, tripSection2, date)
        val tripSection3 = TripSection(stop3, stop4, 150, 160)
        Trip("2", listOf(tripSection3))
        val leg2 = TripLeg(tripSection3, tripSection3, date.plusDays(1))
        val footpath = Footpath(stop4, stop5, 20)
        val leg3 = FootpathLeg(footpath, date.plusDays(1).atStartOfDay().plusSeconds(160))
        val tripSection4 = TripSection(stop5, stop6, 200, 220)
        Trip("3", listOf(tripSection4))
        val leg4 = TripLeg(tripSection4, tripSection4, date.plusDays(1))
        val legs = listOf(leg0, leg1, leg2, leg3, leg4)
        val connection = Connection(legs)
        assertEquals(legs, connection.legs)
        assertEquals(stop0, connection.firstStop)
        assertEquals(stop6, connection.lastStop)
        assertEquals(listOf(leg1, leg2, leg4), connection.ptLegs)
        assertEquals(listOf(leg0, leg3), connection.footpathLegs)
        assertEquals(stop1, connection.firstPtStop)
        assertEquals(stop6, connection.lastPtStop)
        assertEquals(date.atStartOfDay().plusSeconds(100), connection.depFirstStop)
        assertEquals(date.plusDays(1).atStartOfDay().plusSeconds(220), connection.arrLastStop)
        assertEquals(date.atStartOfDay().plusSeconds(110), connection.depFirstPtStop)
        assertEquals(date.plusDays(1).atStartOfDay().plusSeconds(220), connection.arrLastPtStop)
        assertEquals(NUMBER_SECONDS_PER_DAY + 220 - 100, connection.travelTime)
        assertEquals(NUMBER_SECONDS_PER_DAY + 220 - 110, connection.ptTravelTime)
        assertEquals(3, connection.nbPtLegs)
        assertEquals(2, connection.nbFootpathLegs)
    }

    @Test
    fun testConnectionFailsWithTwoSuccessiveFootpathLegs() {
        val date = LocalDate.of(2019, 9, 12)
        val stop0 = Stop("0")
        val stop1 = Stop("1")
        val stop2 = Stop("2")
        val footpath0 = Footpath(stop0, stop1, 10)
        val leg0 = FootpathLeg(footpath0, date.atStartOfDay().plusSeconds(100))
        val footpath1 = Footpath(stop1, stop2, 10)
        val leg1 = FootpathLeg(footpath1, date.atStartOfDay().plusSeconds(110))
        assertFailsWith<IllegalStateException> { Connection(listOf(leg0, leg1)) }
    }

    @Test
    fun testConnectionFailsWhenNoLeg() {
        assertFailsWith<IllegalArgumentException> { Connection(listOf()) }
    }

    @Test
    fun testConnectionFailsFirstFootpathLegNotTimeConsistent() {
        val date = LocalDate.of(2019, 9, 12)
        val stop0 = Stop("0")
        val stop1 = Stop("1")
        val stop2 = Stop("2")
        val footpath0 = Footpath(stop0, stop1, 10)
        val leg0 = FootpathLeg(footpath0, date.atStartOfDay().plusSeconds(0))
        val tripSection1 = TripSection(stop1, stop2, 110, 120)
        Trip("1", listOf(tripSection1))
        val leg1 = TripLeg(tripSection1, tripSection1, date)
        assertFailsWith<IllegalStateException> { Connection(listOf(leg0, leg1)) }
    }

    @Test
    fun testConnectionFailsStopsNotConsistent() {
        val date = LocalDate.of(2019, 9, 12)
        val stop0 = Stop("0")
        val stop1 = Stop("1")
        val stop2 = Stop("2")
        val footpath0 = Footpath(stop0, stop1, 10)
        val leg0 = FootpathLeg(footpath0, date.atStartOfDay().plusSeconds(100))
        val tripSection1 = TripSection(stop0, stop2, 110, 120)
        Trip("1", listOf(tripSection1))
        val leg1 = TripLeg(tripSection1, tripSection1, date)
        assertFailsWith<IllegalStateException> { Connection(listOf(leg0, leg1)) }
    }

    @Test
    fun testConnectionFailsFootpathLegNotTimeConsistent() {
        val date = LocalDate.of(2019, 9, 12)
        val stop0 = Stop("0")
        val stop1 = Stop("1")
        val stop2 = Stop("2")
        val tripSection = TripSection(stop0, stop1, 110, 120)
        Trip("1", listOf(tripSection))
        val leg0 = TripLeg(tripSection, tripSection, date)
        val footpath = Footpath(stop1, stop2, 10)
        val leg1 = FootpathLeg(footpath, date.atStartOfDay().plusSeconds(110))
        assertFailsWith<IllegalStateException> { Connection(listOf(leg0, leg1)) }
    }

    @Test
    fun testConnectionFailsNotTimeConsistent() {
        val date = LocalDate.of(2019, 9, 12)
        val stop0 = Stop("0")
        val stop1 = Stop("1")
        val stop2 = Stop("2")
        val tripSection0 = TripSection(stop0, stop1, 110, 120)
        Trip("1", listOf(tripSection0))
        val leg0 = TripLeg(tripSection0, tripSection0, date)
        val tripSection1 = TripSection(stop1, stop2, 110, 120)
        Trip("2", listOf(tripSection1))
        val leg1 = TripLeg(tripSection1, tripSection1, date)
        assertFailsWith<IllegalStateException> { Connection(listOf(leg0, leg1)) }
    }

}