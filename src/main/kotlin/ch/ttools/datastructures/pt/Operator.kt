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

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as Operator

        if (id != other.id) return false

        return true
    }

    override fun hashCode(): Int {
        return id.hashCode()
    }

    override fun toString(): String {
        return "Operator(id='$id', name='$name')"
    }
}