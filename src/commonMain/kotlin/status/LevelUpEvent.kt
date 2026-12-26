package status

import core.events.ThingEvent
import core.thing.Thing
import status.stat.LeveledStat

class LevelUpEvent(override val source: Thing, val leveledStat: LeveledStat, val level: Int) : ThingEvent
