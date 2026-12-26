package quests.journal

import core.events.ThingEvent
import core.thing.Thing
import quests.Quest

class ViewQuestJournalEvent(override val subject: Thing, val quest: Quest) : ThingEvent
