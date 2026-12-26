package status

import core.Player
import core.events.PlayerEvent

class PlayerDiedEvent(override val subject: Player) : PlayerEvent
