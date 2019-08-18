package ch.ttools.parsers

import com.conveyal.gtfs.GTFSFeed
import mu.KotlinLogging
import java.util.zip.ZipFile

private val logger = KotlinLogging.logger {}

fun main(args: Array<String>) {
    parseGTFS(args[0])
}

fun parseGTFS(path: String): GTFSFeed {
    val feed = GTFSFeed()
    feed.loadFromFile(ZipFile(path))
    logger.info { "# stops: ${feed.stops.size}" }
    logger.info { "# trips: ${feed.trips.size}" }
    logger.info { "# stop_times: ${feed.stop_times.size}" }
    return feed
}