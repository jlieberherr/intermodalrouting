package ch.ttools.datastructures.pt

import java.time.LocalDate
import kotlin.test.*

class OperatingDayPeriodTest {
    @Test
    fun testIsOperationDay() {
        val startDay = LocalDate.of(2019, 8, 28)
        val endDay = LocalDate.of(2019, 9, 3)
        val tt = Timetable(TimetableMetaData(startDay, endDay))
        val boolArray = booleanArrayOf(true, false, true, false, true, true, false)
        val operationDays = OperatingDayPeriod(1, boolArray)
        assertEquals(1, operationDays.id)
        assertEquals(boolArray, operationDays.operatingDays)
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
        val operationDays = OperatingDayPeriod(1, booleanArrayOf(true, false, true, false))
        assertFailsWith<IllegalArgumentException> { operationDays.isOperationDay(LocalDate.of(2019, 8, 27), tt) }
        assertFailsWith<IllegalArgumentException> { operationDays.isOperationDay(LocalDate.of(2019, 9, 1), tt) }
    }

    @Test
    fun testGetConstOperatingDayPeriod() {
        assertTrue {
            booleanArrayOf(true, true) contentEquals getConstOperatingDayPeriod(1, 2, true).operatingDays
        }
        assertTrue {
            booleanArrayOf(false, false) contentEquals getConstOperatingDayPeriod(1, 2, false).operatingDays
        }
    }

    @Test
    fun testNbOperatingDays() {
        val oDP1 = OperatingDayPeriod(1, booleanArrayOf(true, true, true))
        assertEquals(3, oDP1.nbOperatingDays())

        val oDP2 = OperatingDayPeriod(1, booleanArrayOf(false, true, false))
        assertEquals(1, oDP2.nbOperatingDays())

        val oDP3 = OperatingDayPeriod(1, booleanArrayOf(false, false, false))
        assertEquals(0, oDP3.nbOperatingDays())
    }
}