package quests

import core.events.Event
import core.thing.Thing

data class QuestStageUpdatedEvent(val quest: QuestInstance, val stage: Int) : Event