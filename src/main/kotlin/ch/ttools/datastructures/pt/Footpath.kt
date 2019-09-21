package ch.ttools.datastructures.pt

import ch.ttools.parsers.CSVColumn

/**
 * Represents a footpath from one stop to another.
 */
class Footpath(fromStop: Stop, toStop: Stop, @CSVColumn("walk_time", 3) val walkTime: Int) : Section(fromStop, toStop) {
    override fun toString(): String {
        return "Footpath(fromStop=$fromStop, toStop=$toStop, walkTime=$walkTime)"
    }
}