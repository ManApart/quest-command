package magic

import core.events.ThingEvent
import core.thing.Thing

class ViewWordHelpEvent(override val source: Thing, val word: String? = null, val groups: Boolean = false) : ThingEvent
