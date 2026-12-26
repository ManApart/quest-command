package resources.quests

import quests.QuestResource
import quests.quest
import status.LevelUpEvent
import status.statChanged.StatMinnedEvent
import system.message.MessageEvent
import traveling.climb.ClimbCompleteEvent

class Tips : QuestResource {
    override val values = quest("Tips") {
        stage(1) {
            availableBetween(0, 1000)
            trigger(LevelUpEvent::class) {
                condition { e, q -> e.subject == q.player }
                event { _, q -> MessageEvent(q.player, "When I level up I should rest to restore my stats to their new levels.") }
            }
            journal("When I level up I should rest to restore my stats to their new levels.")
        }
        stage(2) {
            availableBetween(0, 1000)
            trigger(StatMinnedEvent::class) {
                condition { e, q -> e.subject == q.player.thing }
                event { _, q -> MessageEvent(q.player, "My stamina is empty. I should rest until it's recovered. I can rest by using the rest command and supplying how many hours to rest.") }
            }
            journal("I can rest to restore my stamina. I can rest by using the rest command and supplying how many hours to rest.")
        }
        stage(3) {
            availableBetween(0, 1000)
            trigger(ClimbCompleteEvent::class) {
                condition { e, q -> e.subject == q.player.thing }
                event { _, q -> MessageEvent(q.player, "Sometimes you climb up to a new location that doesn't have something obvious to climb back down. In that case use 'below' to climb down.") }
            }
            journal("To climb down, use 'below'.")
        }
    }
}
