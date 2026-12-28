package quests

import core.events.Event

data class QuestStageUpdatedEvent(val quest: QuestInstance, val stage: Int) : Event
