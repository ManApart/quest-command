package core.properties.propValChanged

import core.events.ThingEvent
import core.thing.Thing

data class PropertyStatMinnedEvent(override val source: Thing, val stat: String) : ThingEvent
