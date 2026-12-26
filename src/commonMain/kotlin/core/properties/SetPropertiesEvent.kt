package core.properties

import core.events.ThingEvent
import core.thing.Thing

class SetPropertiesEvent(override val subject: Thing, val properties: Properties) : ThingEvent
