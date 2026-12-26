package inventory.pickupItem

import core.events.ThingEvent
import core.thing.Thing

data class ItemPickedUpEvent(override val subject: Thing, val item: Thing, val silent: Boolean = false) : ThingEvent
