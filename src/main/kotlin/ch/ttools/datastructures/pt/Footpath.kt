package ch.ttools.datastructures.pt

/**
 * Represents a footpath from one stop to another.
 */
class Footpath(fromStop: Stop, toStop: Stop, val walkTime: Int) : Section(fromStop, toStop) {
    override fun toString(): String {
        return "Footpath(fromStop=$fromStop, toStop=$toStop, walkTime=$walkTime)"
    }
}