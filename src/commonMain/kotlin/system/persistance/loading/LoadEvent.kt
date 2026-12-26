package system.persistance.loading

import core.Player
import core.events.PlayerEvent

class LoadEvent(override val source: Player, val saveName: String) : PlayerEvent
