package ch.ttools.parsers

import ch.ttools.PATH_SAMPLE_GTFS_FEED
import ch.ttools.PATH_SAMPLE_GTFS_FEED_SMALL_CH
import ch.ttools.datastructures.pt.OperatingDayPeriod
import ch.ttools.datastructures.pt.TimetableMetaData
import ch.ttools.datastructures.pt.TripType
import ch.ttools.utils.hHMMSSToSeconds
import com.conveyal.gtfs.GTFSFeed
import com.conveyal.gtfs.model.Calendar
import com.conveyal.gtfs.model.CalendarDate
import com.conveyal.gtfs.model.Service
import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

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
        val expStartDate = LocalDate.of(2007, 1, 1)
        val expEndDate = LocalDate.of(2010, 12, 31)
        assertEquals(expStartDate, tt.metaData.startDate)
        assertEquals(expEndDate, tt.metaData.endDate)
        assertEquals(11, tt.tripPerId.size)
        val aStop = tt.stopPerId["NADAV"] ?: error("must not be null")
        assertEquals("NADAV", aStop.id)
        assertEquals("North Ave / D Ave N (Demo)", aStop.name)
        assertEquals(36.914893, aStop.northing)
        assertEquals(-116.76821, aStop.easting)
        val aTrip = tt.tripPerId["CITY1"] ?: error("")
        assertEquals("CITY1", aTrip.id)
        assertEquals(4, aTrip.tripSections.size)
        assertEquals(TripType.BUS, aTrip.tripType)
        assertEquals(hHMMSSToSeconds("06:00:00"), aTrip.tripSections[0].dep)
        assertEquals(hHMMSSToSeconds("06:05:00"), aTrip.tripSections[0].arr)
        assertEquals(hHMMSSToSeconds("06:14:00"), aTrip.tripSections[2].dep)
        assertEquals(hHMMSSToSeconds("06:19:00"), aTrip.tripSections[2].arr)
        assertEquals(hHMMSSToSeconds("06:21:00"), aTrip.tripSections[3].dep)
        assertEquals(hHMMSSToSeconds("06:26:00"), aTrip.tripSections[3].arr)

        assertEquals("STAGECOACH", aTrip.tripSections[0].fromStop.id)
        assertEquals("NANAA", aTrip.tripSections[0].toStop.id)
        assertEquals("NADAV", aTrip.tripSections[2].fromStop.id)
        assertEquals("DADAN", aTrip.tripSections[2].toStop.id)
        assertEquals("DADAN", aTrip.tripSections[3].fromStop.id)
        assertEquals("EMSI", aTrip.tripSections[3].toStop.id)

        assertEquals("DTA", aTrip.operator.id)

        val metaData = TimetableMetaData(expStartDate, expEndDate)
        val bitField = MutableList(metaData.getNbDays()) { true }
        val exclDateIndex = metaData.getDayIndex(LocalDate.of(2007, 6, 4))
        bitField[exclDateIndex] = false
        val expODP = OperatingDayPeriod(0, bitField)
        assertEquals(expODP, aTrip.operatingDays)
    }

    @Test
    fun testGTFSConstructorSmall() {
        val tt = parseGTFS(PATH_SAMPLE_GTFS_FEED_SMALL_CH).toTimetable()
        assertEquals(89, tt.stopPerId.size)
        assertEquals(168, tt.footpaths.size)
        assertEquals(5, tt.operatorPerId.size)
        assertEquals(2272, tt.tripPerId.size)
        val expStartDate = LocalDate.of(2018, 12, 9)
        val expEndDate = LocalDate.of(2019, 12, 14)
        assertEquals(expStartDate, tt.metaData.startDate)
        assertEquals(expEndDate, tt.metaData.endDate)

        val aTrip = tt.tripPerId["1.TA.26-759-j19-1.1.R"] ?: error("")
        assertEquals("1.TA.26-759-j19-1.1.R", aTrip.id)
        assertEquals(8, aTrip.tripSections.size)
        assertEquals(TripType.UNDEFINED, aTrip.tripType)  // trip-types not defined correctly in the gtfs-feed!
        assertEquals(hHMMSSToSeconds("28:18:00"), aTrip.tripSections[0].dep)
        assertEquals(hHMMSSToSeconds("28:19:00"), aTrip.tripSections[0].arr)
        assertEquals(hHMMSSToSeconds("28:19:00"), aTrip.tripSections[2].dep)
        assertEquals(hHMMSSToSeconds("28:20:00"), aTrip.tripSections[2].arr)
        assertEquals(hHMMSSToSeconds("28:25:00"), aTrip.tripSections[7].dep)
        assertEquals(hHMMSSToSeconds("28:25:00"), aTrip.tripSections[7].arr)

        assertEquals("8590548", aTrip.tripSections[0].fromStop.id)
        assertEquals("8590558", aTrip.tripSections[0].toStop.id)
        assertEquals("8590556", aTrip.tripSections[2].fromStop.id)
        assertEquals("8590906", aTrip.tripSections[2].toStop.id)
        assertEquals("8590902", aTrip.tripSections[7].fromStop.id)
        assertEquals("8590905", aTrip.tripSections[7].toStop.id)

        val metaData = TimetableMetaData(expStartDate, expEndDate)
        val bitField = MutableList(metaData.getNbDays()) { false }
        val incDateIndex = metaData.getDayIndex(LocalDate.of(2018, 12, 31))
        bitField[incDateIndex] = true
        val expODP = OperatingDayPeriod(0, bitField)
        assertEquals(expODP, aTrip.operatingDays)
    }

    @Test
    fun testAggregateSortAndReindexBitFields() {
        val bF1 = mutableListOf(true, true, false)
        val bF2 = mutableListOf(true, false, false)
        val bF3 = mutableListOf(true, true, false)
        val bF4 = mutableListOf(true, true, true)

        val bitFieldPerOldId = mapOf(
                "1" to bF1,
                "2" to bF2,
                "3" to bF3,
                "4" to bF4
        )
        val (bitFieldPerNewId, newIdPerOldId) = aggregateSortAndReindexBitFields(bitFieldPerOldId)
        assertEquals(mapOf("4" to 0, "1" to 1, "3" to 1, "2" to 2), newIdPerOldId)
        assertEquals(mapOf(0 to bF4, 1 to bF3, 2 to bF2), bitFieldPerNewId)
        assertEquals(mapOf(0 to bF4, 1 to bF1, 2 to bF2), bitFieldPerNewId)
    }

    private fun createCalendarDate(localDate: LocalDate, exceptionType: Int): CalendarDate {
        val calendarDate = CalendarDate()
        calendarDate.date = localDate
        calendarDate.exception_type = exceptionType
        return calendarDate
    }

    @Test
    fun testCreateBitFieldFromService() {
        val startDate = LocalDate.of(2019, 9, 5)
        val endDate = LocalDate.of(2019, 9, 9)
        val metaData = TimetableMetaData(startDate, endDate)
        val serviceId = "1"
        val aService = Service(serviceId)
        aService.calendar = Calendar()
        aService.calendar.start_date = startDate
        aService.calendar.end_date = endDate
        aService.calendar.sunday = 0
        aService.calendar.monday = 1
        aService.calendar.tuesday = 0
        aService.calendar.wednesday = 1
        aService.calendar.thursday = 0
        aService.calendar.friday = 1
        aService.calendar.saturday = 0

        val dateInc = LocalDate.of(2019, 9, 7)
        val dateExcl = LocalDate.of(2019, 9, 6)

        aService.calendar_dates = mapOf(
                dateInc to createCalendarDate(dateInc, 1),
                dateExcl to createCalendarDate(dateExcl, 2)
        )

        val bitField = createBitFieldFromService(metaData, aService)
        assertEquals(listOf(false, false, true, false, true), bitField)
    }

    @Test
    fun testCreateBitFieldFromServiceTimetablePeriodNotSameAsServicePeriod() {
        val startDate = LocalDate.of(2019, 9, 3)
        val endDate = LocalDate.of(2019, 9, 11)
        val metaData = TimetableMetaData(startDate, endDate)
        val serviceId = "1"
        val aService = Service(serviceId)
        aService.calendar = Calendar()
        aService.calendar.start_date = LocalDate.of(2019, 9, 5)
        aService.calendar.end_date = LocalDate.of(2019, 9, 9)
        aService.calendar.sunday = 0
        aService.calendar.monday = 1
        aService.calendar.tuesday = 0
        aService.calendar.wednesday = 1
        aService.calendar.thursday = 0
        aService.calendar.friday = 1
        aService.calendar.saturday = 0

        val dateInc = LocalDate.of(2019, 9, 7)
        val dateExcl = LocalDate.of(2019, 9, 6)

        aService.calendar_dates = mapOf(
                dateInc to createCalendarDate(dateInc, 1),
                dateExcl to createCalendarDate(dateExcl, 2)
        )

        val bitField = createBitFieldFromService(metaData, aService)
        assertEquals(listOf(false, false, false, false, true, false, true, false, false), bitField)
    }

    @Test
    fun testCreateBitFieldFromServiceFailsBecauseStartDateOfServiceBeforeTimetablePeriod() {
        val startDate = LocalDate.of(2019, 9, 5)
        val endDate = LocalDate.of(2019, 9, 9)
        val metaData = TimetableMetaData(startDate, endDate)
        val serviceId = "1"
        val aService = Service(serviceId)
        aService.calendar = Calendar()
        aService.calendar.start_date = startDate.minusDays(1)
        aService.calendar.end_date = endDate
        assertFailsWith<IllegalArgumentException> { createBitFieldFromService(metaData, aService) }
    }

    @Test
    fun testCreateBitFieldFromServiceFailsBecauseEndDateOfServiceAfterTimetablePeriod() {
        val startDate = LocalDate.of(2019, 9, 5)
        val endDate = LocalDate.of(2019, 9, 9)
        val metaData = TimetableMetaData(startDate, endDate)
        val serviceId = "1"
        val aService = Service(serviceId)
        aService.calendar = Calendar()
        aService.calendar.start_date = startDate
        aService.calendar.end_date = endDate.plusDays(1)
        assertFailsWith<IllegalArgumentException> { createBitFieldFromService(metaData, aService) }
    }


}