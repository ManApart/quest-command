package status.statChanged

import core.events.ThingEvent
import core.thing.Thing

class StatBoostEvent(override val subject: Thing, val boostSource: String, val type: String, val amount: Int) : ThingEvent
