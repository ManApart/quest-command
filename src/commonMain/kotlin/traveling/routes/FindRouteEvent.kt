package traveling.routes

import core.events.ThingEvent
import core.thing.Thing
import traveling.location.network.LocationNode

data class FindRouteEvent(override val subject: Thing, val sourceLocation: LocationNode, val destination: LocationNode, val depth: Int = 5, val startImmediately: Boolean = false, val quiet: Boolean = false) :
    ThingEvent
