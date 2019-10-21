package ch.ttools.datastructures.pt

import kotlin.test.Test
import kotlin.test.assertEquals

class FootpathTest {
    @Test
    fun testFootpathConstructor() {
        val fromStop = Stop("1")
        val toStop = Stop("2")
        val aFootpath = Footpath(fromStop, toStop, 120)
        assertEquals(fromStop, aFootpath.fromStop)
        assertEquals(toStop, aFootpath.toStop)
        assertEquals(120, aFootpath.walkTime)
    }
}