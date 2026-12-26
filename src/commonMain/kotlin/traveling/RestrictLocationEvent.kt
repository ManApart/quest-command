package traveling

import core.events.ThingEvent
import core.thing.Thing
import traveling.location.network.LocationNode

class RestrictLocationEvent(override val subject: Thing, val sourceLocation: LocationNode, val destination: LocationNode, val makeRestricted: Boolean = true, val silent: Boolean = false) : ThingEvent
