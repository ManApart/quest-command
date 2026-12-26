package system.alias

import core.Player
import core.events.PlayerEvent

class ListAliasesEvent(override val source: Player) : PlayerEvent
