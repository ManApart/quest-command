package traveling.scope.remove

import core.events.ThingEvent
import core.thing.Thing

data class RemoveItemEvent(override val source: Thing, val item: Thing) : ThingEvent
