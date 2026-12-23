package core.ai.behavior

import core.events.Event
import quests.ConditionalEvents

data class Behavior<E : Event, P : Any>(
    val name: String,
    private val triggeredEvent: ConditionalEvents<E, P>,
) {
    suspend fun matches(event: Event, params: P) = triggeredEvent.matches(event, params)

    suspend fun execute(event: Event, params: P) = triggeredEvent.execute(event, params)
}