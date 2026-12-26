package time

import core.events.ThingEvent
import core.thing.Thing

class ViewTimeEvent(override val source: Thing) : ThingEvent
