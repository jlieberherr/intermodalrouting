package ch.ttools.routers.raptor.basic

import ch.ttools.datastructures.pt.Connection
import ch.ttools.datastructures.pt.Stop
import java.time.LocalTime

class RaptorCoreBasic(val raptorData: RaptorData) {

    fun route(fromStop: Stop, toStop: Stop, desDep: LocalTime): List<Connection> {
        return listOf()
    }
}