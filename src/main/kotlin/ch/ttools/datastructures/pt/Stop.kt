package ch.ttools.datastructures.pt

import ch.ttools.parsers.CSVColumn


/**
 * Represents a public transit stop.
 * N.B. Two stops are equal if they have the same [id].
 */
class Stop(@CSVColumn("id", 1) val id: String,
           @CSVColumn("code", 2) val code: String = "",
           @CSVColumn("name", 3) val name: String = "",
           easting: Double = DEFAULT_STOP_COORDINATE_EASTING_NORTHING,
           northing: Double = DEFAULT_STOP_COORDINATE_EASTING_NORTHING)
    : Point(easting, northing) {

    companion object {
        const val DEFAULT_STOP_COORDINATE_EASTING_NORTHING = 0.0
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other?.javaClass != javaClass) return false
        if (!super.equals(other)) return false

        other as Stop

        if (id != other.id) return false

        return true
    }

    override fun hashCode(): Int {
        return id.hashCode()
    }

    override fun toString(): String {
        return "Stop(id='$id'" + (if (code == "") "" else ", code='$code'") +
                (if (name == "") "" else ", name='$name'") + ")"
    }
}
