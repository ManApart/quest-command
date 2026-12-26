package system.alias

import core.Player
import core.events.PlayerEvent

class DeleteAliasEvent(override val source: Player, val alias: String) : PlayerEvent
