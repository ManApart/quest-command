package resources.quests

import core.GameState
import core.eventWithPlayer
import explore.map.ReadMapEvent
import quests.journal.ViewQuestListEvent
import quests.quest
import system.help.ViewHelpEvent
import system.message.MessageEvent
import system.startup.GameStartEvent
import traveling.arrive.ArriveEvent

//TODO - make resource
class Tutorial {
//    val values = quest("Tutorial") {
//        stage(10) {
//            questTrigger(GameStartEvent::class) {
//                event { _, _ ->
//                    MessageEvent(GameState.player, "To see what I can do I should type 'help commands'")
//                }
//            }
//            journal("I can remember what I can do by typing 'help commands'. I should do that now.")
//        }
//        stage(20) {
//            questTrigger(ViewHelpEvent::class) {
//                event { e, _ -> MessageEvent(e.source, "I have made progress in a quest! To see my progress I should type `journal`.") }
//            }
//            journal("To see my progress I should type `journal`.")
//        }
//        stage(30) {
//            questTrigger(ViewQuestListEvent::class) {
//                event { _, q ->
//                    MessageEvent(
//                        q.player,
//                        "I should familiarize myself with some basic commands. I'll start by typing 'map' to see where I am."
//                    )
//                }
//                journal("I should read my map.")
//            }
//        }
//        stage(40) {
//            questTrigger(ReadMapEvent::class) {
//                event { e, _ ->
//                    MessageEvent(e.source, "I should travel to the Farmer's Hut. I can do so by typing 'travel farmer's hut'.")
//                }
//            }
//            journal("I should travel to Farmer's Hut.")
//        }
//        stage(50) {
//            questTrigger(ArriveEvent::class) {
//                condition { e, q ->
//                    e.creature ==  q.player && e.destination.location.name == "Farmer's Hut"
//                }
//                event { e, _ ->
//                    eventWithPlayer(e.creature) { MessageEvent(it, "Now I should travel to the Farmer's Hut Interior.") }
//                }
//            }
//            journal("I should continue traveling to the interior of Farmer's Hut.")
//        }
//        stage(60) {
//            questTrigger(ArriveEvent::class) {
//                condition { e,  ->
//                    e.creature ==  q.player && e.destination.location.name == "Farmer's Hut Interior"
//                }
//                event { e, _ ->
//                    eventWithPlayer(e.creature) { MessageEvent(it, "I should use the 'look' command to see what surrounds me.") }
//                }
//            }
//            journal("I should look for the Apple Pie Recipe.")
//        }
//    }
}
