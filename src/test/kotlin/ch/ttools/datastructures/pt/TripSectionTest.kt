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
        assertEquals(OperatingDayPeriod.DEFAULT_OPERATING_DAY_PERIOD, aTripSection.operatingDays)
        assertEquals(true, aTripSection.boardingAllowed)
        assertEquals(true, aTripSection.alightingAllowed)
        assertEquals(Operator.DEFAULT_OPERATOR, aTripSection.operator)
    }

    @Test
    fun testTripSectionConstructor2() {
        val fromStop = Stop("1")
        val toStop = Stop("2")
        val operatingDays = OperatingDayPeriod(1, booleanArrayOf(true, false))
        val anOperator = Operator("1")
        val aTripSection = TripSection(fromStop, toStop, 120, 180, operatingDays, false, false, anOperator)
        assertEquals(fromStop, aTripSection.fromStop)
        assertEquals(toStop, aTripSection.toStop)
        assertEquals(120, aTripSection.dep)
        assertEquals(180, aTripSection.arr)
        assertEquals(operatingDays, aTripSection.operatingDays)
        assertEquals(false, aTripSection.boardingAllowed)
        assertEquals(false, aTripSection.alightingAllowed)
        assertEquals(anOperator, aTripSection.operator)
    }

}