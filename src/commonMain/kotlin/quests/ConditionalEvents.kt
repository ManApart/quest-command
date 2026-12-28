package quests

import core.events.Event
import core.events.EventManager
import kotlin.reflect.KClass

data class ConditionalEvents<E : Event, P : Any>(
    val triggerEvent: KClass<E>,
    private val condition: suspend (E, P) -> Boolean = { _, _ -> true },
    private val createEvents: suspend (E, P) -> List<Event> = { _, _ -> listOf() },
) {
    suspend fun matches(event: Event, params: P): Boolean {
        @Suppress("UNCHECKED_CAST")
        return event::class == triggerEvent && condition(event as E, params)
    }

    suspend fun execute(event: Event, params: P) {
        @Suppress("UNCHECKED_CAST")
        createEvents(event as E, params).forEach { EventManager.postEvent(it) }
    }
}