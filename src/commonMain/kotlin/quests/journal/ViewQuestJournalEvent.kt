package quests.journal

import core.events.ThingEvent
import core.thing.Thing
import quests.Quest

class ViewQuestJournalEvent(override val source: Thing, val quest: Quest) : ThingEvent
