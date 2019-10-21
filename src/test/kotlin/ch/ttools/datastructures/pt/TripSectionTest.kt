package ch.ttools.datastructures.pt

import kotlin.test.*

class TripSectionTest {
    @Test
    fun testTripSectionConstructor1() {
        val fromStop = Stop("1")
        val toStop = Stop("2")
        val aTripSection = TripSection(fromStop, toStop, 120, 180)
        assertEquals(fromStop, aTripSection.fromStop)
        assertEquals(toStop, aTripSection.toStop)
        assertEquals(120, aTripSection.dep)
        assertEquals(180, aTripSection.arr)
        assertEquals(true, aTripSection.boardingAllowed)
        assertEquals(true, aTripSection.alightingAllowed)
    }

    @Test
    fun testTripSectionConstructor2() {
        val fromStop = Stop("1")
        val toStop = Stop("2")
        val aTripSection = TripSection(fromStop, toStop, 120, 180,
                boardingAllowed = false, alightingAllowed = false)
        assertEquals(fromStop, aTripSection.fromStop)
        assertEquals(toStop, aTripSection.toStop)
        assertEquals(120, aTripSection.dep)
        assertEquals(180, aTripSection.arr)
        assertEquals(false, aTripSection.boardingAllowed)
        assertEquals(false, aTripSection.alightingAllowed)
    }

    @Test
    fun testTripSectionEquals() {
        val s1 = Stop("1")
        val s2 = Stop("2")
        val s3 = Stop("1")
        val tS1 = TripSection(s1, s2, 30, 40)
        val tS2 = TripSection(s2, s3, 41, 50)
        assertNotEquals(tS1, tS2)
        val tS3 = TripSection(s1, s2, 30, 40)
        assertEquals(tS1, tS3)
        val tS4 = TripSection(s3, s2, 30, 40)
        assertEquals(tS1, tS4)
        val tS5 = TripSection(s1, s2, 30, 40, boardingAllowed = false)
        assertNotEquals(tS1, tS5)
        val tS6 = TripSection(s1, s2, 30, 40, alightingAllowed = false)
        assertNotEquals(tS1, tS6)
    }

    @Test
    fun testTripSectionIndex() {
        val s1 = Stop("1")
        val s2 = Stop("2")
        val s3 = Stop("1")
        val tS1 = TripSection(s1, s2, 30, 40)
        assertNull(tS1.indexInTrip)
        val tS2 = TripSection(s2, s3, 41, 50)
        Trip("1", listOf(tS1, tS2))
        assertEquals(0, tS1.indexInTrip)
        assertEquals(1, tS2.indexInTrip)
        assertFailsWith<IllegalAccessException> { tS1.indexInTrip = 3 }
    }

}