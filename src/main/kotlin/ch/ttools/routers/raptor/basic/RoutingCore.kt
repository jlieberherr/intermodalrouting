package ch.ttools.routers.raptor.basic

import ch.ttools.datastructures.pt.Connection
import ch.ttools.datastructures.pt.Stop
import java.time.LocalDateTime

interface RoutingCore {
    fun route(fromStop: Stop, toStop: Stop, desDep: LocalDateTime): List<Connection>
}