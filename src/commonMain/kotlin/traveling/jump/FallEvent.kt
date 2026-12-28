package traveling.jump

import core.events.ThingEvent
import core.thing.Thing
import traveling.location.network.LocationNode

class FallEvent(override val subject: Thing, val destination: LocationNode, val fallHeight: Int = 0, val reason: String? = null) : ThingEvent
