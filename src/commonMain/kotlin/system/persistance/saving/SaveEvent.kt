package system.persistance.saving

import core.Player
import core.events.PlayerEvent

class SaveEvent(override val source: Player, val silent: Boolean = false) : PlayerEvent
