package ch.ttools.datastructures.pt

import ch.ttools.parsers.CSVColumn

/**
 * Represents a point on the surface of the earth in WGS84-coordinates.
 */
open class Point(@CSVColumn("easting", 9) val easting: Double, @CSVColumn("northing", 10) val northing: Double) {

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other?.javaClass != javaClass) return false

        other as Point

        if (easting != other.easting) return false
        if (northing != other.northing) return false

        return true
    }

    override fun hashCode(): Int {
        var result = easting.hashCode()
        result = 31 * result + northing.hashCode()
        return result
    }

    override fun toString(): String {
        return "Point(easting=$easting, northing=$northing)"
    }
}


