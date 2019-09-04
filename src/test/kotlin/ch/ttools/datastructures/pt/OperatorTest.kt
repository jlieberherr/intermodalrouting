package ch.ttools.datastructures.pt

import java.util.*
import kotlin.test.Test
import kotlin.test.assertEquals


class OperatorTest {
    @Test
    fun testOperatorConstructor1() {
        val anOperator = Operator("1")
        assertEquals("1", anOperator.id)
        assertEquals("", anOperator.name)
        assertEquals(TimeZone.getTimeZone("CET"), anOperator.timeZone)
    }

    @Test
    fun testOperatorConstructor2() {
        val anOperator = Operator("2", "a name", timeZone = TimeZone.getTimeZone("Europe/Berlin"))
        assertEquals("2", anOperator.id)
        assertEquals("a name", anOperator.name)
        assertEquals(TimeZone.getTimeZone("Europe/Berlin"), anOperator.timeZone)
    }
}