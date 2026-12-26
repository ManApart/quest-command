package quests

import core.utility.Named

class Quest(override val name: String, val storyEvents: Map<Int, StoryEvent>) : Named {

    fun eventsToListenFor(atStage: Int, completed: Set<Int>): List<StoryEvent> {
        return storyEvents.values.filter { it.canBeListenedFor(atStage, completed) }
    }
}
