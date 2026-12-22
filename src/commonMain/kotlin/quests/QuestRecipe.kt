package quests

import core.utility.Named

//TODO - builder should initialize the quest
// Validator should prevent multiple story events at the same stage
class QuestRecipe(override val name: String, val storyEvents: Map<Int, StoryEvent>) : Named {

    fun eventsToListenFor(atStage: Int, completed: Set<Int>): List<StoryEvent> {
        return storyEvents.values.filter { it.canBeListenedFor(atStage, completed) }
    }
}