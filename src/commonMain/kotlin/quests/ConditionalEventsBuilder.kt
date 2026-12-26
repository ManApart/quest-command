package quests

import core.events.Event
import core.utility.MapBuilder
import kotlin.reflect.KClass

class ConditionalEventsBuilder<E : Event, P: Any>(private val trigger: KClass<E>) {
    private var condition: (E, P) -> Boolean = { _, _ -> true }
    private var createEvents: suspend (E, P) -> List<Event> = { _, _ -> listOf() }

    fun build(): ConditionalEvents<E,P> {
        return ConditionalEvents(trigger, condition, createEvents)
    }

    fun condition(cond: (E, P) -> Boolean) {
        this.condition = cond
    }

    fun events(createEvents: suspend (E, P) -> List<Event>) {
        this.createEvents = createEvents
    }

    fun event(createEvent: suspend (E, P) -> Event?) {
        this.createEvents = { e, params ->
            val raw = createEvent(e, params)
            if (raw == null){
                println("Conditional event was unable to create an event. This should not happen! $params $e")
            }
            listOfNotNull(raw)
        }
    }
}

fun <E : Event, P: Any> condition(trigger: KClass<E>, initializer: ConditionalEventsBuilder<E, P>.() -> Unit): ConditionalEvents<*, P> {
    return ConditionalEventsBuilder<E,P>(trigger).apply(initializer).build()
}
