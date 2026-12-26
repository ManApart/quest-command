package inventory

import core.Player
import core.events.PlayerEvent
import core.thing.Thing

data class ViewInventoryEvent(override val source: Player, val target: Thing) : PlayerEvent
