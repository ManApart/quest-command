package explore.listen

import core.events.ThingEvent
import core.thing.Thing

class ListenEvent(override val subject: Thing) : ThingEvent
