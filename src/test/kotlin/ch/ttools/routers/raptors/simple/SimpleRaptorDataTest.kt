package ch.ttools.routers.raptors.simple

import ch.ttools.PATH_SAMPLE_CSV_SMALL_CH
import ch.ttools.datastructures.pt.*
import ch.ttools.routers.raptors.RaptorRoute
import ch.ttools.routers.raptors.StopSequence
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class SimpleRaptorDataTest {

    @Test
    fun testCreateSimpleRaptorData_onlyFunctionality() {
        val tt = fromCsv(PATH_SAMPLE_CSV_SMALL_CH)
        tt.createSimpleRaptorData(tt.metaData.startDate, 2)
    }

    @Test
    fun testGetRaptorRoutesPerStopSequence_checkNumberOfTrips() {
        val tt = fromCsv(PATH_SAMPLE_CSV_SMALL_CH)
        val res = getRaptorRoutesPerStopSequence(tt.tripPerId.values)
        assertEquals(tt.tripPerId.values.size, res.values.sumOf { it1 -> it1.sumOf { it.nbTrips } })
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
        assertEquals(5, stopsArray.size)
        assertEquals(0, stopsArray[0])
        assertEquals(0, stopsArray[1])
        assertEquals(0, stopsArray[2])
        assertEquals(0, stopsArray[3])
        assertEquals(0, stopsArray[4])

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
        assertEquals(25, stopsArray.size)
        assertEquals(2, stopsArray[0])
        assertEquals(2, stopsArray[1])
        assertEquals(0, stopsArray[2])
        assertEquals(0, stopsArray[3])
        assertEquals(10, stopsArray[4])

        assertEquals(1, stopsArray[5])
        assertEquals(1, stopsArray[6])
        assertEquals(4, stopsArray[7])
        assertEquals(4, stopsArray[8])
        assertEquals(20, stopsArray[9])

        assertEquals(1, stopsArray[15])
        assertEquals(2, stopsArray[16])
        assertEquals(8, stopsArray[17])
        assertEquals(8, stopsArray[18])
        assertEquals(40, stopsArray[19])

        assertEquals(0, stopsArray[20])
        assertEquals(1, stopsArray[21])
        assertEquals(12, stopsArray[23])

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

    @Test
    fun testGetArrTime() {
        val simpleRaptorData = SimpleRaptorData(stopTimesArray = intArrayOf(10, 20, 21, 30, 32, 40, 110, 120, 121, 130, 132, 140, 141, 150, 210, 220))

        assertEquals(20, simpleRaptorData.getArrTime(0, 1))
        assertEquals(30, simpleRaptorData.getArrTime(0, 2))
        assertEquals(40, simpleRaptorData.getArrTime(0, 3))

        assertEquals(120, simpleRaptorData.getArrTime(6, 1))
        assertEquals(130, simpleRaptorData.getArrTime(6, 2))
        assertEquals(140, simpleRaptorData.getArrTime(6, 3))
        assertEquals(150, simpleRaptorData.getArrTime(6, 4))

        assertEquals(220, simpleRaptorData.getArrTime(14, 1))
    }

    @Test
    fun testGetDepTime() {
        val simpleRaptorData = SimpleRaptorData(stopTimesArray = intArrayOf(10, 20, 21, 30, 32, 40, 110, 120, 121, 130, 132, 140, 141, 150, 210, 220))

        assertEquals(10, simpleRaptorData.getDepTime(0, 0))
        assertEquals(21, simpleRaptorData.getDepTime(0, 1))
        assertEquals(32, simpleRaptorData.getDepTime(0, 2))

        assertEquals(110, simpleRaptorData.getDepTime(6, 0))
        assertEquals(121, simpleRaptorData.getDepTime(6, 1))
        assertEquals(132, simpleRaptorData.getDepTime(6, 2))
        assertEquals(141, simpleRaptorData.getDepTime(6, 3))

        assertEquals(210, simpleRaptorData.getDepTime(14, 0))
    }

    @Test
    fun testGetNbTripsInRoute() {
        val simpleRaptorData = SimpleRaptorData(routesArray = intArrayOf(3, -1, -1, -1, 7, -1, -1, -1, 2, -1, -1, -1))

        assertEquals(3, simpleRaptorData.getNbOfTripsInRoute(0))
        assertEquals(7, simpleRaptorData.getNbOfTripsInRoute(1))
        assertEquals(2, simpleRaptorData.getNbOfTripsInRoute(2))
    }

    @Test
    fun testGetNbStopsInRoute() {
        val simpleRaptorData = SimpleRaptorData(routesArray = intArrayOf(-1, 3, -1, -1, -1, 7, -1, -1, -1, 2, -1, -1))

        assertEquals(3, simpleRaptorData.getNbOfStopsInRoute(0))
        assertEquals(7, simpleRaptorData.getNbOfStopsInRoute(1))
        assertEquals(2, simpleRaptorData.getNbOfStopsInRoute(2))
    }

    @Test
    fun testGetStartIndexOfRouteInStopTimesArray() {
        val simpleRaptorData =
            SimpleRaptorData(routesArray = intArrayOf(-1, -1, -1, 0, -1, -1, -1, 15, -1, -1, -1, 2562))

        assertEquals(0, simpleRaptorData.getStartIndexOfRouteInStopTimesArray(0))
        assertEquals(15, simpleRaptorData.getStartIndexOfRouteInStopTimesArray(1))
        assertEquals(2562, simpleRaptorData.getStartIndexOfRouteInStopTimesArray(2))
    }

    @Test
    fun testGetNbRoutesAtStop() {
        val simpleRaptorData =
            SimpleRaptorData(stopsArray = intArrayOf(3, -1, -1, -1, -1, 1, -1, -1, -1, -1, 5, -1, -1, -1, -1))
        assertEquals(3, simpleRaptorData.getNbOfRoutesAtStop(0))
        assertEquals(1, simpleRaptorData.getNbOfRoutesAtStop(1))
        assertEquals(5, simpleRaptorData.getNbOfRoutesAtStop(2))
    }

    @Test
    fun testGetNbOutgoinFootpathsAtStop() {
        val simpleRaptorData =
            SimpleRaptorData(stopsArray = intArrayOf(-1, 3, -1, -1, -1, -1, 1, -1, -1, -1, -1, 5, -1, -1, -1))
        assertEquals(3, simpleRaptorData.getNbOfOutgoinFootpathsAtStop(0))
        assertEquals(1, simpleRaptorData.getNbOfOutgoinFootpathsAtStop(1))
        assertEquals(5, simpleRaptorData.getNbOfOutgoinFootpathsAtStop(2))
    }

    @Test
    fun testGetStartIndexOfStopBlockInStopRoutes() {
        val simpleRaptorData =
            SimpleRaptorData(stopsArray = intArrayOf(-1, -1, 3, -1, -1, -1, -1, 1, -1, -1, -1, -1, 5, -1, -1))
        assertEquals(3, simpleRaptorData.getStartIndexOfStopBlockInStopRoutes(0))
        assertEquals(1, simpleRaptorData.getStartIndexOfStopBlockInStopRoutes(1))
        assertEquals(5, simpleRaptorData.getStartIndexOfStopBlockInStopRoutes(2))
    }

    @Test
    fun testGetStartIndexOfStopBlockInFootpathsArray() {
        val simpleRaptorData =
            SimpleRaptorData(stopsArray = intArrayOf(-1, -1, -1, 3, -1, -1, -1, -1, 1, -1, -1, -1, -1, 5, -1))
        assertEquals(3, simpleRaptorData.getStartIndexOfStopBlockInFootpathsArray(0))
        assertEquals(1, simpleRaptorData.getStartIndexOfStopBlockInFootpathsArray(1))
        assertEquals(5, simpleRaptorData.getStartIndexOfStopBlockInFootpathsArray(2))
    }

    @Test
    fun testGetRouteIndexFromStopRoutesArray() {
        val simpleRaptorData =
            SimpleRaptorData(stopRoutesArray = intArrayOf(3, -1, 10, -1, 5, -1, 11, -1, 8, -1, 9, -1))
        assertEquals(3, simpleRaptorData.getRouteIndexOutOfStopRoutesArray(0, 0))
        assertEquals(10, simpleRaptorData.getRouteIndexOutOfStopRoutesArray(0, 1))
        assertEquals(5, simpleRaptorData.getRouteIndexOutOfStopRoutesArray(0, 2))
        assertEquals(11, simpleRaptorData.getRouteIndexOutOfStopRoutesArray(6, 0))
        assertEquals(8, simpleRaptorData.getRouteIndexOutOfStopRoutesArray(8, 0))
        assertEquals(9, simpleRaptorData.getRouteIndexOutOfStopRoutesArray(8, 1))
    }

    @Test
    fun testGetFirstRouteElementIndexOfStopOutOfStopRoutesArray() {
        val simpleRaptorData =
            SimpleRaptorData(stopRoutesArray = intArrayOf(-1, 3, -1, 10, -1, 5, -1, 11, -1, 8, -1, 9))
        assertEquals(3, simpleRaptorData.getFirstRouteElementIndexOfStopOutOfStopRoutesArray(0, 0))
        assertEquals(10, simpleRaptorData.getFirstRouteElementIndexOfStopOutOfStopRoutesArray(0, 1))
        assertEquals(5, simpleRaptorData.getFirstRouteElementIndexOfStopOutOfStopRoutesArray(0, 2))
        assertEquals(11, simpleRaptorData.getFirstRouteElementIndexOfStopOutOfStopRoutesArray(6, 0))
        assertEquals(8, simpleRaptorData.getFirstRouteElementIndexOfStopOutOfStopRoutesArray(8, 0))
        assertEquals(9, simpleRaptorData.getFirstRouteElementIndexOfStopOutOfStopRoutesArray(8, 1))
    }

    @Test
    fun testGetStartIndexOfRouteBlockInRouteStopsArray() {
        val simpleRaptorData = SimpleRaptorData(routesArray = intArrayOf(-1, -1, 3, -1, -1, -1, 5, -1, -1, -1, 7, -1))
        assertEquals(3, simpleRaptorData.getStartIndexOfRouteBlockInRouteStopsArray(0))
        assertEquals(5, simpleRaptorData.getStartIndexOfRouteBlockInRouteStopsArray(1))
        assertEquals(7, simpleRaptorData.getStartIndexOfRouteBlockInRouteStopsArray(2))
    }

    @Test
    fun testGetToStopIndex() {
        val simpleRaptorData = SimpleRaptorData(footpathsArray = intArrayOf(5, -1, 3, -1, 1, -1))
        assertEquals(5, simpleRaptorData.getToStopIndex(0, 0))
        assertEquals(3, simpleRaptorData.getToStopIndex(0, 1))
        assertEquals(1, simpleRaptorData.getToStopIndex(4, 0))
    }

    @Test
    fun testGetWalkTime() {
        val simpleRaptorData = SimpleRaptorData(footpathsArray = intArrayOf(-1, 120, -1, 180, -1, 240))
        assertEquals(120, simpleRaptorData.getWalkTime(0, 0))
        assertEquals(180, simpleRaptorData.getWalkTime(0, 1))
        assertEquals(240, simpleRaptorData.getWalkTime(4, 0))
    }

    @Test
    fun testGetStopIndexOfRouteElementIndex() {
        val simpleRaptorData = SimpleRaptorData(
            routesArray = intArrayOf(-1, -1, 0, -1, -1, -1, 4, -1, -1, -1, 7, -1),
            routeStopsArray = intArrayOf(
                10, 11, 12, 13,
                20, 21, 22,
                30, 21
            )
        )
        assertEquals(10, simpleRaptorData.getStopIndexOfRouteElementIndex(0, 0))
        assertEquals(11, simpleRaptorData.getStopIndexOfRouteElementIndex(0, 1))
        assertEquals(13, simpleRaptorData.getStopIndexOfRouteElementIndex(0, 3))
        assertEquals(20, simpleRaptorData.getStopIndexOfRouteElementIndex(1, 0))
        assertEquals(22, simpleRaptorData.getStopIndexOfRouteElementIndex(1, 2))
        assertEquals(30, simpleRaptorData.getStopIndexOfRouteElementIndex(2, 0))
        assertEquals(21, simpleRaptorData.getStopIndexOfRouteElementIndex(2, 1))
    }

    @Test
    fun testGetEarliestTrip() {
        val routesArray = intArrayOf(
            3, 4, -1, 0,
            1, 2, -1, 18,
            2, 3, -1, 20,
            5, 3, -1, 28
        )
        val stopTimesArray = intArrayOf(
            10, 20, 21, 30, 31, 40,
                110, 120, 121, 130, 131, 140,
                210, 220, 221, 230, 231, 240,

                310, 321,

                410, 420, 421, 430,
                510, 520, 521, 530,

                610, 620, 621, 630,
                710, 720, 721, 730,
                810, 820, 821, 830,
                910, 920, 921, 930,
                1010, 1020, 1021, 1030
        )
        val simpleRaptorData = SimpleRaptorData(routesArray = routesArray, stopTimesArray = stopTimesArray)

        // first route, first stop
        assertEquals(0, simpleRaptorData.getEarliestTrip(0, 0, 8))
        assertEquals(0, simpleRaptorData.getEarliestTrip(0, 0, 10))
        assertEquals(6, simpleRaptorData.getEarliestTrip(0, 0, 11))
        assertEquals(6, simpleRaptorData.getEarliestTrip(0, 0, 110))
        assertEquals(12, simpleRaptorData.getEarliestTrip(0, 0, 111))
        assertEquals(12, simpleRaptorData.getEarliestTrip(0, 0, 210))
        assertEquals(-1, simpleRaptorData.getEarliestTrip(0, 0, 211))
        assertEquals(-1, simpleRaptorData.getEarliestTrip(0, 0, 1000))

        // first route, second stop
        assertEquals(0, simpleRaptorData.getEarliestTrip(0, 1, 18))
        assertEquals(0, simpleRaptorData.getEarliestTrip(0, 1, 21))
        assertEquals(6, simpleRaptorData.getEarliestTrip(0, 1, 22))
        assertEquals(6, simpleRaptorData.getEarliestTrip(0, 1, 121))
        assertEquals(12, simpleRaptorData.getEarliestTrip(0, 1, 122))
        assertEquals(12, simpleRaptorData.getEarliestTrip(0, 1, 221))
        assertEquals(-1, simpleRaptorData.getEarliestTrip(0, 1, 222))
        assertEquals(-1, simpleRaptorData.getEarliestTrip(0, 1, 1000))

        // first route, fourth stop
        assertFailsWith<IllegalStateException> { simpleRaptorData.getEarliestTrip(0, 3, 8) }

        // second route, first stop
        assertEquals(18, simpleRaptorData.getEarliestTrip(1, 0, 300))
        assertEquals(18, simpleRaptorData.getEarliestTrip(1, 0, 310))
        assertEquals(-1, simpleRaptorData.getEarliestTrip(1, 0, 311))

        // second route, second stop
        assertFailsWith<IllegalStateException> { simpleRaptorData.getEarliestTrip(1, 1, 8) }

        // third route, first stop
        assertEquals(20, simpleRaptorData.getEarliestTrip(2, 0, 400))
        assertEquals(20, simpleRaptorData.getEarliestTrip(2, 0, 410))
        assertEquals(24, simpleRaptorData.getEarliestTrip(2, 0, 411))
        assertEquals(24, simpleRaptorData.getEarliestTrip(2, 0, 510))
        assertEquals(-1, simpleRaptorData.getEarliestTrip(2, 0, 511))

        // third route, second stop
        assertEquals(20, simpleRaptorData.getEarliestTrip(2, 1, 400))
        assertEquals(20, simpleRaptorData.getEarliestTrip(2, 1, 421))
        assertEquals(24, simpleRaptorData.getEarliestTrip(2, 1, 422))
        assertEquals(24, simpleRaptorData.getEarliestTrip(2, 1, 521))
        assertEquals(-1, simpleRaptorData.getEarliestTrip(2, 1, 522))

        // third route, third stop
        assertFailsWith<IllegalStateException> { simpleRaptorData.getEarliestTrip(2, 2, 8) }

        // forth route, first stop
        assertEquals(28, simpleRaptorData.getEarliestTrip(3, 0, 400))
        assertEquals(28, simpleRaptorData.getEarliestTrip(3, 0, 610))
        assertEquals(32, simpleRaptorData.getEarliestTrip(3, 0, 611))
        assertEquals(44, simpleRaptorData.getEarliestTrip(3, 0, 1010))
        assertEquals(-1, simpleRaptorData.getEarliestTrip(3, 0, 1011))

        // forth route, second stop
        assertEquals(28, simpleRaptorData.getEarliestTrip(3, 1, 400))
        assertEquals(28, simpleRaptorData.getEarliestTrip(3, 1, 621))
        assertEquals(32, simpleRaptorData.getEarliestTrip(3, 1, 622))
        assertEquals(44, simpleRaptorData.getEarliestTrip(3, 1, 1021))
        assertEquals(-1, simpleRaptorData.getEarliestTrip(3, 1, 1022))

        // forth route, third stop
        assertFailsWith<IllegalStateException> { simpleRaptorData.getEarliestTrip(3, 2, 8) }
    }

    @Test
    fun testGetFirstRaptorRouteElements() {
        val stop0 = Stop("0")
        val stop1 = Stop("1")
        val stop2 = Stop("2")
        val rR0 = RaptorRoute(setOf(Trip("t1", listOf(TripSection(stop0, stop1, 10, 20)))))
        val rR1 = RaptorRoute(setOf(Trip("t2", listOf(TripSection(stop0, stop2, 100, 120)))))
        val rR2 = RaptorRoute(setOf(Trip("t3", listOf(TripSection(stop1, stop2, 200, 220)))))
        val raptorRouteElements = listOf<RaptorRouteElement>(
            RaptorRouteElement(rR0, 3),
            RaptorRouteElement(rR1, 2), RaptorRouteElement(rR1, 4), RaptorRouteElement(rR1, 10),
            RaptorRouteElement(rR2, 3), RaptorRouteElement(rR2, 1)
        )
        val firstRaptorRouteElements = getFirstRaptorRouteElements(raptorRouteElements)
        assertEquals(3, firstRaptorRouteElements.size)
        assertTrue { firstRaptorRouteElements.contains(RaptorRouteElement(rR0, 3)) }
        assertTrue { firstRaptorRouteElements.contains(RaptorRouteElement(rR1, 2)) }
        assertTrue { firstRaptorRouteElements.contains(RaptorRouteElement(rR2, 1)) }
        assertFalse { firstRaptorRouteElements.contains(RaptorRouteElement(rR1, 4)) }
    }
}

