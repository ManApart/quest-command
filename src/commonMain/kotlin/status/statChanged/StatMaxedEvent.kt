package status.statChanged

import core.events.ThingEvent
import core.thing.Thing

class StatMaxedEvent(override val subject: Thing, val stat: String) : ThingEvent
