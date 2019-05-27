package ch.ttools.parsers

import org.junit.Test
import kotlin.test.assertEquals

class StopTest {
    @Test
    fun testParseStops() {
        assertEquals(108, parseStops("src/test/resources/stops.txt").size)
    }
}