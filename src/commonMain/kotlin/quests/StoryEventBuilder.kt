package quests

import core.events.Event
import kotlin.reflect.KClass

class StoryEventBuilder(val stage: Int) {
    private var journal = ""
    private var completesQuest = false
    private var repeatable = false
    private var triggerBuilder: ConditionalEventsBuilder<*>? = null
    private var availableBefore: Int? = null
    private var availableAfter: Int? = null

    fun build(questName: String, previousStage: Int): StoryEvent {
        val before = availableBefore ?: previousStage
        val after = availableAfter ?: previousStage
        val trigger = triggerBuilder?.build() ?: throw IllegalArgumentException("$questName must have a trigger for stage $stage.")

        return StoryEvent(questName, stage, journal, trigger, repeatable,before, after, completesQuest)
    }

    fun <E: Event> trigger(trigger: KClass<E>, initializer: ConditionalEventsBuilder<E>.() -> Unit){
        this.triggerBuilder = ConditionalEventsBuilder(trigger).apply(initializer)
    }

    fun completesQuest() {
        completesQuest = true
    }

    fun repeatable() {
        repeatable = true
    }

    fun journal(content: String) {
        journal = content
    }

    fun availableBefore(i: Int){
        availableBefore = i
    }

    fun availableAfter(i: Int){
        availableAfter = i
    }
}
