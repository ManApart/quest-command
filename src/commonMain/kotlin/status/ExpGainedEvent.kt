package status

import core.events.ThingEvent
import core.thing.Thing

class ExpGainedEvent(override val source: Thing, val stat: String, val amount: Int) : ThingEvent
