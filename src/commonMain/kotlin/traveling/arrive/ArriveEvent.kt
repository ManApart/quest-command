package traveling.arrive

import core.events.ThingEvent
import core.thing.Thing
import traveling.location.location.LocationPoint

data class ArriveEvent(override val source: Thing, val origin: LocationPoint = LocationPoint(source.location), val destination: LocationPoint, val method: String, val quiet: Boolean = false, val silent: Boolean = false) :
    ThingEvent
