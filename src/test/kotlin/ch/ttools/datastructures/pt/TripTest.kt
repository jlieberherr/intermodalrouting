package ch.ttools.datastructures.pt

import kotlin.test.Test
import kotlin.test.assertEquals


class TripTest {
    @Test
    fun testTripConstructor() {
        val firstStop = Stop("1")
        val secondStop = Stop("2")
        val thirdStop = Stop("3")
        val firstTripSection = TripSection(firstStop, secondStop, 120, 180)
        val secondTripSection = TripSection(secondStop, thirdStop, 200, 220)
        val trip = Trip("1", listOf(firstTripSection, secondTripSection))
        assertEquals("1", trip.id)
        assertEquals(firstTripSection, trip.tripSections[0])
        assertEquals(secondTripSection, trip.tripSections[1])
    }
}