package ch.ttools.datastructures.pt

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class UtilsTest {
    @Test
    fun testNonNegativeModulo() {
        assertEquals(3, 1000003.nonNegativeModulo(5))
        assertEquals(4, 14.nonNegativeModulo(5))
        assertEquals(0, 10.nonNegativeModulo(5))
        assertEquals(0, 5.nonNegativeModulo(5))
        assertEquals(4, 4.nonNegativeModulo(5))
        assertEquals(4, (-1).nonNegativeModulo(5))
        assertEquals(0, (-5).nonNegativeModulo(5))
        assertEquals(2, (-8).nonNegativeModulo(5))
        assertEquals(0, (-10).nonNegativeModulo(5))
        assertEquals(4, (-100000046).nonNegativeModulo(5))
    }

    @Test
    fun testHHMMSSToSeconds() {
        assertEquals(3 * 60 * 60 + 13 * 60, hHMMSSToSeconds("03:13:00"))
        assertEquals(3 * 60 * 60 + 13 * 60, hHMMSSToSeconds("3:13:00"))
        assertEquals(11 * 60 * 60 + 49 * 60, hHMMSSToSeconds("11:49:00"))
        assertEquals(11 * 60 * 60 + 49 * 60, hHMMSSToSeconds("11:49:00"))
        assertEquals(25 * 60 * 60 + 49 * 60, hHMMSSToSeconds("25:49:00"))
        assertFailsWith<IllegalArgumentException> { hHMMSSToSeconds("9:49") }
        assertFailsWith<IllegalArgumentException> { hHMMSSToSeconds("-11:49:13") }
        assertFailsWith<IllegalArgumentException> { hHMMSSToSeconds("9:-15:18") }
        assertFailsWith<IllegalArgumentException> { hHMMSSToSeconds("9:3:-18") }
    }
}