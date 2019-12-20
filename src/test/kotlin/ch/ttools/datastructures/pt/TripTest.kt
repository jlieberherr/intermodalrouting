package ch.ttools.datastructures.pt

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
    fun testStops() {
        val firstStop = Stop("1")
        val secondStop = Stop("2")
        val thirdStop = Stop("3")
        val firstTripSection = TripSection(firstStop, secondStop, 120, 180)
        val secondTripSection = TripSection(secondStop, thirdStop, 200, 220)
        val trip = Trip("1", listOf(firstTripSection, secondTripSection))
        assertEquals(listOf(firstStop, secondStop, thirdStop), trip.stops)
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