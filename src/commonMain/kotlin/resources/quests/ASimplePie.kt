package resources.quests

import inventory.pickupItem.ItemPickedUpEvent
import inventory.pickupItem.TakeItemEvent
import inventory.putItem.TransferItemEvent
import quests.QuestResource
import quests.messageEvent
import quests.quest
import system.message.MessageEvent
import traveling.arrive.ArriveEvent
import use.interaction.InteractEvent

class ASimplePie : QuestResource {
    override val values = quest("A Simple Pie") {
        stage(10) {
            trigger(InteractEvent::class) {
                condition { e, _ -> e.interactionTarget.name == "Apple Pie Recipe" }
                messageEvent("This pie sounds pretty simple to make. I should start by getting an Apple.")
            }
            journal("I should pick up an Apple, which I could get by traveling to the Apple Tree.")
        }
        stage(20) {
            trigger(TakeItemEvent::class) {
                condition { e, _ -> e.item.name == "Apple" }
                messageEvent("I should slice the apple by using my dagger or something sharp on it.")
            }
            journal("I should slice the apple by using my dagger or something sharp on it.")
        }
        stage(30) {
            trigger(ItemPickedUpEvent::class) {
                condition { e, _ ->
                    e.item.name == "Apple" && e.item.properties.tags.has("Sliced")
                }
                messageEvent("Next I should use my dagger on the wheat in the Open Field to get some wheat.")
            }
            journal("I should use my dagger on the wheat in the Open Field to get some wheat.")
        }
        stage(40) {
            trigger(TakeItemEvent::class) {
                condition { e, _ -> e.item.name == "Wheat Bundle" }
                messageEvent("I should place this wheat in the chute at the top of the windmill.")
            }
            journal("I should place this wheat in the chute at the top of the windmill.")
        }
        stage(50) {
            trigger(TransferItemEvent::class) {
                condition { e, _ -> e.item.name == "Wheat Bundle" && e.destination.name == "Grain Chute" }
                messageEvent("I can now pickup flour from the grain bin on the first floor.")
            }
            journal("I can now pickup flour from the grain bin on the first floor.")
        }
        stage(60) {
            trigger(TakeItemEvent::class) {
                condition { e, _ -> e.item.name == "Wheat Flour" }
                messageEvent("To make dough I'll need some water, which I can get from a well.")
            }
            journal("I should travel to farmer's hut and use a bucket on the well to get water.")
        }
        stage(70) {
            trigger(TakeItemEvent::class) {
                condition { e, _ -> e.item.name == "Bucket of Water" }
                messageEvent("Now that I have water, I should use it on some flour.")
            }
            journal("Now that I have water, I should use it on some flour.")
        }
        stage(80) {
            trigger(TakeItemEvent::class) {
                condition { e, _ -> e.item.name == "Dough" }
                messageEvent("I should combine the sliced apple, dough, and a pie tin on the range in the Farmer's Hut Interior.")
            }
            journal("Now that I have dough, I should combine the ingredients on the range in the Farmer's Hut Interior.")
        }
        stage(90) {
            trigger(ArriveEvent::class) {
                condition { e, _ -> e.destination.location.name == "Farmer's Hut Interior" }
                messageEvent("I should take the pie tin, light the range, and then type 'craft apple pie`.")
            }
            journal("I should take the pie tin, light the range, and then type 'craft apple pie`.")
        }
        stage(100) {
            availableAfter(10)
            trigger(TakeItemEvent::class) {
                condition { e, _ -> e.item.name == "Apple Pie" }
                messageEvent("I've baked an an Apple Pie! That was easier than expected!")
            }
            completesQuest()
            journal("I've baked an an Apple Pie! That was easier than expected!")
        }
    }
}
