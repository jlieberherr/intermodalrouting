package ch.ttools.datastructures.pt

import kotlin.test.Test
import kotlin.test.assertEquals


class OperatorTest {
    @Test
    fun testOperatorConstructor1() {
        val anOperator = Operator("1")
        assertEquals("1", anOperator.id)
        assertEquals("", anOperator.name)
    }

    @Test
    fun testOperatorConstructor2() {
        val anOperator = Operator("2", "a name")
        assertEquals("2", anOperator.id)
        assertEquals("a name", anOperator.name)
    }
}