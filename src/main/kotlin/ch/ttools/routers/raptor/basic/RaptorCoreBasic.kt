package ch.ttools.routers.raptor.basic

import ch.ttools.datastructures.pt.Connection
import ch.ttools.datastructures.pt.Stop
import java.time.LocalDateTime

class RaptorCoreBasic(val raptorData: RaptorDataBasic) : RoutingCore {

    override fun route(fromStop: Stop, toStop: Stop, desDep: LocalDateTime): List<Connection> {
        return listOf()
    }
}