package system.message

import core.events.ThingEvent
import core.thing.Thing

class DisplayMessageEvent(override val subject: Thing, val message: String) : ThingEvent
