package resources.quests

import core.GameState
import quests.quest
import system.message.MessageEvent
import system.startup.GameStartEvent

//TODO - make resource
class Tutorial {
    val values = quest("Tutorial") {
        stage(10) {
            trigger(GameStartEvent::class) {
                event { _, _ ->
                    MessageEvent(GameState.player, "To see what I can do I should type 'help commands'")
                }
            }
            journal("I can remember what I can do by typing 'help commands'. I should do that now.")
        }
    }
}
