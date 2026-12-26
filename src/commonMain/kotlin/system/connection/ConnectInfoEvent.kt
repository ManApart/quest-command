package system.connection

import core.Player
import core.events.PlayerEvent

class ConnectInfoEvent(override val source: Player) : PlayerEvent
