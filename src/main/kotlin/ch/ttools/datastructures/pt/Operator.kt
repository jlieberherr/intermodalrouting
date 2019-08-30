package ch.ttools.datastructures.pt

/**
 * Represents a operator
 */
class Operator(val id: String, val name: String = "") {
    companion object {
        val DEFAULT_OPERATOR = Operator("default", "default operator")
    }
}