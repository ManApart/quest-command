package traveling.scope.remove

import core.events.ThingEvent
import core.thing.Thing

data class RemoveItemEvent(override val subject: Thing, val item: Thing) : ThingEvent
