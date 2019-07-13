package ch.ttools.datastructures.pt


/**
 * Represents a public transit stop.
 * N.B. Two stops are equal if they have the same [id].
 */
class Stop(val id: String, val code: String = "", val name: String = "", easting: Double = DEFAULT_STOP_COORDINATE_EASTING_NORTHING, northing: Double = DEFAULT_STOP_COORDINATE_EASTING_NORTHING) : Point(easting, northing) {

    companion object {
        val DEFAULT_STOP_COORDINATE_EASTING_NORTHING = 0.0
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
        var result = super.hashCode()
        result = 31 * result + id.hashCode()
        return result
    }

    override fun toString(): String {
        return "GTFSStop(id='$id', code='$code', name='$name')"
    }


}
