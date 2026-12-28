package resources.quests

import core.GameState
import core.eventWithPlayer
import explore.map.ReadMapEvent
import quests.QuestResource
import quests.journal.ViewQuestListEvent
import quests.messageEvent
import quests.quest
import system.help.ViewHelpEvent
import system.message.MessageEvent
import system.startup.GameStartEvent
import traveling.arrive.ArriveEvent

class Tutorial : QuestResource {
    override val values = quest("Tutorial") {
        stage(10) {
            trigger(GameStartEvent::class) {
                event { _, _ ->
                    MessageEvent(GameState.player, "To see what I can do I should type 'help commands'")
                }
            }
            journal("I can remember what I can do by typing 'help commands'. I should do that now.")
        }
        stage(20) {
            trigger(ViewHelpEvent::class) {
                messageEvent("I have made progress in a quest! To see my progress I should type `journal`.")
            }
            journal("To see my progress I should type `journal`.")
        }
        stage(30) {
            trigger(ViewQuestListEvent::class) {
                messageEvent("I should familiarize myself with some basic commands. I'll start by typing 'map' to see where I am.")
                journal("I should read my map.")
            }
        }
        stage(40) {
            trigger(ReadMapEvent::class) {
                messageEvent("I should travel to the Farmer's Hut. I can do so by typing 'travel farmer's hut'.")
            }
            journal("I should travel to Farmer's Hut.")
        }
        stage(50) {
            trigger(ArriveEvent::class) {
                condition { e, _ -> e.destination.location.name == "Farmer's Hut" }
                messageEvent("Now I should travel to the Farmer's Hut Interior.")
            }
            journal("I should continue traveling to the interior of Farmer's Hut.")
        }
        stage(60)
        {
            trigger(ArriveEvent::class) {
                condition { e, _ -> e.destination.location.name == "Farmer's Hut Interior" }
                messageEvent("I should use the 'look' command to see what surrounds me.")
            }
            journal("I should look for the Apple Pie Recipe.")
        }
    }
}
