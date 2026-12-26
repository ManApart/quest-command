package traveling.travel

import core.events.ThingEvent
import core.thing.Thing
import traveling.location.network.LocationNode

data class TravelStartEvent(override val source: Thing, val currentLocation: LocationNode = source.location, val destination: LocationNode, val quiet: Boolean = false) : ThingEvent
