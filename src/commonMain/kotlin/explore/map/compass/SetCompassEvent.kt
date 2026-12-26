package explore.map.compass

import core.Player
import core.events.PlayerEvent

class SetCompassEvent(override val source: Player, val locationName: String, val depth: Int) : PlayerEvent
