package status.statChanged

import core.events.ThingEvent
import core.thing.Thing

class StatMaxedEvent(override val source: Thing, val stat: String) : ThingEvent
