package inventory

import core.Player
import core.events.PlayerEvent
import core.thing.Thing

data class ViewInventoryFitEvent(override val subject: Player, val taker: Thing, val item: Thing) : PlayerEvent
