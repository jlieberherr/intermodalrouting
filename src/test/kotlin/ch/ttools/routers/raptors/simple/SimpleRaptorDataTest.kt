package ch.ttools.routers.raptors.simple

import ch.ttools.PATH_SAMPLE_CSV_SMALL_CH
import ch.ttools.datastructures.pt.Stop
import ch.ttools.datastructures.pt.Trip
import ch.ttools.datastructures.pt.TripSection
import ch.ttools.datastructures.pt.fromCsv
import ch.ttools.routers.raptors.RaptorRoute
import ch.ttools.routers.raptors.StopSequence
import org.junit.Test
import kotlin.test.assertEquals

class SimpleRaptorDataTest {
    @Test
    fun testGetRaptorRoutesPerStopSequence_checkNumberOfTrips() {
        val tt = fromCsv(PATH_SAMPLE_CSV_SMALL_CH)
        val res = getRaptorRoutesPerStopSequence(tt.tripPerId.values)
        assertEquals(tt.tripPerId.values.size, res.values.map { it1 -> it1.map { it.nbTrips }.sum() }.sum())
    }

    @Test
    fun testGetRaptorRoutesPerStopSequence_noTrips() {
        assertEquals(0, getRaptorRoutesPerStopSequence(listOf()).size)
    }

    @Test
    fun testGetRaptorRoutesPerStopSequence_withOvertake() {
        val firstStop = Stop("1")
        val secondStop = Stop("2")
        val thirdStop = Stop("3")
        val firstTripSection = TripSection(firstStop, secondStop, 120, 180)
        val firstTripSection2 = TripSection(firstStop, secondStop, 130, 190)
        val secondTripSection = TripSection(secondStop, thirdStop, 200, 220)
        val secondTripSection2 = TripSection(secondStop, thirdStop, 200, 220)
        val trip1 = Trip("1", listOf(firstTripSection, secondTripSection))
        val trip2 = Trip("2", listOf(firstTripSection2, secondTripSection2))
        val res = getRaptorRoutesPerStopSequence(setOf(trip1, trip2))
        val stopSequence = StopSequence(listOf(firstStop, secondStop, thirdStop))
        assertEquals(mapOf(stopSequence to setOf(RaptorRoute(setOf(trip1)), RaptorRoute(setOf(trip2)))), res)
    }

    @Test
    fun testGetRaptorRoutesPerStopSequence_withOvertake_2() {
        val firstStop = Stop("1")
        val secondStop = Stop("2")
        val thirdStop = Stop("3")
        val firstTripSection = TripSection(firstStop, secondStop, 120, 180)
        val firstTripSection2 = TripSection(firstStop, secondStop, 130, 190)
        val secondTripSection = TripSection(secondStop, thirdStop, 200, 220)
        val secondTripSection2 = TripSection(secondStop, thirdStop, 200, 218)
        val trip1 = Trip("1", listOf(firstTripSection, secondTripSection))
        val trip2 = Trip("2", listOf(firstTripSection2, secondTripSection2))
        val res = getRaptorRoutesPerStopSequence(setOf(trip1, trip2))
        val stopSequence = StopSequence(listOf(firstStop, secondStop, thirdStop))
        assertEquals(mapOf(stopSequence to setOf(RaptorRoute(setOf(trip1)), RaptorRoute(setOf(trip2)))), res)
    }

    @Test
    fun testGetRaptorRoutesPerStopSequence_withOvertake_noOvertake() {
        val firstStop = Stop("1")
        val secondStop = Stop("2")
        val thirdStop = Stop("3")
        val firstTripSection = TripSection(firstStop, secondStop, 120, 180)
        val firstTripSection2 = TripSection(firstStop, secondStop, 130, 190)
        val secondTripSection = TripSection(secondStop, thirdStop, 200, 220)
        val secondTripSection2 = TripSection(secondStop, thirdStop, 201, 221)
        val trip1 = Trip("1", listOf(firstTripSection, secondTripSection))
        val trip2 = Trip("2", listOf(firstTripSection2, secondTripSection2))
        val res = getRaptorRoutesPerStopSequence(setOf(trip1, trip2))
        val stopSequence = StopSequence(listOf(firstStop, secondStop, thirdStop))
        assertEquals(mapOf(stopSequence to setOf(RaptorRoute(setOf(trip1, trip2)))), res)
    }

    @Test
    fun testGetRaptorRoutesPerStopSequence_withOvertake_noOvertake_multipleStopSequences() {
        val firstStop = Stop("1")
        val secondStop = Stop("2")
        val thirdStop = Stop("3")
        val fourthStop = Stop("4")
        val firstTripSection = TripSection(firstStop, secondStop, 120, 180)
        val firstTripSection2 = TripSection(firstStop, secondStop, 130, 190)
        val secondTripSection = TripSection(secondStop, thirdStop, 200, 220)
        val secondTripSection2 = TripSection(secondStop, fourthStop, 200, 220)
        val trip1 = Trip("1", listOf(firstTripSection, secondTripSection))
        val trip2 = Trip("2", listOf(firstTripSection2, secondTripSection2))
        val res = getRaptorRoutesPerStopSequence(setOf(trip1, trip2))
        assertEquals(mapOf(StopSequence(listOf(firstStop, secondStop, thirdStop)) to setOf(RaptorRoute(setOf(trip1))),
                StopSequence(listOf(firstStop, secondStop, fourthStop)) to setOf(RaptorRoute(setOf(trip2)))), res)
    }
}

