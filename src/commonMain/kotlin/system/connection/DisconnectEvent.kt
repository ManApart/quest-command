package system.connection

import core.Player
import core.events.PlayerEvent

class DisconnectEvent(override val source: Player) : PlayerEvent
