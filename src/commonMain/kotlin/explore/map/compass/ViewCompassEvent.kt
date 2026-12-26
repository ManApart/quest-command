package explore.map.compass

import core.Player
import core.events.PlayerEvent

class ViewCompassEvent(override val subject: Player, val depth: Int = 100) : PlayerEvent
