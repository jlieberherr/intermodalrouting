package ch.ttools.datastructures.pt

import ch.ttools.parsers.CSVColumn
import ch.ttools.utils.getCSVParser
import kotlin.reflect.full.findAnnotation

/**
 * Represents a footpath from one stop to another.
 */
class Footpath(fromStop: Stop, toStop: Stop, @CSVColumn("walk_time", 5) val walkTime: Int) : Section(fromStop, toStop) {

    companion object {
        fun createFromCSVFile(pathToFolder: String, fileName: String, stopPerId: Map<String, Stop>): List<Footpath> {
            val colNameFromStopId = Footpath::fromStop.findAnnotation<CSVColumn>()?.columnName
                    ?: error("cannont be null")
            val colNameToStopId = Footpath::toStop.findAnnotation<CSVColumn>()?.columnName ?: error("cannont be null")
            val colNameWalkTime = Footpath::walkTime.findAnnotation<CSVColumn>()?.columnName ?: error("cannont be null")
            return getCSVParser(pathToFolder, fileName).map { rec ->
                val fromStop = stopPerId[rec[colNameFromStopId]]
                        ?: error("no Stop defined with id ${rec[colNameFromStopId]}")
                val toStop = stopPerId[rec[colNameToStopId]]
                        ?: error("no Stop defined with id ${rec[colNameToStopId]}")
                Footpath(fromStop, toStop, rec[colNameWalkTime].toInt())
            }
        }
    }
    override fun toString(): String {
        return "Footpath(fromStop=$fromStop, toStop=$toStop, walkTime=$walkTime)"
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as Footpath

        if (fromStop != other.fromStop) return false
        if (toStop != other.toStop) return false
        if (walkTime != other.walkTime) return false

        return true
    }

    override fun hashCode(): Int {
        var result = walkTime
        result = 31 * result + fromStop.hashCode()
        result = 31 * result + toStop.hashCode()
        return result
    }


}