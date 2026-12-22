package quests

import core.events.Event

data class StoryEvent(
    val questName: String,
    val stage: Int,
    val journal: String,
    val triggeredEvent: ConditionalEvents<*>,
    private val repeatable: Boolean = false,
    private var availableAfter: Int = -1,
    private var availableBefore: Int = -1,
    val completesQuest: Boolean = false

) {

    suspend fun matches(event: Event): Boolean {
        return triggeredEvent.matches(event)
    }

    fun canBeListenedFor(stage: Int, completed: Set<Int>): Boolean {
        return (!completed.contains(stage) || repeatable) && availableAfter <= stage && stage <= availableBefore
    }

    fun setDefaultAvailability(previousStage: Int) {
        if (availableBefore == -1) {
            availableBefore = previousStage
        }
        if (availableAfter == -1) {
            availableAfter = previousStage
        }
    }

    suspend fun execute(triggeringEvent: Event) {
        if (triggeringEvent::class == triggeredEvent.triggerEvent) {
            triggeredEvent.execute(triggeringEvent)
        } else {
            println("${questName}'s event at stage $stage matched but had the wrong event type (${triggeringEvent::class.simpleName}. This should not happen!")
        }
    }

}