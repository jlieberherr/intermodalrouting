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
        assertEquals(11, tt.tripPerId.size)
        val aTrip = tt.tripPerId["CITY1"] ?: error("must not be null")
        assertEquals("CITY1", aTrip.id)
        assertEquals(4, aTrip.tripSections.size)
        assertEquals(6 * 60 * 60, aTrip.tripSections[0].dep)
        assertEquals(6 * 60 * 60 + 5 * 60, aTrip.tripSections[0].arr)
        assertEquals(6 * 60 * 60 + 14 * 60, aTrip.tripSections[2].dep)
        assertEquals(6 * 60 * 60 + 19 * 60, aTrip.tripSections[2].arr)
        assertEquals(6 * 60 * 60 + 21 * 60, aTrip.tripSections[3].dep)
        assertEquals(6 * 60 * 60 + 26 * 60, aTrip.tripSections[3].arr)

        assertEquals("STAGECOACH", aTrip.tripSections[0].fromStop.id)
        assertEquals("NANAA", aTrip.tripSections[0].toStop.id)
        assertEquals("NADAV", aTrip.tripSections[2].fromStop.id)
        assertEquals("DADAN", aTrip.tripSections[2].toStop.id)
        assertEquals("DADAN", aTrip.tripSections[3].fromStop.id)
        assertEquals("EMSI", aTrip.tripSections[3].toStop.id)

        assertEquals("DTA", aTrip.tripSections[0].operator.id)
        assertEquals("DTA", aTrip.tripSections[2].operator.id)
        assertEquals("DTA", aTrip.tripSections[3].operator.id)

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