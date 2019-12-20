package ch.ttools.datastructures.pt

import ch.ttools.parsers.CSVColumn
import ch.ttools.utils.getCSVParser
import java.util.*
import kotlin.reflect.full.findAnnotation

/**
 * Represents an public transport operator.
 */
class Operator(@CSVColumn("id", 1) val id: String,
               @CSVColumn("name", 2) val name: String = "",
               @CSVColumn("time_zone", 3) val timeZone: TimeZone = TimeZone.getTimeZone("CET")) {
    companion object {
        val DEFAULT_OPERATOR = Operator("default", "default operator")

        fun createFromCSVFile(pathToFolder: String, fileName: String): Map<String, Operator> {
            val colNameId = Operator::id.findAnnotation<CSVColumn>()?.columnName ?: error("cannot be null")
            val colNameName = Operator::name.findAnnotation<CSVColumn>()?.columnName ?: error("cannot be null")
            val colNameTimeZone = Operator::timeZone.findAnnotation<CSVColumn>()?.columnName ?: error("cannot be null")
            return getCSVParser(pathToFolder, fileName).map { rec ->
                val id = rec[colNameId]
                id to Operator(id, rec[colNameName], TimeZone.getTimeZone(rec[colNameTimeZone]))
            }.toMap()
        }
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as Operator

        if (id != other.id) return false
        if (name != other.name) return false
        if (timeZone != other.timeZone) return false

        return true
    }

    override fun hashCode(): Int {
        return id.hashCode()
    }

    override fun toString(): String {
        return "Operator(id='$id', name='$name')"
    }
}