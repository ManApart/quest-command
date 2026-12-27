package quests

import core.Player
import core.events.Event
import core.events.EventManager
import core.utility.Named

class QuestInstance(val player: Player, override val name: String, val recipe: Quest, var stage: Int = 0) : Named {
    var complete = false
    var active = false
    val completedStages: MutableSet<Int> = mutableSetOf()
    private val listenedForEvents = mutableListOf<StoryEvent>()
    private val journalEntries = mutableListOf<String>()


    fun calculateListenedForEvents() {
        listenedForEvents.clear()
        listenedForEvents.addAll(recipe.eventsToListenFor(stage, completedStages))
    }

    fun getListenedForEvents() = listenedForEvents.toList()

    suspend fun getMatchingEvent(event: Event): StoryEvent? {
        return listenedForEvents.firstOrNull { it.matches(event, this) }
    }

    fun completeQuest() {
        complete = true
        active = false
    }

    fun hasStarted(): Boolean {
        return stage != 0 || active || complete
    }

    suspend fun executeEvent(event: StoryEvent, triggeringEvent: Event) {
        journalEntries.add(event.journal)
        completedStages.add(event.stage)
        stage = event.stage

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

    fun addAllEntries(journalEntries: List<String>) {
        this.journalEntries.addAll(journalEntries)
    }

    fun getAllJournalEntries(): List<String> {
        return journalEntries.toList()
    }

    fun getLatestJournalEntry(): String {
        return journalEntries.last()
    }
}
