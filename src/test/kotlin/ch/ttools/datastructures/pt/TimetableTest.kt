package ch.ttools.datastructures.pt

import ch.ttools.PATH_OUTPUT
import ch.ttools.PATH_SAMPLE_CSV_SMALL_CH
import ch.ttools.PATH_SAMPLE_GTFS_FEED_SMALL_CH
import ch.ttools.parsers.parseGTFS
import ch.ttools.parsers.toTimetable
import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotEquals

class TimetableTest {
    @Test
    fun testTimetableConstructor() {
        val startDate = LocalDate.of(2019, 8, 28)
        val endDate = LocalDate.of(2019, 8, 31)
        val metaData = TimetableMetaData(startDate, endDate)
        val tt = Timetable(metaData)
        assertEquals(startDate, tt.metaData.startDate)
        assertEquals(endDate, tt.metaData.endDate)
        assertEquals(0, tt.tripPerId.size)
        assertEquals(0, tt.stopPerId.size)
        assertEquals(0, tt.footpaths.size)
        assertEquals(0, tt.operatorPerId.size)
        assertEquals(0, tt.operatingDayPeriodPerId.size)
        assertEquals(0, tt.tripConnectors.size)
        assertEquals(metaData, tt.metaData)
    }

    @Test
    fun testGetNbDays() {
        val startDate = LocalDate.of(2018, 12, 9)
        val endDate = LocalDate.of(2019, 12, 14)
        val metaData = TimetableMetaData(startDate, endDate)
        val tt = Timetable(metaData)
        assertEquals(371, tt.getNbDays())
    }

    @Test
    fun testTripStopsConsistency() {
        val startDate = LocalDate.of(2019, 8, 28)
        val endDate = LocalDate.of(2019, 8, 31)
        val metaData = TimetableMetaData(startDate, endDate)
        val stop1 = Stop("1")
        val stop2 = Stop("2")
        val aTrip = Trip("t1", listOf(TripSection(stop1, stop2, 10, 20)))
        val tripsPerId = mapOf(aTrip.id to aTrip)
        assertFailsWith<IllegalStateException> {
            Timetable(metaData,
                    tripPerId = tripsPerId,
                    stopPerId = mapOf(stop1.id to stop1))
        }
    }

    @Test
    fun testFootpathStopsConsistency() {
        val startDate = LocalDate.of(2019, 8, 28)
        val endDate = LocalDate.of(2019, 8, 31)
        val metaData = TimetableMetaData(startDate, endDate)
        val stop1 = Stop("1")
        val stop2 = Stop("2")
        val footpaths = listOf(Footpath(stop1, stop2, 60))
        assertFailsWith<IllegalStateException> {
            Timetable(metaData,
                    footpaths = footpaths,
                    stopPerId = mapOf(stop2.id to stop2))
        }
    }

    @Test
    fun testOperatorConsistency() {
        val startDate = LocalDate.of(2019, 8, 28)
        val endDate = LocalDate.of(2019, 8, 31)
        val metaData = TimetableMetaData(startDate, endDate)
        val stop1 = Stop("1")
        val stop2 = Stop("2")
        val sBB = Operator("SBB")
        val aTrip = Trip("t1", listOf(TripSection(stop1, stop2, 10, 20)), operator = sBB)
        val tripsPerId = mapOf(aTrip.id to aTrip)
        val stopsPerId = mapOf(stop1.id to stop1, stop2.id to stop2)
        assertFailsWith<IllegalStateException> {
            Timetable(metaData, tripPerId = tripsPerId, stopPerId = stopsPerId)
        }
    }

    @Test
    fun testOperatingDayPeriodConsistency() {
        val startDate = LocalDate.of(2019, 8, 28)
        val endDate = LocalDate.of(2019, 8, 31)
        val metaData = TimetableMetaData(startDate, endDate)
        val stop1 = Stop("1")
        val stop2 = Stop("2")
        val oDP = getConstOperatingDayPeriod(1, metaData.getNbDays(), true)
        val aTrip = Trip("t1", listOf(TripSection(stop1, stop2, 10, 20)), operatingDays = oDP)
        val tripsPerId = mapOf(aTrip.id to aTrip)
        val stopsPerId = mapOf(stop1.id to stop1, stop2.id to stop2)
        assertFailsWith<IllegalStateException> {
            Timetable(metaData,
                    tripPerId = tripsPerId,
                    stopPerId = stopsPerId,
                    operatorPerId = mapOf(Operator.DEFAULT_OPERATOR.id to Operator.DEFAULT_OPERATOR))
        }
    }

    @Test
    fun testOperatingDayPeriodLengthConsistency() {
        val startDate = LocalDate.of(2019, 8, 28)
        val endDate = LocalDate.of(2019, 8, 31)
        val metaData = TimetableMetaData(startDate, endDate)
        val oDP = getConstOperatingDayPeriod(1, metaData.getNbDays() + 1, true)
        assertFailsWith<IllegalStateException> { Timetable(metaData, operatingDayPeriodPerId = mapOf(oDP.id to oDP)) }
    }

    @Test
    fun testTripConnectorInTripSectionConsistency() {
        val startDate = LocalDate.of(2019, 8, 28)
        val endDate = LocalDate.of(2019, 8, 31)
        val metaData = TimetableMetaData(startDate, endDate)
        val tS1 = TripSection(Stop("1"), Stop("2"), 10, 20)
        val tS2 = TripSection(Stop("2"), Stop("3"), 22, 30)
        Trip("1", listOf(tS1))
        Trip("2", listOf(tS2))
        val tC = TripConnector(tS1, tS2)
        assertFailsWith<IllegalStateException> { Timetable(metaData, tripConnectors = listOf(tC)) }
    }

    @Test
    fun testGetDayIndex() {
        val startDate = LocalDate.of(2018, 12, 9)
        val endDate = LocalDate.of(2019, 12, 14)
        val metaData = TimetableMetaData(startDate, endDate)
        assertEquals(0, metaData.getDayIndex(startDate))
        assertEquals(216, metaData.getDayIndex(LocalDate.of(2019, 7, 13)))
        assertEquals(370, metaData.getDayIndex(endDate))
        assertFailsWith<IllegalArgumentException> { metaData.getDayIndex(LocalDate.of(2018, 12, 8)) }
        assertFailsWith<IllegalArgumentException> { metaData.getDayIndex(LocalDate.of(2019, 12, 15)) }

    }

    @Test
    fun testCompress() {
        val startDate = LocalDate.of(2019, 12, 9)
        val endDate = LocalDate.of(2019, 12, 14)
        val metaData = TimetableMetaData(startDate, endDate)

        val operator1 = Operator("1")
        val operator2 = Operator("2")

        val operatinDays1 = OperatingDayPeriod(1, listOf(true, false, false, true, true, false))
        val operatinDays2 = OperatingDayPeriod(2, listOf(false, true, false, false, true, true))
        val operatingDays1Or2 = OperatingDayPeriod(3, listOf(true, true, false, true, true, true))

        val stop1 = Stop("1")
        val stop2 = Stop("2")
        val stop3 = Stop("3")
        val stop4 = Stop("4")
        val stop5 = Stop("5")

        val tS11 = TripSection(stop1, stop2, 10, 20)
        val tS12 = TripSection(stop2, stop3, 20, 30)
        val t1 = Trip("1", listOf(tS11, tS12), operator = operator1, tripType = TripType.BUS, operatingDays = operatinDays1)

        val tS21 = TripSection(stop1, stop2, 10, 20)
        val tS22 = TripSection(stop2, stop3, 20, 30)
        val t2 = Trip("2", listOf(tS21, tS22), operator = operator1, tripType = TripType.BUS, operatingDays = operatinDays2)

        val tS31 = TripSection(stop1, stop2, 10, 20, boardingAllowed = false)
        val tS32 = TripSection(stop2, stop3, 20, 30)
        val t3 = Trip("3", listOf(tS31, tS32), operator = operator1, tripType = TripType.BUS, operatingDays = operatinDays1)

        val tS41 = TripSection(stop1, stop2, 10, 20)
        val tS42 = TripSection(stop2, stop3, 20, 30)
        val t4 = Trip("4", listOf(tS41, tS42), operator = operator2, tripType = TripType.BUS, operatingDays = operatinDays1)

        val tS51 = TripSection(stop1, stop2, 10, 20)
        val tS52 = TripSection(stop2, stop3, 20, 30)
        val t5 = Trip("5", listOf(tS51, tS52), operator = operator1, tripType = TripType.TRAM, operatingDays = operatinDays1)

        val tS61 = TripSection(stop2, stop3, 10, 20)
        val tS62 = TripSection(stop3, stop4, 20, 30)
        val t6 = Trip("6", listOf(tS61, tS62), operator = operator2, tripType = TripType.BUS, operatingDays = operatinDays1)

        val stopPerId = listOf(stop1, stop2, stop3, stop4, stop5).map { it.id to it }.toMap()
        val footpaths = listOf(Footpath(stop1, stop2, 10))
        val operatorPerId = listOf(operator1, operator2).map { it.id to it }.toMap()
        val operatingDayPeriodPerId = listOf(operatinDays1, operatinDays2).map { it.id to it }.toMap()

        val tSComposed1 = TripSection(stop1, stop2, 10, 20)
        val tSComposed2 = TripSection(stop2, stop3, 20, 30)
        val tComposed = Trip("1_2", listOf(tSComposed1, tSComposed2), operator = operator1, tripType = TripType.BUS, operatingDays = operatingDays1Or2)


        val tt = Timetable(metaData,
                tripPerId = listOf(t1, t2, t3, t4, t5, t6).map { it.id to it }.toMap(),
                stopPerId = stopPerId,
                footpaths = footpaths,
                operatorPerId = operatorPerId,
                operatingDayPeriodPerId = operatingDayPeriodPerId)
        val ttComp = tt.compress()
        assertEquals(mapOf(tComposed.id to tComposed, t3.id to t3, t4.id to t4, t5.id to t5, t6.id to t6), ttComp.tripPerId)
        assertEquals(metaData, ttComp.metaData)
        assertEquals(stopPerId, ttComp.stopPerId)
        assertEquals(footpaths, ttComp.footpaths)
        assertEquals(operatorPerId, ttComp.operatorPerId)
        assertEquals(listOf(operatinDays1, operatingDays1Or2), ttComp.operatingDayPeriodPerId.values.toList())
    }

    @Test
    fun testFilterToDatePeriodFromDateBefore() {
        val startDate1 = LocalDate.of(2019, 12, 9)
        val endDate1 = LocalDate.of(2019, 12, 14)
        val metaData = TimetableMetaData(startDate1, endDate1)
        val fromDate = LocalDate.of(2019, 12, 8)
        val toDate = LocalDate.of(2019, 12, 15)
        val tt = Timetable(metaData)
        assertFailsWith<IllegalArgumentException> { tt.filterToDatePeriod(fromDate, toDate) }
    }

    @Test
    fun testFilterToDatePeriod() {
        val ttIn = fromCsv(PATH_SAMPLE_CSV_SMALL_CH)
        val fromDate = LocalDate.of(2018, 12, 10)
        val toDate = LocalDate.of(2018, 12, 17)
        val ttFiltered = ttIn.filterToDatePeriod(fromDate, toDate)
        assertEquals(fromDate, ttFiltered.metaData.startDate)
        assertEquals(toDate, ttFiltered.metaData.endDate)
        assertEquals(8, ttFiltered.getNbDays())
        assertEquals(8, ttFiltered.operatingDayPeriodPerId.map { (_, oPD) -> oPD.operatingDays.size }.max())
        assertEquals(8, ttFiltered.operatingDayPeriodPerId.map { (_, oPD) -> oPD.operatingDays.size }.min())
        assertEquals(OperatingDayPeriod(5, listOf(true, true, true, true, false, false, true, true)), ttFiltered.operatingDayPeriodPerId[5])
        assertEquals(32, ttFiltered.operatingDayPeriodPerId.size)
        assertEquals(872, ttFiltered.tripPerId.size)
        ttFiltered.tripPerId.forEach { (id, trip) ->
            assertEquals((ttIn.tripPerId[id] ?: error("must not be null")).tripSections, trip.tripSections)
        }
    }

    @Test
    fun testEqualsTrivial() {
        val tt = parseGTFS(PATH_SAMPLE_GTFS_FEED_SMALL_CH).toTimetable()
        assertEquals(tt, tt)
    }

    @Test
    fun testEqualsIfSame() {
        val tt1 = parseGTFS(PATH_SAMPLE_GTFS_FEED_SMALL_CH).toTimetable()
        val tt2 = parseGTFS(PATH_SAMPLE_GTFS_FEED_SMALL_CH).toTimetable()
        assertEquals(tt1, tt2)
    }

    @Test
    fun testNotEqualSimpel() {
        val startDate1 = LocalDate.of(2019, 12, 9)
        val endDate1 = LocalDate.of(2019, 12, 14)
        val metaData1 = TimetableMetaData(startDate1, endDate1)
        val tt1 = Timetable(metaData1)

        val startDate2 = LocalDate.of(2019, 12, 10)
        val endDate2 = LocalDate.of(2019, 12, 14)
        val metaData2 = TimetableMetaData(startDate2, endDate2)
        val tt2 = Timetable(metaData2)
        assertNotEquals(tt1, tt2)
    }

    @Test
    fun testNotEqualOperator() {
        val startDate1 = LocalDate.of(2019, 12, 9)
        val endDate1 = LocalDate.of(2019, 12, 14)
        val metaData1 = TimetableMetaData(startDate1, endDate1)
        val operator1 = Operator("1")
        val tt1 = Timetable(metaData1, operatorPerId = mapOf(operator1.id to operator1))

        val startDate2 = LocalDate.of(2019, 12, 9)
        val endDate2 = LocalDate.of(2019, 12, 14)
        val metaData2 = TimetableMetaData(startDate2, endDate2)
        val operator2 = Operator("2")
        val tt2 = Timetable(metaData2, operatorPerId = mapOf(operator2.id to operator2))
        assertNotEquals(tt1, tt2)
    }

    @Test
    fun testNotEqualTrip() {
        val stop1 = Stop("1")
        val stop2 = Stop("2")
        val stopsPerId = mapOf(stop1.id to stop1, stop2.id to stop2)

        val operator = Operator.DEFAULT_OPERATOR
        val operatingDayPeriod = OperatingDayPeriod.DEFAULT_OPERATING_DAY_PERIOD

        val startDate = LocalDate.of(2019, 12, 9)
        val endDate = LocalDate.of(2019, 12, 9)
        val metaData = TimetableMetaData(startDate, endDate)


        val aTrip1 = Trip("t1", listOf(TripSection(stop1, stop2, 10, 20)))
        val tt1 = Timetable(
                metaData,
                stopPerId = stopsPerId,
                tripPerId = mapOf(aTrip1.id to aTrip1),
                operatorPerId = mapOf(operator.id to operator),
                operatingDayPeriodPerId = mapOf(operatingDayPeriod.id to operatingDayPeriod)
        )

        val aTrip2 = Trip("t1", listOf(TripSection(stop1, stop2, 10, 21)))
        val tt2 = Timetable(
                metaData,
                stopPerId = stopsPerId,
                tripPerId = mapOf(aTrip2.id to aTrip2),
                operatorPerId = mapOf(operator.id to operator),
                operatingDayPeriodPerId = mapOf(operatingDayPeriod.id to operatingDayPeriod)
        )
        assertNotEquals(tt1, tt2)
    }


    @Test
    fun testToFromCsv() {
        val ttIn = parseGTFS(PATH_SAMPLE_GTFS_FEED_SMALL_CH).toTimetable()
        ttIn.toCsv(PATH_OUTPUT)
        val ttAfter = fromCsv(PATH_OUTPUT)
        assertEquals(ttIn, ttAfter)
    }
}