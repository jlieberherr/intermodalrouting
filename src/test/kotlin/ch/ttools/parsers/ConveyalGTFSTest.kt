package ch.ttools.parsers

import ch.ttools.PATH_SAMPLE_GTFS_FEED
import com.conveyal.gtfs.GTFSFeed
import org.junit.Test
import kotlin.test.assertEquals

class ConveyalGTFSTest {
    @Test
    fun testConveyalGTFSParser() {
        val feed: GTFSFeed = parseGTFS(PATH_SAMPLE_GTFS_FEED)
        assertEquals(9, feed.stops.size)
    }
}