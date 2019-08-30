package ch.ttools.parsers

import ch.ttools.PATH_SAMPLE_GTFS_FEED
import com.conveyal.gtfs.GTFSFeed
import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals

class ConveyalGTFSTest {
    @Test
    fun testConveyalGTFSParser() {
        val feed: GTFSFeed = parseGTFS(PATH_SAMPLE_GTFS_FEED)
        assertEquals(9, feed.stops.size)
    }

    @Test
    fun testGTFSConstructor() {
        val tt = parseGTFS(PATH_SAMPLE_GTFS_FEED).toTimetable()
        assertEquals(9, tt.stopsPerId.values.size)
        assertEquals(LocalDate.of(2007, 1, 1), tt.startDate)
        assertEquals(LocalDate.of(2010, 12, 31), tt.endDate)
    }
}