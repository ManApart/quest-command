package quests

import core.GameState
import core.events.Event
import core.events.EventListener
import core.events.PlayerEvent
import core.events.ThingEvent
import kotlin.reflect.KClass

class QuestListener : EventListener<Event>() {
    private val listeners = mutableMapOf<KClass<*>, MutableList<QuestInstance>>()

    fun getListeners() = listeners
    override fun getPriorityRank() = 100

    override suspend fun complete(event: Event) {
        if (listeners.isEmpty()) {
            buildListeners()
        }
        val clazz = event::class
        if (listeners.containsKey(clazz)) {
            val source = when (event) {
                is PlayerEvent -> event.source
                is ThingEvent -> GameState.getPlayer(event.source)
                else -> null
            }
            val quests = listeners[clazz]?.toList()?.let { qs -> if (source == null) qs else qs.filter { it.player == source } }
            quests?.forEach { quest ->
                val storyEvent = quest.getMatchingEvent(event)
                if (storyEvent != null) {
                    removeListeners(quest)
                    quest.executeEvent(storyEvent, event)
                    if (!quest.complete) {
                        addListeners(quest)
                    }
                }
            }
        }
    }

    override fun reset() {
        listeners.clear()
        buildListeners()
    }

    private fun removeListeners(quest: QuestInstance) {
        quest.getListenedForEvents().forEach { event ->
            val clazz = event.triggeredEvent.triggerEvent
            listeners[clazz]?.remove(quest)
            if (listeners[clazz]?.isEmpty() == true) {
                listeners.remove(clazz)
            }
        }
    }

    private fun buildListeners() {
        GameState.players.values.flatMap { it.getQuests() }.forEach { addListeners(it) }
    }

    private fun addListeners(quest: QuestInstance) {
        quest.getListenedForEvents().forEach { event ->
            val clazz = event.triggeredEvent.triggerEvent
            if (!listeners.containsKey(clazz)) {
                listeners[clazz] = mutableListOf()
            }
            listeners[clazz]?.add(quest)
        }
    }
}