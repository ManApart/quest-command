package status

import core.events.ThingEvent
import core.thing.Thing

data class CreatureDiedEvent(override val source: Thing) : ThingEvent
