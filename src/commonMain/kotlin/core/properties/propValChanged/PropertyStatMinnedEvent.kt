package core.properties.propValChanged

import core.events.ThingEvent
import core.thing.Thing

data class PropertyStatMinnedEvent(override val subject: Thing, val stat: String) : ThingEvent
