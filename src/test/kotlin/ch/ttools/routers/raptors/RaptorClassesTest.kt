package ch.ttools.routers.raptors

import ch.ttools.datastructures.pt.Stop
import ch.ttools.datastructures.pt.Trip
import ch.ttools.datastructures.pt.TripSection
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotEquals

class RaptorClassesTest {
    @Test
    fun testStopSequence() {
        val stop1 = Stop("1")
        val stop2 = Stop("2")
        val stop3 = Stop("3")
        val stopSequence1 = StopSequence(listOf(stop1, stop2, stop3, stop1))
        val stopSequence2 = StopSequence(listOf(stop1, stop2, stop3, stop1))
        assertEquals(stopSequence1, stopSequence2)
        val route3 = StopSequence(listOf(stop1, stop2, stop1))
        assertNotEquals(stopSequence1, route3)
    }

    @Test
    fun testRaptorRoute_noTrip() {
        val emptyRaptorRoute = RaptorRoute(setOf())
        assertEquals(StopSequence(listOf()), emptyRaptorRoute.stopSequence)
        assertEquals(0, emptyRaptorRoute.nbTrips)
    }

    @Test
    fun testRaptorRoute_oneTrip() {
        val stop1 = Stop("1")
        val stop2 = Stop("2")
        val stop3 = Stop("3")
        val tS1 = TripSection(stop1, stop2, 10, 20)
        val tS2 = TripSection(stop2, stop3, 21, 30)
        val trip = Trip("t1", listOf(tS1, tS2))
        val raptorRoute = RaptorRoute(setOf(trip))
        assertEquals(StopSequence(listOf(stop1, stop2, stop3)), raptorRoute.stopSequence)
        assertEquals(1, raptorRoute.nbTrips)
    }

    @Test
    fun testRaptorRoute_twoTrips() {
        val stop1 = Stop("1")
        val stop2 = Stop("2")
        val stop3 = Stop("3")
        val tS11 = TripSection(stop1, stop2, 10, 20)
        val tS12 = TripSection(stop2, stop3, 21, 30)
        val trip1 = Trip("t1", listOf(tS11, tS12))
        val tS21 = TripSection(stop1, stop2, 100, 120)
        val tS22 = TripSection(stop2, stop3, 121, 130)
        val trip2 = Trip("t1", listOf(tS21, tS22))
        val raptorRoute = RaptorRoute(setOf(trip1, trip2))
        assertEquals(StopSequence(listOf(stop1, stop2, stop3)), raptorRoute.stopSequence)
        assertEquals(2, raptorRoute.nbTrips)
    }

    @Test
    fun testRaptorRoute_twoTripsNotSameStopSequence() {
        val stop1 = Stop("1")
        val stop2 = Stop("2")
        val stop3 = Stop("3")
        val tS11 = TripSection(stop1, stop2, 10, 20)
        val tS12 = TripSection(stop2, stop3, 21, 30)
        val trip1 = Trip("t1", listOf(tS11, tS12))
        val tS21 = TripSection(stop1, stop3, 100, 120)
        val tS22 = TripSection(stop3, stop2, 121, 130)
        val trip2 = Trip("t1", listOf(tS21, tS22))
        assertFailsWith<IllegalStateException> { RaptorRoute(setOf(trip1, trip2)) }
    }

    @Test
    fun testRaptorRoute_twoTripsWithOvertake() {
        val firstStop = Stop("1")
        val secondStop = Stop("2")
        val thirdStop = Stop("3")
        val firstTripSection = TripSection(firstStop, secondStop, 120, 180)
        val firstTripSection2 = TripSection(firstStop, secondStop, 130, 190)
        val secondTripSection = TripSection(secondStop, thirdStop, 200, 220)
        val secondTripSection2 = TripSection(secondStop, thirdStop, 200, 220)
        val trip1 = Trip("1", listOf(firstTripSection, secondTripSection))
        val trip2 = Trip("2", listOf(firstTripSection2, secondTripSection2))
        assertFailsWith<java.lang.IllegalStateException> { RaptorRoute(setOf(trip1, trip2)) }
    }
}