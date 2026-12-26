package system.debug

import core.events.ThingEvent
import core.thing.Thing
import status.stat.StatKind

class DebugListEvent(override val source: Thing) : ThingEvent

class DebugOptionsEvent(override val source: Thing) : ThingEvent

data class DebugStatEvent(override val source: Thing, val statKind: StatKind, val statName: String, val level: Int) : ThingEvent

data class DebugTagEvent(override val source: Thing, val tag: String, val isAddingTag: Boolean) : ThingEvent

data class DebugToggleEvent(override val source: Thing, val debugTypes: List<DebugType>, val toggledOn: Boolean) : ThingEvent

class DebugWeatherEvent(override val source: Thing, val weather: String) : ThingEvent
