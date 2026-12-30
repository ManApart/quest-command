package resources.quests

import quests.QuestResource
import quests.messageEvent
import quests.quest
import status.LevelUpEvent
import status.stat.AttributeStrings.STAMINA
import status.statChanged.StatMinnedEvent
import system.message.MessageEvent
import traveling.climb.ClimbCompleteEvent

class Tips : QuestResource {
    override val values = quest("Tips") {
        stage(1) {
            availableBetween(0, 1000)
            trigger(LevelUpEvent::class) {
                messageEvent("When I level up I should rest to restore my stats to their new levels.")
            }
            journal("When I level up I should rest to restore my stats to their new levels.")
        }
        stage(2) {
            availableBetween(0, 1000)
            trigger(StatMinnedEvent::class) {
                condition { e, _ -> e.stat == STAMINA }
                messageEvent("My stamina is empty. I should rest until it's recovered. I can rest by using the rest command and supplying how many hours to rest.")
            }
            journal("I can rest to restore my stamina. I can rest by using the rest command and supplying how many hours to rest.")
        }
        stage(3) {
            availableBetween(0, 1000)
            trigger(ClimbCompleteEvent::class) {
                messageEvent("Sometimes you climb up to a new location that doesn't have something obvious to climb back down. In that case use 'below' to climb down.")
            }
            journal("To climb down, use 'below'.")
        }
    }
}
