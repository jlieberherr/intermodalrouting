package ch.ttools.datastructures.pt

import java.util.*

/**
 * Represents an operator.
 */
class Operator(val id: String,
               val name: String = "",
               val timeZone: TimeZone = TimeZone.getTimeZone("CET")) {
    companion object {
        val DEFAULT_OPERATOR = Operator("default", "default operator")
    }
}