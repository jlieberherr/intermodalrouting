package ch.ttools.routers.raptors.simple

import ch.ttools.datastructures.pt.*
import ch.ttools.routers.NbLegsEarliestArrPair
import ch.ttools.utils.hHMMSSToSeconds
import ch.ttools.utils.secondsToHHMMSS
import org.junit.Ignore
import org.junit.Test
import java.time.LocalDate
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

fun getTrips(routeName: String, stops: List<Stop>, depArrTimeProfilePairs: List<Pair<Int, Int>>, depFirstTrip: Int, takt: Int, nbTrips: Int): List<Trip> {
    return (0 until nbTrips).map { tripIndex ->
        val depTimeFirstStop = depFirstTrip + tripIndex * takt
        Trip("${routeName}_$tripIndex", stops.zipWithNext().mapIndexed { i, (fromStop, toStop) ->
            TripSection(fromStop, toStop, depTimeFirstStop + depArrTimeProfilePairs[i].first, depTimeFirstStop + depArrTimeProfilePairs[i].second)
        })
    }
}

fun getTestTimetable(nb_hours: Int = 4): Timetable {
    val stops = (0..20).map { i -> Stop("Stop_$i") }
    val footpathsInside = stops.map { Footpath(it, it, 2 * 60) }
    val footpaths = footpathsInside + listOf(
            Footpath(stops[4], stops[9], 3 * 60),
            Footpath(stops[9], stops[4], 3 * 60),
            Footpath(stops[10], stops[16], 5 * 60),
            Footpath(stops[16], stops[10], 5 * 60),
            Footpath(stops[18], stops[0], 5 * 60),
            Footpath(stops[0], stops[18], 5 * 60),
            Footpath(stops[5], stops[19], 6 * 60),
            Footpath(stops[19], stops[5], 6 * 60),
    )
    val tripsRoute1 = getTrips("R1", (0..5).map { stops[it] },
            listOf(
                    Pair(0, 5 * 60),
                    Pair(6 * 60, 10 * 60),
                    Pair(11 * 60, 18 * 60),
                    Pair(20 * 60, 28 * 60),
                    Pair(30 * 60, 35 * 60)
            ), hHMMSSToSeconds("06:14:00"), 30 * 60, 2 * nb_hours)
    val tripsRoute2 = getTrips("R2", listOf(stops[6], stops[1], stops[7], stops[8], stops[9], stops[10], stops[11]),
            listOf(
                    Pair(0, 4 * 60),
                    Pair(6 * 60, 8 * 60),
                    Pair(9 * 60, 11 * 60),
                    Pair(12 * 60, 14 * 60),
                    Pair(15 * 60, 17 * 60),
                    Pair(18 * 60, 20 * 60),
            ), hHMMSSToSeconds("06:03:00"), 15 * 60, 4 * nb_hours)
    val tripsRoute3 = getTrips("R3", listOf(stops[12], stops[7], stops[3], stops[13], stops[14], stops[11]),
            listOf(
                    Pair(0, 10 * 60),
                    Pair(12 * 60, 20 * 60),
                    Pair(22 * 60, 30 * 60),
                    Pair(32 * 60, 40 * 60),
                    Pair(42 * 60, 50 * 60)
            ), hHMMSSToSeconds("06:43:00"), 15 * 60, 1 * nb_hours)
    val tripsRoute4 = getTrips("R4", listOf(stops[1], stops[15], stops[13], stops[16], stops[17]),
            listOf(
                    Pair(0, 5 * 60),
                    Pair(5 * 60, 10 * 60),
                    Pair(10 * 60, 15 * 60),
                    Pair(16 * 60, 20 * 60),
            ), hHMMSSToSeconds("06:18:00"), 15 * 60, 2 * nb_hours)
    val startDate = LocalDate.of(2021, 4, 18)
    val stopsPerId = stops.associateBy { it.id }
    val tripsPerId = listOf(tripsRoute1, tripsRoute2, tripsRoute3, tripsRoute4).flatten().associateBy { it.id }
    return Timetable(
            TimetableMetaData(startDate, startDate),
            tripsPerId,
            stopsPerId,
            footpaths,
            mapOf(Operator.DEFAULT_OPERATOR.id to Operator.DEFAULT_OPERATOR),
            mapOf(OperatingDayPeriod.DEFAULT_OPERATING_DAY_PERIOD.id to OperatingDayPeriod.DEFAULT_OPERATING_DAY_PERIOD))
}

class TestTimetableTest {
    @Test
    fun testGetTrips() {
        val stops = (0 until 18).map { i -> Stop("Stop_$i") }
        val tripsRoute1 = getTrips("R1", (0..5).map { stops[it] },
                listOf(
                        Pair(0, 5 * 60),
                        Pair(6 * 60, 10 * 60),
                        Pair(11 * 60, 18 * 60),
                        Pair(20 * 60, 28 * 60),
                        Pair(30 * 60, 35 * 60)
                ), hHMMSSToSeconds("06:14:00"), 30 * 60, 8)
        assertEquals(8, tripsRoute1.size)

        assertEquals("06:14:00", secondsToHHMMSS(tripsRoute1[0].depFirstStop!!))
        assertEquals("06:49:00", secondsToHHMMSS(tripsRoute1[0].arrLastStop!!))
        assertEquals(5, tripsRoute1[0].tripSections.size)
        assertFailsWith<IndexOutOfBoundsException> { tripsRoute1[0].tripSections[5] }

        assertEquals("09:44:00", secondsToHHMMSS(tripsRoute1[7].depFirstStop!!))
        assertEquals("10:19:00", secondsToHHMMSS(tripsRoute1[7].arrLastStop!!))
        assertEquals(5, tripsRoute1[7].tripSections.size)
        assertFailsWith<IndexOutOfBoundsException> { tripsRoute1[7].tripSections[5] }

        assertFailsWith<IndexOutOfBoundsException> { tripsRoute1[8] }
    }

    @Test
    fun testGetTestTimetable() {
        val tt = getTestTimetable()
        assertEquals(21, tt.stopPerId.size)
        assertEquals(21 + 4 * 2, tt.footpaths.size)
        assertEquals(8 + 16 + 4 + 8, tt.tripPerId.size)
    }

}

class SimpleRaptorCoreTest {
    @Ignore
    @Test
    fun testRoute_onTestTimetable() {
        val tt = getTestTimetable()
        val raptorData = tt.createSimpleRaptorData(tt.metaData.startDate, 1)
        val raptorCore = SimpleRaptorCore(raptorData)

        val stop0 = tt.stopPerId["Stop_0"]!!
        val stop1 = tt.stopPerId["Stop_1"]!!
        val stop4 = tt.stopPerId["Stop_4"]!!
        val stop18 = tt.stopPerId["Stop_18"]!!

        assertEquals(
            listOf(NbLegsEarliestArrPair(0, hHMMSSToSeconds("07:32:00"))),
            raptorCore.route(stop0, stop0, "07:32:00")
        )
        assertEquals(
            listOf(NbLegsEarliestArrPair(1, hHMMSSToSeconds("06:19:00"))),
            raptorCore.route(stop0, stop1, "06:00:00")
        )

        assertEquals(
            listOf(NbLegsEarliestArrPair(0, hHMMSSToSeconds("05:05:00"))),
            raptorCore.route(stop18, stop0, "05:00:00")
        )

        assertEquals(listOf(NbLegsEarliestArrPair(1, hHMMSSToSeconds("06:19:00"))), raptorCore.route(stop18, stop1, "06:00:00"))
        assertEquals(listOf(NbLegsEarliestArrPair(1, hHMMSSToSeconds("06:19:00"))), raptorCore.route(stop18, stop1, "06:09:00"))
        assertEquals(listOf(NbLegsEarliestArrPair(1, hHMMSSToSeconds("06:49:00"))), raptorCore.route(stop18, stop1, "06:09:01"))

        assertEquals(listOf(
            NbLegsEarliestArrPair(1, hHMMSSToSeconds("08:42:00")),
            NbLegsEarliestArrPair(2, hHMMSSToSeconds("08:35:00"))
        ), raptorCore.route(stop0, stop4, "08:00:00"))


    }
}

