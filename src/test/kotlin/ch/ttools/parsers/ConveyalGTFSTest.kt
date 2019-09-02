package ch.ttools.parsers

import ch.ttools.PATH_SAMPLE_GTFS_FEED
import ch.ttools.PATH_SAMPLE_GTFS_FEED_SMALL_CH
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
        assertEquals(9, tt.stopPerId.values.size)
        assertEquals(0, tt.footpaths.size)
        assertEquals(LocalDate.of(2007, 1, 1), tt.startDate)
        assertEquals(LocalDate.of(2010, 12, 31), tt.endDate)
        // TODO("test trip-sections")
        // TODO("test operation days")
    }

    @Test
    fun testGTFSConstructorSmall() {
        val tt = parseGTFS(PATH_SAMPLE_GTFS_FEED_SMALL_CH).toTimetable()
        assertEquals(89, tt.stopPerId.size)
        assertEquals(168, tt.footpaths.size)
        assertEquals(5, tt.operatorPerId.size)
        assertEquals(2272, tt.tripPerId.size)
        assertEquals(LocalDate.of(2018, 12, 9), tt.startDate)
        assertEquals(LocalDate.of(2019, 12, 14), tt.endDate)
        // TODO("test trip-sections")
        // TODO("test operation days")
    }


}