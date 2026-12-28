package quests

import core.events.Event

data class StoryEvent(
    val questName: String,
    val stage: Int,
    //TODO - make this a function that takes the quest instance
    val journal: String,
    val triggeredEvent: ConditionalEvents<*, QuestInstance>,
    private val repeatable: Boolean = false,
    private val availableAfter: Int = -1,
    private val availableBefore: Int = -1,
    val completesQuest: Boolean = false,
    val matchesAnySubject: Boolean = false,
) {

    suspend fun matches(event: Event, quest: QuestInstance): Boolean {
        return triggeredEvent.matches(event, quest)
    }

    fun canBeListenedFor(stage: Int, completed: Set<Int>): Boolean {
        return (!completed.contains(stage) || repeatable) && availableAfter <= stage && stage <= availableBefore
    }

    suspend fun execute(triggeringEvent: Event, quest: QuestInstance) {
        if (triggeringEvent::class == triggeredEvent.triggerEvent) {
            triggeredEvent.execute(triggeringEvent, quest)
        } else {
            println("${questName}'s event at stage $stage matched but had the wrong event type (${triggeringEvent::class.simpleName}. This should not happen!")
        }
    }
}
