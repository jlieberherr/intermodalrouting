package ch.ttools.parsers

import com.conveyal.gtfs.GTFSFeed
import org.junit.Test
import kotlin.test.assertEquals

class ConveyalGTFSTest {
    @Test
    fun testConveyalGTFSParser() {
        val path = "src/test/resources/"
        val feed: GTFSFeed = parseGTFS(path + "sample-feed-1.zip")
        assertEquals(9, feed.stops.size)
    }
}