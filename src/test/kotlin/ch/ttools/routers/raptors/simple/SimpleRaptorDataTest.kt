package ch.ttools.routers.raptors.simple

import ch.ttools.PATH_SAMPLE_CSV_SMALL_CH
import ch.ttools.datastructures.pt.*
import ch.ttools.routers.raptors.RaptorRoute
import ch.ttools.routers.raptors.StopSequence
import org.junit.Test
import kotlin.test.assertEquals

class SimpleRaptorDataTest {
    @Test
    fun testGetRaptorRoutesPerStopSequence_checkNumberOfTrips() {
        val tt = fromCsv(PATH_SAMPLE_CSV_SMALL_CH)
        val res = getRaptorRoutesPerStopSequence(tt.tripPerId.values)
        assertEquals(tt.tripPerId.values.size, res.values.map { it1 -> it1.map { it.nbTrips }.sum() }.sum())
    }

    @Test
    fun testGetRaptorRoutesPerStopSequence_noTrips() {
        assertEquals(0, getRaptorRoutesPerStopSequence(listOf()).size)
    }

    @Test
    fun testGetRaptorRoutesPerStopSequence_withOvertake() {
        val firstStop = Stop("1")
        val secondStop = Stop("2")
        val thirdStop = Stop("3")
        val firstTripSection = TripSection(firstStop, secondStop, 120, 180)
        val firstTripSection2 = TripSection(firstStop, secondStop, 130, 190)
        val secondTripSection = TripSection(secondStop, thirdStop, 200, 220)
        val secondTripSection2 = TripSection(secondStop, thirdStop, 200, 220)
        val trip1 = Trip("1", listOf(firstTripSection, secondTripSection))
        val trip2 = Trip("2", listOf(firstTripSection2, secondTripSection2))
        val res = getRaptorRoutesPerStopSequence(setOf(trip1, trip2))
        val stopSequence = StopSequence(listOf(firstStop, secondStop, thirdStop))
        assertEquals(mapOf(stopSequence to setOf(RaptorRoute(setOf(trip1)), RaptorRoute(setOf(trip2)))), res)
    }

    @Test
    fun testGetRaptorRoutesPerStopSequence_withOvertake_2() {
        val firstStop = Stop("1")
        val secondStop = Stop("2")
        val thirdStop = Stop("3")
        val firstTripSection = TripSection(firstStop, secondStop, 120, 180)
        val firstTripSection2 = TripSection(firstStop, secondStop, 130, 190)
        val secondTripSection = TripSection(secondStop, thirdStop, 200, 220)
        val secondTripSection2 = TripSection(secondStop, thirdStop, 200, 218)
        val trip1 = Trip("1", listOf(firstTripSection, secondTripSection))
        val trip2 = Trip("2", listOf(firstTripSection2, secondTripSection2))
        val res = getRaptorRoutesPerStopSequence(setOf(trip1, trip2))
        val stopSequence = StopSequence(listOf(firstStop, secondStop, thirdStop))
        assertEquals(mapOf(stopSequence to setOf(RaptorRoute(setOf(trip1)), RaptorRoute(setOf(trip2)))), res)
    }

    @Test
    fun testGetRaptorRoutesPerStopSequence_withOvertake_noOvertake() {
        val firstStop = Stop("1")
        val secondStop = Stop("2")
        val thirdStop = Stop("3")
        val firstTripSection = TripSection(firstStop, secondStop, 120, 180)
        val firstTripSection2 = TripSection(firstStop, secondStop, 130, 190)
        val secondTripSection = TripSection(secondStop, thirdStop, 200, 220)
        val secondTripSection2 = TripSection(secondStop, thirdStop, 201, 221)
        val trip1 = Trip("1", listOf(firstTripSection, secondTripSection))
        val trip2 = Trip("2", listOf(firstTripSection2, secondTripSection2))
        val res = getRaptorRoutesPerStopSequence(setOf(trip1, trip2))
        val stopSequence = StopSequence(listOf(firstStop, secondStop, thirdStop))
        assertEquals(mapOf(stopSequence to setOf(RaptorRoute(setOf(trip1, trip2)))), res)
    }

    @Test
    fun testGetRaptorRoutesPerStopSequence_withOvertake_noOvertake_multipleStopSequences() {
        val firstStop = Stop("1")
        val secondStop = Stop("2")
        val thirdStop = Stop("3")
        val fourthStop = Stop("4")
        val firstTripSection = TripSection(firstStop, secondStop, 120, 180)
        val firstTripSection2 = TripSection(firstStop, secondStop, 130, 190)
        val secondTripSection = TripSection(secondStop, thirdStop, 200, 220)
        val secondTripSection2 = TripSection(secondStop, fourthStop, 200, 220)
        val trip1 = Trip("1", listOf(firstTripSection, secondTripSection))
        val trip2 = Trip("2", listOf(firstTripSection2, secondTripSection2))
        val res = getRaptorRoutesPerStopSequence(setOf(trip1, trip2))
        assertEquals(mapOf(StopSequence(listOf(firstStop, secondStop, thirdStop)) to setOf(RaptorRoute(setOf(trip1))),
                StopSequence(listOf(firstStop, secondStop, fourthStop)) to setOf(RaptorRoute(setOf(trip2)))), res)
    }

    @Test
    fun testGetRoutesArrayRouteStopsArrayStopTimesArrayTriple_emptyData() {
        val triple = getRoutesArrayRouteStopsArrayStopTimesArrayTriple(listOf(), mapOf())
        assertEquals(0, triple.routesArray.size)
        assertEquals(0, triple.routeStopsArray.size)
        assertEquals(0, triple.stopTimesArray.size)
    }

    @Test
    fun testGetRoutesArrayRouteStopsArrayStopTimesArrayTriple_oneTripWithOneTripSection() {
        val firstStop = Stop("1")
        val secondStop = Stop("2")
        val tripSection = TripSection(firstStop, secondStop, 100, 110)
        val trip = Trip("t", listOf(tripSection))
        val triple = getRoutesArrayRouteStopsArrayStopTimesArrayTriple(
                listOf(RaptorRoute(setOf(trip))), mapOf(firstStop to 0, secondStop to 1))
        val routesArray = triple.routesArray
        assertEquals(4, routesArray.size)
        assertEquals(1, routesArray[0])
        assertEquals(2, routesArray[1])
        assertEquals(0, routesArray[2])
        assertEquals(0, routesArray[3])

        val routeStopsArray = triple.routeStopsArray
        assertEquals(2, routeStopsArray.size)
        assertEquals(0, routeStopsArray[0])
        assertEquals(1, routeStopsArray[1])

        val stopTimesArray = triple.stopTimesArray
        assertEquals(2, stopTimesArray.size)
        assertEquals(100, stopTimesArray[0])
        assertEquals(110, stopTimesArray[1])
    }

    @Test
    fun testGetRoutesArrayRouteStopsArrayStopTimesArrayTriple_oneTripWithTwoTripSections() {
        val firstStop = Stop("1")
        val secondStop = Stop("2")
        val thirdStop = Stop("3")
        val firstTripSection = TripSection(firstStop, secondStop, 100, 110)
        val secondTripSection = TripSection(secondStop, thirdStop, 111, 120)
        val trip = Trip("t", listOf(firstTripSection, secondTripSection))
        val triple = getRoutesArrayRouteStopsArrayStopTimesArrayTriple(
                listOf(RaptorRoute(setOf(trip))), mapOf(firstStop to 0, secondStop to 1, thirdStop to 2))
        val routesArray = triple.routesArray
        assertEquals(4, routesArray.size)
        assertEquals(1, routesArray[0])
        assertEquals(3, routesArray[1])
        assertEquals(0, routesArray[2])
        assertEquals(0, routesArray[3])

        val routeStopsArray = triple.routeStopsArray
        assertEquals(3, routeStopsArray.size)
        assertEquals(0, routeStopsArray[0])
        assertEquals(1, routeStopsArray[1])
        assertEquals(2, routeStopsArray[2])

        val stopTimesArray = triple.stopTimesArray
        assertEquals(4, stopTimesArray.size)
        assertEquals(100, stopTimesArray[0])
        assertEquals(110, stopTimesArray[1])
        assertEquals(111, stopTimesArray[2])
        assertEquals(120, stopTimesArray[3])
    }

    @Test
    fun testGetRoutesArrayRouteStopsArrayStopTimesArrayTriple_oneRaptorRouteTwoTrips() {
        val s1 = Stop("1")
        val s2 = Stop("2")
        val s3 = Stop("3")
        val tS11 = TripSection(s1, s2, 100, 110)
        val tS12 = TripSection(s2, s3, 111, 120)
        val t1 = Trip("t1", listOf(tS11, tS12))
        val tS21 = TripSection(s1, s2, 200, 210)
        val tS22 = TripSection(s2, s3, 211, 220)
        val t2 = Trip("t2", listOf(tS21, tS22))
        val triple = getRoutesArrayRouteStopsArrayStopTimesArrayTriple(
                listOf(RaptorRoute(setOf(t1, t2))), mapOf(s1 to 0, s2 to 1, s3 to 2))
        val routesArray = triple.routesArray
        assertEquals(4, routesArray.size)
        assertEquals(2, routesArray[0])
        assertEquals(3, routesArray[1])
        assertEquals(0, routesArray[2])
        assertEquals(0, routesArray[3])

        val routeStopsArray = triple.routeStopsArray
        assertEquals(3, routeStopsArray.size)
        assertEquals(0, routeStopsArray[0])
        assertEquals(1, routeStopsArray[1])
        assertEquals(2, routeStopsArray[2])

        val stopTimesArray = triple.stopTimesArray
        assertEquals(8, stopTimesArray.size)
        assertEquals(100, stopTimesArray[0])
        assertEquals(110, stopTimesArray[1])
        assertEquals(111, stopTimesArray[2])
        assertEquals(120, stopTimesArray[3])
        assertEquals(200, stopTimesArray[4])
        assertEquals(210, stopTimesArray[5])
        assertEquals(211, stopTimesArray[6])
        assertEquals(220, stopTimesArray[7])
    }

    @Test
    fun testGetRoutesArrayRouteStopsArrayStopTimesArrayTriple_twoRaptorRoutes() {
        val s1 = Stop("1")
        val s2 = Stop("2")
        val s3 = Stop("3")
        val tS11 = TripSection(s1, s2, 100, 110)
        val tS12 = TripSection(s2, s3, 111, 120)
        val t1 = Trip("t1", listOf(tS11, tS12))
        val tS21 = TripSection(s1, s2, 200, 210)
        val tS22 = TripSection(s2, s3, 211, 220)
        val t2 = Trip("t2", listOf(tS21, tS22))
        val s4 = Stop("4")
        val tS31 = TripSection(s1, s4, 300, 310)
        val t3 = Trip("t3", listOf(tS31))
        val triple = getRoutesArrayRouteStopsArrayStopTimesArrayTriple(
                listOf(RaptorRoute(setOf(t1, t2)), RaptorRoute(setOf(t3))), mapOf(s1 to 0, s2 to 1, s3 to 2, s4 to 3))
        val routesArray = triple.routesArray
        assertEquals(8, routesArray.size)
        assertEquals(2, routesArray[0])
        assertEquals(3, routesArray[1])
        assertEquals(0, routesArray[2])
        assertEquals(0, routesArray[3])
        assertEquals(1, routesArray[4])
        assertEquals(2, routesArray[5])
        assertEquals(3, routesArray[6])
        assertEquals(8, routesArray[7])

        val routeStopsArray = triple.routeStopsArray
        assertEquals(5, routeStopsArray.size)
        assertEquals(0, routeStopsArray[0])
        assertEquals(1, routeStopsArray[1])
        assertEquals(2, routeStopsArray[2])
        assertEquals(0, routeStopsArray[3])
        assertEquals(3, routeStopsArray[4])

        val stopTimesArray = triple.stopTimesArray
        assertEquals(10, stopTimesArray.size)
        assertEquals(100, stopTimesArray[0])
        assertEquals(110, stopTimesArray[1])
        assertEquals(111, stopTimesArray[2])
        assertEquals(120, stopTimesArray[3])
        assertEquals(200, stopTimesArray[4])
        assertEquals(210, stopTimesArray[5])
        assertEquals(211, stopTimesArray[6])
        assertEquals(220, stopTimesArray[7])
        assertEquals(300, stopTimesArray[8])
        assertEquals(310, stopTimesArray[9])
    }

    @Test
    fun testGetStopsArrayStopRoutesArrayFootpathsArrayTriple_noStops() {
        val triple = getStopsArrayStopRoutesArrayFootpathsArrayTriple(listOf(), listOf(), mapOf())
        assertEquals(0, triple.stopsArray.size)
        assertEquals(0, triple.stopRoutesArray.size)
        assertEquals(0, triple.footpathsArray.size)
    }

    @Test
    fun testGetStopsArrayStopRoutesArrayFootpathsArrayTriple_onlyOneStop() {
        val triple = getStopsArrayStopRoutesArrayFootpathsArrayTriple(listOf(), listOf(), mapOf(Stop("s1") to 0))
        val stopsArray = triple.stopsArray
        assertEquals(4, stopsArray.size)
        assertEquals(0, stopsArray[0])
        assertEquals(0, stopsArray[1])
        assertEquals(0, stopsArray[2])
        assertEquals(0, stopsArray[3])

        assertEquals(0, triple.stopRoutesArray.size)
        assertEquals(0, triple.footpathsArray.size)
    }

    @Test
    fun testGetStopsArrayStopRoutesArrayFootpathsArrayTriple_moreRealistic() {

        val s1 = Stop("1")
        val fp1 = Footpath(s1, s1, 10)
        val s2 = Stop("2")
        val fp2 = Footpath(s2, s2, 20)
        val s3 = Stop("3")
        val fp3 = Footpath(s3, s3, 30)
        val tS11 = TripSection(s1, s2, 100, 110)
        val tS12 = TripSection(s2, s3, 111, 120)
        val t1 = Trip("t1", listOf(tS11, tS12))
        val tS21 = TripSection(s1, s2, 200, 210)
        val tS22 = TripSection(s2, s3, 211, 220)
        val t2 = Trip("t2", listOf(tS21, tS22))
        val s4 = Stop("4")
        val fp4 = Footpath(s4, s4, 40)
        val tS31 = TripSection(s1, s4, 300, 310)
        val t3 = Trip("t3", listOf(tS31))
        val s5 = Stop("5")
        val fp5 = Footpath(s5, s5, 50)
        val fp45 = Footpath(s4, s5, 120)
        val fp12 = Footpath(s1, s2, 300)

        val triple = getStopsArrayStopRoutesArrayFootpathsArrayTriple(
                listOf(RaptorRoute(setOf(t1, t2)), RaptorRoute(setOf(t3))),
                listOf(fp1, fp2, fp3, fp4, fp5, fp45, fp12),
                mapOf(s1 to 0, s2 to 1, s3 to 2, s4 to 3, s5 to 4))
        val stopsArray = triple.stopsArray
        assertEquals(20, stopsArray.size)
        assertEquals(2, stopsArray[0])
        assertEquals(2, stopsArray[1])
        assertEquals(0, stopsArray[2])
        assertEquals(0, stopsArray[3])

        assertEquals(1, stopsArray[4])
        assertEquals(1, stopsArray[5])
        assertEquals(4, stopsArray[6])
        assertEquals(4, stopsArray[7])

        assertEquals(1, stopsArray[12])
        assertEquals(2, stopsArray[13])
        assertEquals(8, stopsArray[14])
        assertEquals(8, stopsArray[15])

        assertEquals(0, stopsArray[16])
        assertEquals(1, stopsArray[17])
        assertEquals(12, stopsArray[19])

        val stopRoutesArray = triple.stopRoutesArray
        assertEquals(10, stopRoutesArray.size)
        assertEquals(0, stopRoutesArray[0])
        assertEquals(0, stopRoutesArray[1])
        assertEquals(1, stopRoutesArray[2])
        assertEquals(0, stopRoutesArray[3])
        assertEquals(0, stopRoutesArray[4])
        assertEquals(1, stopRoutesArray[5])
        assertEquals(0, stopRoutesArray[6])
        assertEquals(2, stopRoutesArray[7])
        assertEquals(1, stopRoutesArray[8])
        assertEquals(1, stopRoutesArray[9])

        val footpathsArray = triple.footpathsArray
        assertEquals(14, footpathsArray.size)
        assertEquals(0, footpathsArray[0])
        assertEquals(10, footpathsArray[1])
        assertEquals(1, footpathsArray[2])
        assertEquals(300, footpathsArray[3])
        assertEquals(1, footpathsArray[4])
        assertEquals(20, footpathsArray[5])
        assertEquals(3, footpathsArray[8])
        assertEquals(40, footpathsArray[9])
        assertEquals(4, footpathsArray[10])
        assertEquals(120, footpathsArray[11])
        assertEquals(4, footpathsArray[12])
        assertEquals(50, footpathsArray[13])

    }

}

