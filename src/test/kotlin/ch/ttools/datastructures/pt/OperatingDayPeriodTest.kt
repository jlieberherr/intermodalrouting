package ch.ttools.datastructures.pt

import java.time.LocalDate
import kotlin.test.*

class OperatingDayPeriodTest {
    @Test
    fun testIsOperationDay() {
        val startDay = LocalDate.of(2019, 8, 28)
        val endDay = LocalDate.of(2019, 9, 3)
        val tt = Timetable(TimetableMetaData(startDay, endDay))
        val operatingDays = listOf(true, false, true, false, true, true, false)
        val operationDays = OperatingDayPeriod(1, operatingDays)
        assertEquals(1, operationDays.id)
        assertEquals(operatingDays, operationDays.operatingDays)
        assertTrue { operationDays.isOperationDay(startDay, tt) }
        assertFalse { operationDays.isOperationDay(LocalDate.of(2019, 8, 29), tt) }
        assertTrue { operationDays.isOperationDay(LocalDate.of(2019, 8, 30), tt) }
        assertFalse { operationDays.isOperationDay(endDay, tt) }
    }

    @Test
    fun testIsOperationDayFails() {
        val startDay = LocalDate.of(2019, 8, 28)
        val endDay = LocalDate.of(2019, 8, 31)
        val tt = Timetable(TimetableMetaData(startDay, endDay))
        val operationDays = OperatingDayPeriod(1, listOf(true, false, true, false))
        assertFailsWith<IllegalArgumentException> { operationDays.isOperationDay(LocalDate.of(2019, 8, 27), tt) }
        assertFailsWith<IllegalArgumentException> { operationDays.isOperationDay(LocalDate.of(2019, 9, 1), tt) }
    }

    @Test
    fun testHasOperatingDayInPeriod() {
        val startDate = LocalDate.of(2019, 8, 28)
        val endDate = LocalDate.of(2019, 9, 1)
        val tt = Timetable(TimetableMetaData(startDate, endDate))
        val operationDays = OperatingDayPeriod(1, listOf(true, false, false, true, false))
        val fromDate = LocalDate.of(2019, 8, 29)
        val toDate = LocalDate.of(2019, 8, 31)
        assertTrue { operationDays.hasOperatingDayInPeriod(fromDate, toDate, tt) }
    }

    @Test
    fun testHasOperatingDayInPeriodFails() {
        val startDate = LocalDate.of(2019, 8, 28)
        val endDate = LocalDate.of(2019, 9, 1)
        val tt = Timetable(TimetableMetaData(startDate, endDate))
        val operationDays = OperatingDayPeriod(1, listOf(true, false, false, false, false))
        val fromDate = LocalDate.of(2019, 8, 29)
        val toDate = LocalDate.of(2019, 8, 31)
        assertFalse { operationDays.hasOperatingDayInPeriod(fromDate, toDate, tt) }
    }

    @Test
    fun testCutOperatingDayPeriod() {
        val startDate = LocalDate.of(2019, 8, 28)
        val endDate = LocalDate.of(2019, 9, 1)
        val tt = Timetable(TimetableMetaData(startDate, endDate))
        val operationDays = OperatingDayPeriod(1, listOf(true, false, false, true, false))
        val fromDate = LocalDate.of(2019, 8, 29)
        val toDate = LocalDate.of(2019, 8, 31)
        val newODP = operationDays.cutOperatingDayPeriod(fromDate, toDate, tt)
        assertEquals(OperatingDayPeriod(1, listOf(false, false, true)), newODP)
    }

    @Test
    fun testGetConstOperatingDayPeriod() {
        assertTrue {
            listOf(true, true) == getConstOperatingDayPeriod(1, 2, true).operatingDays
        }
        assertTrue {
            listOf(false, false) == getConstOperatingDayPeriod(1, 2, false).operatingDays
        }
    }

    @Test
    fun testNbOperatingDays() {
        val oDP1 = OperatingDayPeriod(1, listOf(true, true, true))
        assertEquals(3, oDP1.nbOperatingDays())

        val oDP2 = OperatingDayPeriod(1, listOf(false, true, false))
        assertEquals(1, oDP2.nbOperatingDays())

        val oDP3 = OperatingDayPeriod(1, listOf(false, false, false))
        assertEquals(0, oDP3.nbOperatingDays())
    }

    @Test
    fun testCombineOr() {
        val bF1 = listOf(false, false, false)
        val bF2 = listOf(false, true, false)
        val bF3 = listOf(true, false, false)

        val combBF = combineOr(listOf(bF1, bF2, bF3))

        assertEquals(listOf(true, true, false), combBF)
    }

    @Test
    fun testCombineOr2() {
        val bF1 = listOf(true, false, false, true, true, false)
        val bF2 = listOf(false, true, false, false, true, true)

        val combBF = combineOr(listOf(bF1, bF2))

        assertEquals(listOf(true, true, false, true, true, true), combBF)
    }


    @Test
    fun testCombineOrFailsNotEqualLength() {
        val bF1 = listOf(false, false, false)
        val bF2 = listOf(false, true)
        assertFailsWith<IllegalArgumentException> { combineOr(listOf(bF1, bF2)) }
    }

    @Test
    fun testCombineOrFailsEmtyList() {
        assertFailsWith<IllegalArgumentException> { combineOr(listOf()) }
    }
}