package ch.ttools.parsers

import mu.KotlinLogging
import org.apache.commons.csv.CSVFormat
import org.apache.commons.csv.CSVParser
import java.io.FileReader


data class Stop(val id: String, val code: String, val name: String, val easting: Double, val northing: Double)

private val logger = KotlinLogging.logger {}

fun main(args: Array<String>) {
    parseStops(args[0])
}

fun parseStops(pathToStopsFile: String): List<Stop> {
    logger.info { "start parsing stops" }
    val csvParser = CSVParser(FileReader(pathToStopsFile), CSVFormat.DEFAULT.withFirstRecordAsHeader())
    val stops = mutableListOf<Stop>()
    csvParser.forEach { csvRecord -> stops.add(Stop(csvRecord.get("stop_id"), "", csvRecord.get("stop_name"), csvRecord.get("stop_lat").toDouble(), csvRecord.get("stop_lon").toDouble())) }
    logger.info { "end parsing stops. # stops: ${stops.size}" }
    return stops
}