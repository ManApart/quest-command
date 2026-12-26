package system.message

import core.events.ThingEvent
import core.thing.Thing

class DisplayMessageEvent(override val source: Thing, val message: String) : ThingEvent
