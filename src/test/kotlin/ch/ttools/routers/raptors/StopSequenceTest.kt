package ch.ttools.routers.raptors

import ch.ttools.datastructures.pt.Stop
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals

class StopSequenceTest {
    @Test
    fun testRaptorRoute() {
        val stop1 = Stop("1")
        val stop2 = Stop("2")
        val stop3 = Stop("3")
        val route1 = StopSequence(listOf(stop1, stop2, stop3, stop1))
        val route2 = StopSequence(listOf(stop1, stop2, stop3, stop1))
        assertEquals(route1, route2)
        val route3 = StopSequence(listOf(stop1, stop2, stop1))
        assertNotEquals(route1, route3)
    }
}