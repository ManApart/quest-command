package inventory

import core.Player
import core.events.PlayerEvent
import core.thing.Thing

data class ViewInventoryFitEvent(override val source: Player, val taker: Thing, val item: Thing) : PlayerEvent
