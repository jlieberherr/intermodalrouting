package ch.ttools.datastructures.pt

import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals

class TimetableTest {
    @Test
    fun testGetNbDays() {
        val tt = Timetable(LocalDate.of(2019, 8, 28), LocalDate.of(2019, 8, 31))
        assertEquals(4, tt.getNbDays())
        assertEquals(0, tt.tripsPerId.size)
        assertEquals(0, tt.stopsPerId.size)
        assertEquals(0, tt.footpaths.size)
        assertEquals(0, tt.operatorsPerId.size)
        assertEquals(0, tt.operatingDayPeriodsPerId.size)
    }

}