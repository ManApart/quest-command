package inventory.dropItem

import core.events.ThingEvent
import core.thing.Thing

data class ItemDroppedEvent(override val source: Thing, val item: Thing, val silent: Boolean = false) : ThingEvent
