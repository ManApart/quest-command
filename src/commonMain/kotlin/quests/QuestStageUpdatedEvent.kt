package quests

import core.events.ThingEvent
import core.thing.Thing

data class QuestStageUpdatedEvent(override val subject: Thing, val quest: Quest, val stage: Int) : ThingEvent
