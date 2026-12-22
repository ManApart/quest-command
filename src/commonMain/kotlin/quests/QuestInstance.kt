package quests

import core.Player
import core.events.Event
import core.events.EventManager

class QuestInstance(val player: Player, val recipe: QuestRecipe, var stage: Int = 0) {
    var complete = false
    var active = false
    val completedStages: MutableSet<Int> = mutableSetOf()
    private val listenedForEvents = mutableListOf<StoryEvent>()

    fun calculateListenedForEvents() {
        listenedForEvents.clear()
        listenedForEvents.addAll(recipe.eventsToListenFor(stage, completedStages))
    }

    fun getListenedForEvents() = listenedForEvents.toList()

    suspend fun getMatchingEvent(event: Event): StoryEvent? {
        return listenedForEvents.firstOrNull { it.matches(event) }
    }

    fun completeQuest() {
        complete = true
        active = false
    }

    fun hasStarted(): Boolean {
        return stage != 0 || active || complete
    }

    suspend fun executeEvent(event: StoryEvent, triggeringEvent: Event) {
        event.execute(triggeringEvent)
        completedStages.add(event.stage)

        if (!complete) {
            active = true
        }

        EventManager.postEvent(QuestStageUpdatedEvent(this, stage))
        calculateListenedForEvents()
        if (event.completesQuest || listenedForEvents.isEmpty()) {
            EventManager.postEvent(CompleteQuestEvent(this))
        }
    }
}