package status.statChanged

import core.events.ThingEvent
import core.thing.Thing

class StatBoostEvent(override val source: Thing, val boostSource: String, val type: String, val amount: Int) : ThingEvent
