package quests

import core.events.Event

data class StoryEvent(
    val questName: String,
    val stage: Int,
    val journal: String,
    val triggeredEvent: ConditionalEvents<*, Quest>,
    private val repeatable: Boolean = false,
    private var availableAfter: Int = -1,
    private var availableBefore: Int = -1,
    val completesQuest: Boolean = false

) {
    var completed = false

    suspend fun matches(event: Event, quest: Quest): Boolean {
        return triggeredEvent.matches(event, quest)
    }

    fun canBeListenedFor(stage: Int): Boolean {
        return (!completed || repeatable) && availableAfter <= stage && stage <= availableBefore
    }

    fun setDefaultAvailability(previousStage: Int) {
        if (availableBefore == -1) {
            availableBefore = previousStage
        }
        if (availableAfter == -1) {
            availableAfter = previousStage
        }
    }

    suspend fun execute(triggeringEvent: Event, quest: Quest) {
        if (triggeringEvent::class == triggeredEvent.triggerEvent) {
            triggeredEvent.execute(triggeringEvent, quest)
        } else {
            println("${questName}'s event at stage $stage matched but had the wrong event type (${triggeringEvent::class.simpleName}. This should not happen!")
        }
    }

}
