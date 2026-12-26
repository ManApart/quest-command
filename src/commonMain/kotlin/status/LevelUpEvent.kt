package status

import core.events.ThingEvent
import core.thing.Thing
import status.stat.LeveledStat

class LevelUpEvent(override val subject: Thing, val leveledStat: LeveledStat, val level: Int) : ThingEvent
