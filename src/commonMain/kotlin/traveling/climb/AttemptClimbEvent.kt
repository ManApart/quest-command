package traveling.climb

import core.events.ThingEvent
import core.thing.Thing
import traveling.direction.Direction

data class AttemptClimbEvent(override val source: Thing, val climbThing: ClimbThing, val desiredDirection: Direction, val quiet: Boolean = false) : ThingEvent
