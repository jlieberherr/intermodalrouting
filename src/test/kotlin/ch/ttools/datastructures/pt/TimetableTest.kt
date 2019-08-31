package ch.ttools.datastructures.pt

import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals

class TimetableTest {
    @Test
    fun testTimetableConstructor() {
        val startDate = LocalDate.of(2019, 8, 28)
        val endDate = LocalDate.of(2019, 8, 31)
        val metaData = TimetableMetaData(startDate, endDate)
        val tt = Timetable(metaData)
        assertEquals(startDate, tt.startDate)
        assertEquals(endDate, tt.endDate)
        assertEquals(0, tt.tripPerId.size)
        assertEquals(0, tt.stopPerId.size)
        assertEquals(0, tt.footpaths.size)
        assertEquals(0, tt.operatorPerId.size)
        assertEquals(0, tt.operatingDayPeriodPerId.size)
        assertEquals(metaData, tt.metaData)
    }

    @Test
    fun testGetNbDays() {
        val startDate = LocalDate.of(2019, 8, 28)
        val endDate = LocalDate.of(2019, 8, 31)
        val metaData = TimetableMetaData(startDate, endDate)
        val tt = Timetable(metaData)
        assertEquals(4, tt.getNbDays())
    }

}