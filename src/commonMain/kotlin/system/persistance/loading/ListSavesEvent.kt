package system.persistance.loading

import core.Player
import core.events.PlayerEvent

class ListSavesEvent(override val source: Player) : PlayerEvent
