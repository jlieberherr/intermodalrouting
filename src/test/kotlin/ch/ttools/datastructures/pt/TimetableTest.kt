package ch.ttools.datastructures.pt

import java.lang.IllegalArgumentException
import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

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
        val aTrip = Trip("t1", listOf(TripSection(stop1, stop2, 10, 20, operator = sBB)))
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
        val aTrip = Trip("t1", listOf(TripSection(stop1, stop2, 10, 20, operatingDays = oDP)))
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
}