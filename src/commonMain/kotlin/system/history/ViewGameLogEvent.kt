package system.history

import core.Player
import core.events.PlayerEvent

class ViewGameLogEvent(override val source: Player, val numberOfLinesToShow: Int = 10, val viewResponses: Boolean = false) : PlayerEvent
