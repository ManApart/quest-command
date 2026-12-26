package status

import core.Player
import core.events.PlayerEvent

class PlayerDiedEvent(override val source: Player) : PlayerEvent
