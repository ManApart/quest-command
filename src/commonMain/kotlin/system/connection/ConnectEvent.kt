package system.connection

import core.Player
import core.events.PlayerEvent

data class ConnectEvent(override val subject: Player, val playerName: String, val host: String = "localhost", val port: String = "8080") : PlayerEvent {
    override fun toString(): String {
        return "Source: ${subject.name}, playerName: $playerName, host: $host, port: $port"
    }
}
