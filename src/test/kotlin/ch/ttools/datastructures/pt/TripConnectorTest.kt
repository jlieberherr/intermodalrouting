package ch.ttools.datastructures.pt

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class TripConnectorTest {
    @Test
    fun testTripConnectorConstructor1() {
        val stop1 = Stop("1")
        val stop2 = Stop("2")
        val stop3 = Stop("3")
        val tS1 = TripSection(stop1, stop2, 100, 120)
        val tS2 = TripSection(stop2, stop3, 130, 150)
        Trip("1", listOf(tS1))
        Trip("2", listOf(tS2))
        val aTripConnector = TripConnector(tS1, tS2)
        assertEquals(tS1, aTripConnector.fromTripSection)
        assertEquals(tS2, aTripConnector.toTripSection)
        assertEquals(OperatingDayPeriod.DEFAULT_OPERATING_DAY_PERIOD, aTripConnector.operatingDays)
    }

    @Test
    fun testTripConnectorConstructorNotSameStop() {
        val stop1 = Stop("1")
        val stop2 = Stop("2")
        val stop3 = Stop("3")
        val stop4 = Stop("3")
        val tS1 = TripSection(stop1, stop2, 100, 120)
        val tS2 = TripSection(stop3, stop4, 130, 150)
        assertFailsWith<IllegalStateException> { TripConnector(tS1, tS2) }
    }

    @Test
    fun testTripConnectorConstructorAligthingNotAllowed() {
        val stop1 = Stop("1")
        val stop2 = Stop("2")
        val stop3 = Stop("3")
        val tS1 = TripSection(stop1, stop2, 100, 120, alightingAllowed = false)
        val tS2 = TripSection(stop2, stop3, 130, 150)
        assertFailsWith<IllegalStateException> { TripConnector(tS1, tS2) }
    }

    @Test
    fun testTripConnectorConstructorBoardingNotAllowed() {
        val stop1 = Stop("1")
        val stop2 = Stop("2")
        val stop3 = Stop("3")
        val tS1 = TripSection(stop1, stop2, 100, 120)
        val tS2 = TripSection(stop2, stop3, 130, 150, boardingAllowed = false)
        assertFailsWith<IllegalStateException> { TripConnector(tS1, tS2) }
    }
}