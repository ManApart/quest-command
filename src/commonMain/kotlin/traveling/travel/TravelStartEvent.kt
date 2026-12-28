package traveling.travel

import core.events.ThingEvent
import core.thing.Thing
import traveling.location.network.LocationNode

data class TravelStartEvent(override val subject: Thing, val currentLocation: LocationNode = subject.location, val destination: LocationNode, val quiet: Boolean = false) : ThingEvent
