package system.connection

import core.Player
import core.events.PlayerEvent

data class ConnectEvent(override val source: Player, val playerName: String, val host: String = "localhost", val port: String = "8080") : PlayerEvent {
    override fun toString(): String {
        return "Source: ${source.name}, playerName: $playerName, host: $host, port: $port"
    }
}
