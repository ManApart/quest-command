package core.properties

import core.events.ThingEvent
import core.thing.Thing

class SetPropertiesEvent(override val source: Thing, val properties: Properties) : ThingEvent
