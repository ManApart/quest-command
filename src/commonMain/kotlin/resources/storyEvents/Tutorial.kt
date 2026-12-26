package resources.storyEvents

import core.GameState
import core.eventWithPlayer
import explore.look.LookEvent
import explore.map.ReadMapEvent
import quests.*
import quests.journal.ViewQuestListEvent
import system.help.ViewHelpEvent
import system.message.MessageEvent
import system.startup.GameStartEvent
import traveling.arrive.ArriveEvent
import traveling.move.MoveEvent
import use.interaction.InteractEvent

class Tutorial : StoryEventResource {
    override val values: List<StoryEvent> = listOf(
        StoryEvent(
            "Tutorial", 10, "I can remember what I can do by typing 'help commands'. I should do that now.",
            ConditionalEvents(
                GameStartEvent::class,
                createEvents = { _, _ -> listOfNotNull(MessageEvent(GameState.player, "To see what I can do I should type 'help commands'")) }
            )
        ),
    )
}
