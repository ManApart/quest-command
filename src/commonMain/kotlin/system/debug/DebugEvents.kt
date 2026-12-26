package system.debug

import core.events.ThingEvent
import core.thing.Thing
import status.stat.StatKind

class DebugListEvent(override val subject: Thing) : ThingEvent

class DebugOptionsEvent(override val subject: Thing) : ThingEvent

data class DebugStatEvent(override val subject: Thing, val statKind: StatKind, val statName: String, val level: Int) : ThingEvent

data class DebugTagEvent(override val subject: Thing, val tag: String, val isAddingTag: Boolean) : ThingEvent

data class DebugToggleEvent(override val subject: Thing, val debugTypes: List<DebugType>, val toggledOn: Boolean) : ThingEvent

class DebugWeatherEvent(override val subject: Thing, val weather: String) : ThingEvent
