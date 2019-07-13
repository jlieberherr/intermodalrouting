package ch.ttools.parsers

import ch.ttools.datastructures.pt.Stop
import com.conveyal.gtfs.GTFSFeed
import mu.KotlinLogging
import org.apache.commons.csv.CSVFormat
import org.apache.commons.csv.CSVParser
import java.io.FileReader
import java.util.zip.ZipFile


data class GTFSStop(val id: String, val code: String, val name: String, val easting: Double, val northing: Double)

private val logger = KotlinLogging.logger {}

fun main(args: Array<String>) {
    testConveyal(args[0])
}

fun parseStops(pathToStopsFile: String): List<GTFSStop> {
    logger.info { "start parsing stops" }
    val csvParser = CSVParser(FileReader(pathToStopsFile), CSVFormat.DEFAULT.withFirstRecordAsHeader())
    val stops = mutableListOf<GTFSStop>()
    csvParser.forEach { csvRecord -> stops.add(GTFSStop(csvRecord.get("stop_id"), "", csvRecord.get("stop_name"), csvRecord.get("stop_lat").toDouble(), csvRecord.get("stop_lon").toDouble())) }
    logger.info { "end parsing stops. # stops: ${stops.size}" }
    return stops
}

fun testConveyal(path: String): GTFSFeed {
    val feed = GTFSFeed()
    feed.loadFromFile(ZipFile(path))
    logger.info {"# stops: ${feed.stops.size}"}
    val stops = feed.stops.values.map { s -> Stop(s.stop_id, s.stop_code ?: "", s.stop_name ?: "", s.stop_lat, s.stop_lon) }
    logger.info {"# stops: ${stops.size}"}
    logger.info {"# stops: ${stops[24].id}, ${stops[24].code}, ${stops[24].name}, ${stops[24].easting}, ${stops[24].northing}"}
    logger.info {"# trips: ${feed.trips.size}"}
    logger.info {"# stop_times: ${feed.stop_times.size}"}
    return feed
}