package ch.ttools.routers.raptors.simple

import ch.ttools.datastructures.pt.Connection
import ch.ttools.datastructures.pt.Stop
import ch.ttools.routers.RoutingCore
import java.time.LocalDateTime

class SimpleRaptorCore(val raptorData: SimpleRaptorData) : RoutingCore {

    override fun route(fromStop: Stop, toStop: Stop, desDep: LocalDateTime): List<Connection> {
        return listOf()
    }
}