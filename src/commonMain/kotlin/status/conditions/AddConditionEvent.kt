package status.conditions

import core.events.ThingEvent
import core.thing.Thing

data class AddConditionEvent(override val source: Thing, val condition: Condition, val silent: Boolean = false) : ThingEvent
