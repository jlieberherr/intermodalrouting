package ch.ttools.datastructures.pt

import kotlin.test.Test
import kotlin.test.assertEquals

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

}