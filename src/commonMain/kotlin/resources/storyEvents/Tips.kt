package resources.storyEvents

import core.GameState
import quests.ConditionalEvents
import quests.StoryEvent
import quests.StoryEventResource
import status.LevelUpEvent
import status.stat.AttributeStrings.STAMINA
import status.statChanged.StatMinnedEvent
import system.message.MessageEvent
import traveling.climb.ClimbCompleteEvent

class Tips : StoryEventResource {
    override val values: List<StoryEvent> = listOf(
        StoryEvent("Tips", 1, "When I level up I should rest to restore my stats to their new levels.",
            ConditionalEvents(LevelUpEvent::class,
                { event, _ -> event.subject.isPlayer() },
                { event, _ -> listOf(MessageEvent(GameState.getPlayer(event.subject)!!, "When I level up I should rest to restore my stats to their new levels.")) }
            ), availableBefore = 1000, availableAfter = 0
        ),
        StoryEvent("Tips", 2, "I can rest to restore my stamina. I can rest by using the rest command and supplying how many hours to rest.",
            ConditionalEvents(StatMinnedEvent::class,
                { event, _ -> event.subject.isPlayer() && event.stat == STAMINA },
                { event, _ -> listOf(MessageEvent(GameState.getPlayer(event.subject)!!, "My stamina is empty. I should rest until it's recovered. I can rest by using the rest command and supplying how many hours to rest.")) }
            ), availableBefore = 1000, availableAfter = 0
        ),
        StoryEvent("Tips", 3, "To climb down, use 'below'.",
            ConditionalEvents(ClimbCompleteEvent::class,
                { event, _ -> event.subject.isPlayer() },
                { event, _ -> listOf(MessageEvent(GameState.getPlayer(event.subject)!!, "Sometimes you climb up to a new location that doesn't have something obvious to climb back down. In that case use 'below' to climb down.")) }
            ), availableBefore = 1000, availableAfter = 0
        ),
    )
}
