package quests.journal

import core.events.ThingEvent
import core.thing.Thing

class ViewQuestListEvent(override val source: Thing, val justActive: Boolean = false) : ThingEvent
