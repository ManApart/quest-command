package status.conditions

import core.events.ThingEvent
import core.thing.Thing

data class RemoveConditionEvent(override val source: Thing, val condition: Condition) : ThingEvent
