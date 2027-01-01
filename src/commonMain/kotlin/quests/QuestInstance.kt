package quests

import core.Player
import core.events.Event
import core.events.EventManager
import core.utility.Named

class QuestInstance(val player: Player, override val name: String, val recipe: Quest, var stage: Int = 0) : Named {
    var complete = false
    var active = false
    val completedStages: MutableSet<Int> = mutableSetOf()
    private val listenedForEvents = mutableListOf<QuestStage>()

    fun calculateListenedForEvents() {
        listenedForEvents.clear()
        listenedForEvents.addAll(recipe.stagesToListenFor(stage, completedStages))
    }

    fun getListenedForEvents() = listenedForEvents.toList()

    suspend fun getMatchingEvent(event: Event): QuestStage? {
        return listenedForEvents.firstOrNull { it.matches(event, this) }
    }

    fun completeQuest() {
        complete = true
        active = false
    }

    fun hasStarted(): Boolean {
        return stage != 0 || active || complete
    }

    suspend fun executeEvent(event: QuestStage, triggeringEvent: Event) {
        player.journal.addQuestEntry(name, event.id, event.journal(this))
        completedStages.add(event.id)
        stage = event.id

        if (!complete) {
            active = true
        }

        event.execute(triggeringEvent, this)
        EventManager.postEvent(QuestStageUpdatedEvent(this, stage))
        calculateListenedForEvents()
        if (event.completesQuest || listenedForEvents.isEmpty()) {
            EventManager.postEvent(CompleteQuestEvent(this))
        }
    }

    fun getAllJournalEntries(): List<String>{
        return player.journal.getQuestEntries()[name]?.map { it.content } ?: emptyList()
    }

    fun getLatestJournalEntry(): String {
        return player.journal.getQuestEntries()[name]?.maxByOrNull { it.stage }?.content ?: ""
    }
}
