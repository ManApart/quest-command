package status

import core.events.ThingEvent
import core.thing.Thing

class ExpGainedEvent(override val subject: Thing, val stat: String, val amount: Int) : ThingEvent
