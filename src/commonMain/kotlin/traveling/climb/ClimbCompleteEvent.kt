package traveling.climb

import core.events.ThingEvent
import core.thing.Thing
import traveling.location.location.LocationPoint

class ClimbCompleteEvent(override val subject: Thing, val climbThing: ClimbThing, val origin: LocationPoint, val destination: LocationPoint) : ThingEvent
