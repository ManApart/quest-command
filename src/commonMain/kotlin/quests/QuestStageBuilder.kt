package quests

import core.events.Event
import kotlin.reflect.KClass

class QuestStageBuilder(val id: Int) {
    private var journal: (QuestInstance) -> String = { "" }
    private var completesQuest = false
    private var repeatable = false
    private var triggerBuilder: ConditionalEventsBuilder<*, QuestInstance>? = null
    private var availableBefore: Int? = null
    private var availableAfter: Int? = null
    private var anySubject: Boolean? = null

    fun build(questName: String, previousStage: Int, anySubjectDefault: Boolean = false): QuestStage {
        val before = availableBefore ?: previousStage
        val after = availableAfter ?: previousStage
        val trigger = triggerBuilder?.build() ?: throw IllegalArgumentException("$questName must have a trigger for stage $id.")

        return QuestStage(questName, id, journal, trigger, repeatable, after, before, completesQuest, anySubject ?: anySubjectDefault)
    }

    fun <E : Event> trigger(trigger: KClass<E>, initializer: ConditionalEventsBuilder<E, QuestInstance>.() -> Unit) {
        this.triggerBuilder = ConditionalEventsBuilder<E, QuestInstance>(trigger).apply(initializer)
    }

    fun completesQuest() {
        completesQuest = true
    }

    fun repeatable() {
        repeatable = true
    }

    /**
     * Set this stage to match an event regardless of the event's subject.
     */
    fun anySubject() {
        anySubject = true
    }

    /**
     * Set this stage to only match an event whose subject is the player who owns the parent quest. (The default unless changed at the quest level)
     */
    fun specificSubject() {
        anySubject = false
    }

    fun journal(content: String) {
        journal = { content }
    }

    fun journal(content: (QuestInstance) -> String) {
        journal = content
    }

    fun availableBefore(i: Int) {
        availableBefore = i
    }

    fun availableAfter(i: Int) {
        availableAfter = i
    }

    fun availableBetween(after: Int, before: Int) {
        availableAfter = after
        availableBefore = before
    }
}
