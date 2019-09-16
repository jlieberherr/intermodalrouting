package ch.ttools.datastructures.pt

import ch.ttools.parsers.CSVColumn

/**
 * Represents a section from one [Stop] to another.
 */
open class Section(@CSVColumn("from_stop_id") val fromStop: Stop, @CSVColumn("to_stop_id") val toStop: Stop)