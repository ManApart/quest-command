package quests

import core.events.ThingEvent
import core.thing.Thing

data class QuestStageUpdatedEvent(override val source: Thing, val quest: Quest, val stage: Int) : ThingEvent
