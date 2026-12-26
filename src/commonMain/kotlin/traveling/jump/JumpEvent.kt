package traveling.jump

import core.events.ThingEvent
import core.thing.Thing
import traveling.location.network.LocationNode

class JumpEvent(override val subject: Thing, val sourceLocation: LocationNode = subject.location, val destination: LocationNode, val fallDistance: Int? = null) : ThingEvent
