package status.statChanged

import core.events.ThingEvent
import core.thing.Thing

data class StatMinnedEvent(override val source: Thing, val stat: String) : ThingEvent
