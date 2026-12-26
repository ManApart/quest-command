package traveling.jump

import core.events.ThingEvent
import core.thing.Thing
import traveling.location.network.LocationNode

class FallEvent(override val source: Thing, val destination: LocationNode, val fallHeight: Int = 0, val reason: String? = null) : ThingEvent
