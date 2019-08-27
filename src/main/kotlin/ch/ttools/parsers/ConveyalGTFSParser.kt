package ch.ttools.parsers

import ch.ttools.datastructures.pt.Timetable
import com.conveyal.gtfs.GTFSFeed
import mu.KotlinLogging
import java.util.zip.ZipFile

private val logger = KotlinLogging.logger {}

fun main(args: Array<String>) {
    Timetable(parseGTFS(args[0]))
}

fun parseGTFS(path: String): GTFSFeed {
    val feed = GTFSFeed()
    feed.loadFromFile(ZipFile(path))
    return feed
}