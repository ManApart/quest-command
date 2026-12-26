package traveling.routes

import core.events.ThingEvent
import core.thing.Thing

class ViewRouteEvent(override val subject: Thing) : ThingEvent
