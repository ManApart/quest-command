package traveling.arrive

import core.events.ThingEvent
import core.thing.Thing
import traveling.location.location.LocationPoint

data class ArriveEvent(override val subject: Thing, val origin: LocationPoint = LocationPoint(subject.location), val destination: LocationPoint, val method: String, val quiet: Boolean = false, val silent: Boolean = false) :
    ThingEvent
