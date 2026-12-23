package core.ai.behavior

import core.events.Event
import quests.ConditionalEventsBuilder
import kotlin.reflect.KClass

class BehaviorsBuilder<P : Any> {
    internal val children = mutableMapOf<String, ConditionalEventsBuilder<*, P>>()

    fun build() = children.build()

    fun behavior(name: String, item: ConditionalEventsBuilder<*, P>) {
        children[name] = item
    }

    fun <E : Event> behavior(name: String, trigger: KClass<E>, initializer: ConditionalEventsBuilder<E, P>.() -> Unit) {
        children[name] = ConditionalEventsBuilder<E, P>(trigger).apply(initializer)
    }
}

fun <P : Any> behaviors(initializer: BehaviorsBuilder<P>.() -> Unit): List<Behavior<*, P>> {
    return BehaviorsBuilder<P>().apply(initializer).children.build()
}

fun <P : Any>  Map<String, ConditionalEventsBuilder<*, P>>.build(): List<Behavior<*, P>> {
    return map { (name, builder) ->
        try {
            Behavior(name, builder.build())
        } catch (e: Exception) {
            println("Failed to build ${name}: ${e.message ?: e.cause ?: e.toString()}")
            throw e
        }
    }
}
