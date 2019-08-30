package ch.ttools.datastructures.pt

import kotlin.test.Test
import kotlin.test.assertEquals

class PointTest {
    @Test
    fun testPointCoordinates() {
        val easting = 43.34595789
        val northing = 7.67889098
        val p = Point(easting, northing)
        assertEquals(p.easting, easting)
        assertEquals(p.northing, northing)
    }
}
