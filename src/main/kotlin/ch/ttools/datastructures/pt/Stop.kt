package ch.ttools.datastructures.pt

import ch.ttools.parsers.CSVColumn
import ch.ttools.utils.getCSVParser
import kotlin.reflect.full.findAnnotation


/**
 * Represents a public transit stop.
 */
class Stop(@CSVColumn("id", 1) val id: String,
           @CSVColumn("code", 2) val code: String = "",
           @CSVColumn("name", 3) val name: String = "",
           easting: Double = DEFAULT_STOP_COORDINATE_EASTING_NORTHING,
           northing: Double = DEFAULT_STOP_COORDINATE_EASTING_NORTHING)
    : Point(easting, northing) {

    companion object {
        const val DEFAULT_STOP_COORDINATE_EASTING_NORTHING = 0.0

        fun createFromCSVFile(pathToFolder: String, fileName: String): Map<String, Stop> {
            val colNameId = Stop::id.findAnnotation<CSVColumn>()?.columnName ?: error("cannont be null")
            val colNameCode = Stop::code.findAnnotation<CSVColumn>()?.columnName ?: error("cannont be null")
            val colNameName = Stop::name.findAnnotation<CSVColumn>()?.columnName ?: error("cannont be null")
            val colNameEasting = Stop::easting.findAnnotation<CSVColumn>()?.columnName ?: error("cannont be null")
            val colNameNorthing = Stop::northing.findAnnotation<CSVColumn>()?.columnName ?: error("cannont be null")
            return getCSVParser(pathToFolder, fileName).map { rec ->
                val id = rec[colNameId]
                id to Stop(id, rec[colNameCode], rec[colNameName], rec[colNameEasting].toDouble(), rec[colNameNorthing].toDouble())
            }.toMap()
        }
    }


    override fun toString(): String {
        return "Stop(id='$id'" + (if (code == "") "" else ", code='$code'") +
                (if (name == "") "" else ", name='$name'") + ")"
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false
        if (!super.equals(other)) return false

        other as Stop

        if (id != other.id) return false
        if (code != other.code) return false
        if (name != other.name) return false

        return true
    }

    override fun hashCode(): Int {
        return id.hashCode()
    }
}
