package resources.quests

import core.GameState
import core.eventWithPlayer
import explore.look.LookEvent
import explore.map.ReadMapEvent
import quests.QuestResource
import quests.QuestStageUpdatedEvent
import quests.journal.ViewQuestListEvent
import quests.messageEvent
import quests.quest
import system.help.ViewHelpEvent
import system.message.MessageEvent
import system.startup.GameStartEvent
import traveling.arrive.ArriveEvent
import traveling.move.MoveEvent
import use.interaction.InteractEvent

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
                messageEvent("I have made progress in a quest! To see my progress I should type `quest`.")
            }
            journal("To see my progress I should type `quest`.")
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
        stage(70)
        {
            trigger(LookEvent::class) {
                condition { e, _ -> e.subject.location.name == "Farmer's Hut Interior" }
                messageEvent("I should move to that recipe for Apple Pie by typing 'move 0,10,0'.")
            }
            journal("I should move to that recipe for Apple Pie by typing 'move 0,10,0'.")
        }
        stage(80)
        {
            trigger(MoveEvent::class) {
                condition { e, _ ->
                    if (e.subject.location.name == "Farmer's Hut Interior") {
                        val recipe = e.subject.location.getLocation().getItems("Apple Pie Recipe").firstOrNull()
                        (recipe != null && e.subject.canReach(recipe.position))
                    } else false
                }
                messageEvent("I should read the recipe for Apple Pie by typing 'read recipe'.")
            }
            journal("I should read the recipe for Apple Pie by typing 'read recipe'.")
        }
        stage(90)
        {
            trigger(InteractEvent::class) {
                condition { e, _ -> e.subject.isPlayer() && e.interactionTarget.name == "Apple Pie Recipe" }
                messageEvent("Once I'm done here I should travel to Barren Patch.")
            }
            journal("I should travel to Barren Patch.")
        }
        stage(100)
        {
            trigger(QuestStageUpdatedEvent::class) {
                condition { e, q -> e.quest == q && q.stage == 90 }
                messageEvent("Now that I've completed these tasks I feel ready to explore the world.")
            }
            journal("I now have a basic knowledge of how I can explore this world. I can always learn more by using 'help commands' or 'help look' (or another command).")
        }
    }
}
