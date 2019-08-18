package ch.ttools.datastructures.pt

import ch.ttools.PATH_SAMPLE_GTFS_FEED
import ch.ttools.parsers.parseGTFS
import org.junit.Test
import kotlin.test.assertEquals

class TimetableTest {
    @Test
    fun testGTFSConstructor() {
        val tt = Timetable(parseGTFS(PATH_SAMPLE_GTFS_FEED))
        assertEquals(9, tt.stops.size)
    }

}