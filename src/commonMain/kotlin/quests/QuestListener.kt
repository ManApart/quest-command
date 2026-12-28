package quests

import core.GameState
import core.events.Event
import core.events.EventListener
import core.events.getPlayerSubject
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
            val subject = event.getPlayerSubject()
            listeners[clazz]?.toList()?.forEach { quest ->
                val storyEvent = quest.getMatchingEvent(event)
                if (storyEvent != null) {
                    val questMatchesSubject = subject == null || quest.player == subject
                    if (questMatchesSubject || storyEvent.matchesAnySubject) {
                        removeListeners(quest)
                        quest.executeEvent(storyEvent, event)
                        if (!quest.complete) {
                            addListeners(quest)
                        }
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
        GameState.players.values.flatMap { it.getRawQuests() }.forEach { addListeners(it) }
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
