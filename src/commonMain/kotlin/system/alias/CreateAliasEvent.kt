package system.alias

import core.Player
import core.events.PlayerEvent

class CreateAliasEvent(override val source: Player, val alias: String, val command: String) : PlayerEvent
