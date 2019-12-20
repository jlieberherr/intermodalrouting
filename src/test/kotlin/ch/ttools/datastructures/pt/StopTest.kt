package ch.ttools.datastructures.pt

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals


class StopTest {
    @Test
    fun testStopProperties() {
        val stop1 = Stop("1")
        val stop2 = Stop("2", "code2", "name2")
        val stop3 = Stop("1", "code3", "name3")
        val stop4 = Stop("1", "code3", "name3", 3.2, 5.4)
        val stop5 = Stop("1", "code3", "name3", 3.2, 5.4)

        assertNotEquals(stop1, stop3)
        assertNotEquals(stop1, stop2)
        assertNotEquals(stop3, stop4)
        assertEquals(stop4, stop5)

        assertEquals("", stop1.code)
        assertEquals("code2", stop2.code)
        assertEquals("name3", stop3.name)
        assertEquals(3.2, stop4.easting)
        assertEquals(5.4, stop4.northing)
    }

    @Test
    fun testStopEquality() {
        val stop1 = Stop("1")
        val stop2 = Stop("2")
        val stop3 = Stop("1")
        assertNotEquals(stop1, stop2)
        assertEquals(stop1, stop3)
    }
}
