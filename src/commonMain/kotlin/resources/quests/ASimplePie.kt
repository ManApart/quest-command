package resources.quests

import quests.QuestResource
import quests.quest
import system.message.MessageEvent
import use.interaction.InteractEvent

class ASimplePie : QuestResource {
    override val values = quest("A Simple Pie") {
        stage(10) {
            trigger(InteractEvent::class) {
                condition { e, q -> e.creature == q.player && e.interactionTarget.name == "Apple Pie Recipe" }
                event { _, q -> MessageEvent(q.player, "This pie sounds pretty simple to make. I should start by getting an Apple.") }
            }
            journal("I should pick up an Apple, which I could get by traveling to the Apple Tree.")
        }
    }
}
