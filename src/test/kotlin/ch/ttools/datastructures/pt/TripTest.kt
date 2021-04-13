package ch.ttools.datastructures.pt

import ch.ttools.routers.raptors.StopSequence
import kotlin.test.*


class TripTest {
    @Test
    fun testTripConstructor() {
        val firstStop = Stop("1")
        val secondStop = Stop("2")
        val thirdStop = Stop("3")
        val firstTripSection = TripSection(firstStop, secondStop, 120, 180)
        val secondTripSection = TripSection(secondStop, thirdStop, 200, 220)
        assertNull(firstTripSection.trip)
        assertNull(secondTripSection.trip)
        val trip = Trip("1", listOf(firstTripSection, secondTripSection))
        assertEquals("1", trip.id)
        assertEquals(OperatingDayPeriod.DEFAULT_OPERATING_DAY_PERIOD, trip.operatingDays)
        assertEquals(Operator.DEFAULT_OPERATOR, trip.operator)
        assertEquals(TripType.UNDEFINED, trip.tripType)
        assertEquals(TripType.UNDEFINED.typeName, trip.tripType.typeName)
        assertEquals(firstTripSection, trip.tripSections[0])
        assertEquals(secondTripSection, trip.tripSections[1])
        assertEquals(TripType.UNDEFINED, trip.tripType)
        assertEquals(trip, firstTripSection.trip)
        assertEquals(trip, secondTripSection.trip)
        assertFailsWith<IllegalAccessException> { Trip("2", listOf(firstTripSection)) }
        assertFailsWith<IllegalAccessException> { firstTripSection.trip = trip }
        assertFailsWith<IllegalArgumentException> { firstTripSection.trip = null }
        assertEquals(firstStop, trip.firstStop)
        assertEquals(thirdStop, trip.lastStop)
        assertEquals(120, trip.depFirstStop)
        assertEquals(220, trip.arrLastStop)
    }

    @Test
    fun testTripConstructorNotConsistentStops() {
        val firstStop = Stop("1")
        val secondStop = Stop("2")
        val thirdStop = Stop("3")
        val firstTripSection = TripSection(firstStop, secondStop, 120, 180)
        val secondTripSection = TripSection(firstStop, thirdStop, 200, 220)
        assertFailsWith<IllegalStateException> { Trip("1", listOf(firstTripSection, secondTripSection)) }
    }

    @Test
    fun testTripConstructorNotConsistentTimes() {
        val firstStop = Stop("1")
        val secondStop = Stop("2")
        val thirdStop = Stop("3")
        val firstTripSection = TripSection(firstStop, secondStop, 120, 180)
        val secondTripSection = TripSection(secondStop, thirdStop, 170, 220)
        assertFailsWith<IllegalStateException> { Trip("1", listOf(firstTripSection, secondTripSection)) }
    }

    @Test
    fun testTripConstructorNotConsistentTimes2() {
        assertFailsWith<IllegalStateException> {
            Trip("1", listOf(TripSection(Stop("1"), Stop("2"), 120, 110)))
        }
    }

    @Test
    fun testTripConstructorNegativeTime() {
        assertFailsWith<IllegalStateException> {
            Trip("1", listOf(TripSection(Stop("1"), Stop("2"), -1, 110)))
        }
    }

    @Test
    fun testTripConstructor2() {
        val operatingDays = OperatingDayPeriod(1, listOf(true, false))
        val anOperator = Operator("1")
        val trip = Trip("1", listOf(), operator = anOperator, operatingDays = operatingDays)
        assertEquals(operatingDays, trip.operatingDays)
        assertEquals(anOperator, trip.operator)
    }

    @Test
    fun testTripEquals() {
        val firstStop = Stop("1")
        val secondStop = Stop("2")
        val thirdStop = Stop("3")
        val firstTripSection = TripSection(firstStop, secondStop, 120, 180)
        val firstTripSection2 = TripSection(firstStop, secondStop, 120, 180)
        val secondTripSection = TripSection(secondStop, thirdStop, 200, 220)
        val secondTripSection2 = TripSection(secondStop, thirdStop, 200, 220)
        val trip1 = Trip("1", listOf(firstTripSection, secondTripSection))
        val trip2 = Trip("2", listOf(firstTripSection2, secondTripSection2))
        assertTrue { trip1 == trip2 }
    }

    @Test
    fun testStopSequence() {
        val firstStop = Stop("1")
        val secondStop = Stop("2")
        val thirdStop = Stop("3")
        val firstTripSection = TripSection(firstStop, secondStop, 120, 180)
        val secondTripSection = TripSection(secondStop, thirdStop, 200, 220)
        val trip = Trip("1", listOf(firstTripSection, secondTripSection))
        assertEquals(StopSequence(listOf(firstStop, secondStop, thirdStop)), trip.stopSequence)
    }

    @Test
    fun testCanBePutToSameRouteOk() {
        val firstStop = Stop("1")
        val secondStop = Stop("2")
        val thirdStop = Stop("3")
        val firstTripSection = TripSection(firstStop, secondStop, 120, 180)
        val firstTripSection2 = TripSection(firstStop, secondStop, 130, 190)
        val secondTripSection = TripSection(secondStop, thirdStop, 200, 220)
        val secondTripSection2 = TripSection(secondStop, thirdStop, 210, 230)
        val trip1 = Trip("1", listOf(firstTripSection, secondTripSection))
        val trip2 = Trip("2", listOf(firstTripSection2, secondTripSection2))
        assertTrue(trip1.canBePutToSameRaptorRoute(trip2))
        assertTrue(trip2.canBePutToSameRaptorRoute(trip1))
        assertTrue(trip1.canBePutToSameRaptorRoute(trip1))
        assertTrue(trip2.canBePutToSameRaptorRoute(trip2))
    }

    @Test
    fun testCanBePutToSameRouteSame() {
        val firstStop = Stop("1")
        val secondStop = Stop("2")
        val thirdStop = Stop("3")
        val firstTripSection = TripSection(firstStop, secondStop, 120, 180)
        val firstTripSection2 = TripSection(firstStop, secondStop, 120, 180)
        val secondTripSection = TripSection(secondStop, thirdStop, 200, 220)
        val secondTripSection2 = TripSection(secondStop, thirdStop, 200, 220)
        val trip1 = Trip("1", listOf(firstTripSection, secondTripSection))
        val trip2 = Trip("2", listOf(firstTripSection2, secondTripSection2))
        assertTrue(trip1.canBePutToSameRaptorRoute(trip2))
        assertTrue(trip2.canBePutToSameRaptorRoute(trip1))
        assertTrue(trip1.canBePutToSameRaptorRoute(trip1))
        assertTrue(trip2.canBePutToSameRaptorRoute(trip2))
    }

    @Test
    fun testCanBePutToSameRouteNotOk1() {
        val firstStop = Stop("1")
        val secondStop = Stop("2")
        val thirdStop = Stop("3")
        val firstTripSection = TripSection(firstStop, secondStop, 120, 180)
        val firstTripSection2 = TripSection(firstStop, secondStop, 130, 170)
        val secondTripSection = TripSection(secondStop, thirdStop, 200, 220)
        val secondTripSection2 = TripSection(secondStop, thirdStop, 180, 200)
        val trip1 = Trip("1", listOf(firstTripSection, secondTripSection))
        val trip2 = Trip("2", listOf(firstTripSection2, secondTripSection2))
        assertFalse(trip1.canBePutToSameRaptorRoute(trip2))
        assertFalse(trip2.canBePutToSameRaptorRoute(trip1))
    }

    @Test
    fun testCanBePutToSameRouteNotOk2() {
        val firstStop = Stop("1")
        val secondStop = Stop("2")
        val thirdStop = Stop("3")
        val firstTripSection = TripSection(firstStop, secondStop, 120, 180)
        val firstTripSection2 = TripSection(firstStop, secondStop, 130, 190)
        val secondTripSection = TripSection(secondStop, thirdStop, 200, 220)
        val secondTripSection2 = TripSection(secondStop, thirdStop, 200, 220)
        val trip1 = Trip("1", listOf(firstTripSection, secondTripSection))
        val trip2 = Trip("2", listOf(firstTripSection2, secondTripSection2))
        assertFalse(trip1.canBePutToSameRaptorRoute(trip2))
        assertFalse(trip2.canBePutToSameRaptorRoute(trip1))
    }

    @Test
    fun testTripEquals2() {
        val firstStop = Stop("1")
        val secondStop = Stop("2")
        val thirdStop = Stop("3")
        val firstTripSection = TripSection(firstStop, secondStop, 120, 180)
        val firstTripSection2 = TripSection(firstStop, secondStop, 120, 180)
        val secondTripSection = TripSection(secondStop, thirdStop, 200, 220)
        val secondTripSection2 = TripSection(secondStop, firstStop, 200, 220)
        val trip1 = Trip("1", listOf(firstTripSection, secondTripSection))
        val trip2 = Trip("2", listOf(firstTripSection2, secondTripSection2))
        assertTrue { trip1 != trip2 }
    }

}