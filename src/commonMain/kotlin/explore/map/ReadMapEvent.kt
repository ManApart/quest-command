package explore.map

import core.Player
import core.events.PlayerEvent
import traveling.location.network.LocationNode

class ReadMapEvent(override val subject: Player, val thing: LocationNode, val depth: Int = 1, val visualize: Boolean = false) : PlayerEvent
