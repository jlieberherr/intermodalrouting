package ch.ttools.utils

import org.apache.commons.csv.CSVFormat
import org.apache.commons.csv.CSVParser
import java.nio.file.Files
import java.nio.file.Paths
import java.time.LocalDate
import java.util.*

const val CSV_DELIMITER = ';'

const val NUMBER_SECONDS_PER_MINUTE = 60
const val NUMBER_SECONDS_PER_HOUR = 60 * NUMBER_SECONDS_PER_MINUTE
const val NUMBER_SECONDS_PER_DAY = 24 * NUMBER_SECONDS_PER_HOUR

fun Int.nonNegativeModulo(n: Int): Int {
    val modRes = this % n
    return when {
        (modRes >= 0) -> modRes
        else -> modRes + n
    }
}

fun hHMMSSToSeconds(hHMMSS: String): Int {
    val decomposed = hHMMSS.split(":").map { it.toInt() }
    if (decomposed.size != 3) throw IllegalArgumentException("$hHMMSS is not of the form HH:MM:SS")
    val (h, m, s) = decomposed
    if (h < 0 || m < 0 || s < 0) throw IllegalArgumentException("Hour, minute and seconds must be " +
            "non-negative ($hHMMSS)")
    return NUMBER_SECONDS_PER_HOUR * h + NUMBER_SECONDS_PER_MINUTE * m + s
}

fun secondsToHHMMSS(seconds: Int): String {
    if (seconds < 0) throw IllegalArgumentException("Argument mus be non-negative, but is $seconds.")
    val secs = seconds % NUMBER_SECONDS_PER_MINUTE
    val mins = (seconds - secs) % NUMBER_SECONDS_PER_HOUR / NUMBER_SECONDS_PER_MINUTE
    val hrs = (seconds - mins * NUMBER_SECONDS_PER_MINUTE - secs) / NUMBER_SECONDS_PER_HOUR
    return listOf(hrs, mins, secs).joinToString(":") { String.format("%02d", it) }
}

fun millisToHHMMSS(millis: Long): String {
    val mills = millis % 1000
    val seconds = ((millis - mills) / 1000).toInt()
    return "${secondsToHHMMSS(seconds)}.${String.format("%03d", mills)}"
}

class DateRange(val start: LocalDate, val end: LocalDate) : Iterable<LocalDate> {
    override fun iterator(): Iterator<LocalDate> = object : Iterator<LocalDate> {
        var next = start
        override fun hasNext(): Boolean = next <= end
        override fun next(): LocalDate {
            val res = next
            next = next.plusDays(1)
            return res
        }
    }
}

operator fun LocalDate.rangeTo(other: LocalDate) = DateRange(this, other)

object LogEntryManager {
    data class LogEntry(val msg: String, val startTime: Long)

    private val logStack = Stack<LogEntry>()

    fun startLogEntry(msg: String): String {
        logStack.push(LogEntry(msg, System.currentTimeMillis()))
        return "Start $msg"
    }

    fun endLogEntry(): String {
        val lastLogEntry = logStack.pop()
        val timeElapsed = System.currentTimeMillis() - lastLogEntry.startTime
        return "End ${lastLogEntry.msg}. Time elapsed: ${millisToHHMMSS(timeElapsed)}"
    }
}

fun getCSVParser(pathToFolder: String, fileName: String): CSVParser {
    val reader = Files.newBufferedReader(Paths.get(pathToFolder, "$fileName.csv"))
    return CSVParser(reader, CSVFormat.DEFAULT.withDelimiter(CSV_DELIMITER).withFirstRecordAsHeader())
}