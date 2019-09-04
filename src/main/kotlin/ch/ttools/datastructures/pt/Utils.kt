package ch.ttools.datastructures.pt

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