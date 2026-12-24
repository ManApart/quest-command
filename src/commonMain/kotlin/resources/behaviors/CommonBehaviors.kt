package resources.behaviors

import core.ai.behavior.BehaviorStrings.ASH_AMOUNT
import core.ai.behavior.BehaviorStrings.CHOP_ITEMS
import core.ai.behavior.BehaviorThingResource
import core.ai.behavior.behaviors
import core.commands.commandEvent.CommandEvent
import core.eventWithPlayer
import core.properties.ParameterStrings
import core.properties.ParameterStrings.ITEM_NAME
import core.properties.ValueStrings.COUNT
import core.properties.propValChanged.PropertyStatMinnedEvent
import core.thing.Thing
import core.thing.activator.ActivatorManager
import core.thing.item.ItemManager
import core.utility.parseLocation
import crafting.DiscoverRecipeEvent
import crafting.RecipeManager
import inventory.pickupItem.ItemPickedUpEvent
import status.conditions.RemoveConditionEvent
import status.rest.RestEvent
import status.statChanged.StatChangeEvent
import system.message.MessageEvent
import traveling.RestrictLocationEvent
import traveling.scope.remove.RemoveItemEvent
import traveling.scope.remove.RemoveScopeEvent
import traveling.scope.spawn.SpawnActivatorEvent
import traveling.scope.spawn.SpawnItemEvent
import use.UseEvent
import use.eat.EatFoodEvent
import use.interaction.InteractEvent

class CommonBehaviors : BehaviorThingResource {
    override val values = behaviors<Thing> {
        behavior("Add on Eat", EatFoodEvent::class) {
            events { event, t ->
                //TODO - add prop instead of behavior
                listOf(SpawnItemEvent(t.propString("eatItem", "Apple"), t.properties.getCount(), event.creature))
            }
        }

        behavior("Chop Tree", PropertyStatMinnedEvent::class) {
            condition { event, _ ->
                event.stat == "chopHealth"
            }
            events { event, t ->
                listOf(
                    MessageEvent(event.thing, "The ${t.name} cracks and falls to the ground.", private = false),
                    RemoveScopeEvent(event.thing),
                ) + t.properties.values.getList(CHOP_ITEMS).map { SpawnItemEvent(it, 1, thingLocation = event.thing.location) }
            }
        }

        behavior("Climbable", InteractEvent::class) {
            events { event, _ ->
                listOfNotNull(eventWithPlayer(event.creature) { CommandEvent(it, "climb ${event.interactionTarget.name}") })
            }
        }

        behavior("Burn to Ash", PropertyStatMinnedEvent::class) {
            condition { event, _ ->
                event.stat == "fireHealth"
            }
            events { event, t ->
                listOf(
                    MessageEvent(event.thing, "The ${t.name} smolders until it is nothing more than ash.", private = false),
                    RemoveScopeEvent(event.thing),
                    SpawnItemEvent("Ash", t.properties.values.getInt(ASH_AMOUNT, 1), thingLocation = event.thing.location, positionParent = event.thing)
                )
            }
        }

        behavior("Burn Out", PropertyStatMinnedEvent::class) {
            condition { event, _ ->
                event.stat == "fireHealth" && event.thing.soul.hasEffect("On Fire")
            }
            events { event, t ->
                listOf(
                    MessageEvent(event.thing, "The ${event.thing} smolders out and needs to be relit.", private = false),
                    RemoveConditionEvent(event.thing, event.thing.soul.getConditionWithEffect("On Fire")),
                    StatChangeEvent(event.thing, "lighting", "fireHealth", params["fireHealth"]?.toInt() ?: 1)
                )
            }
        }

        behavior("Slash Harvest", UseEvent::class) {
            condition { event, _ ->
                event.used.properties.tags.has("Sharp")
            }
            events { event, t ->
                val message = params[ParameterStrings.MESSAGE] ?: "You harvest ${event.usedOn} with ${event.used}."
                val messageToOthers = params[ParameterStrings.MESSAGE_TO_OTHERS] ?: "${event.creature} harvests ${event.usedOn} with ${event.used}."
                listOf(
                    MessageEvent(event.creature, message, messageToOthers, false),
                    SpawnItemEvent(params[ITEM_NAME] ?: "Apple", params[COUNT]?.toInt() ?: 1, thingLocation = event.usedOn.location, positionParent = event.usedOn)
                )
            }
        }

        behavior("Tend Crop", InteractEvent::class) {
            event { event, t ->
                val message = params[ParameterStrings.MESSAGE] ?: "You tend the ${event.interactionTarget.name}."
                val messageToOthers = params[ParameterStrings.MESSAGE_TO_OTHERS] ?: "${event.creature.name} tends the ${event.interactionTarget.name}."
                MessageEvent(event.creature, message, messageToOthers, false)
            }
        }

        behavior("Restrict Destination", InteractEvent::class) {
            events { event, t ->
                val source = event.creature
                val sourceLocation = parseLocation(params, source, "sourceNetwork", "sourceLocation")
                val destinationLocation = parseLocation(params, source, "destinationNetwork", "destinationLocation")
                val makeRestricted = false
                val replacement = ActivatorManager.getActivator(params["replacementActivator"] ?: "Logs")
                listOf(
                    MessageEvent(event.creature, params["message"] ?: ""),
                    RestrictLocationEvent(event.interactionTarget, sourceLocation, destinationLocation, makeRestricted),
                    RemoveScopeEvent(event.interactionTarget),
                    SpawnActivatorEvent(replacement, true, event.interactionTarget.location)
                )
            }
        }
        behavior("Rest", InteractEvent::class) {
            events { event, t ->
                val hoursRested = params["hoursRested"]?.toIntOrNull() ?: 10
                listOf(
                    MessageEvent(event.creature, "You rest for $hoursRested hours.", "${event.creature.name} rests for $hoursRested hours."),
                    RestEvent(event.creature, hoursRested)
                )
            }
        }

        behavior("Mill", ItemPickedUpEvent::class) {
            condition { event, t ->
                event.item.name == params["sourceItem"]
            }
            events { event, t ->
                val resultItem = params["resultItem"] ?: "Wheat Flour"
                val sourceItemName = params["sourceItem"] ?: "Wheat Bundle"
                val sourceItem = event.source.inventory.getItem(sourceItemName)
                val depositLocation = parseLocation(params, event.source, "resultItemNetwork", "resultItemLocation")
                val depositThing = depositLocation.getLocation().getThings(params["resultContainer"] ?: "Grain Bin").firstOrNull()
                if (sourceItem == null || depositThing == null) {
                    listOf(MessageEvent(event.source, "Unable to Mill.", "${event.source} fails to mill the ${event.item.name}."))
                } else {
                    listOf(
                        MessageEvent(event.source, "The ${event.item.name} slides down the chute and is milled into $resultItem as it collects in the ${depositThing.name}.", private = false),
                        RemoveItemEvent(event.source, sourceItem),
                        SpawnItemEvent(resultItem, 1, depositThing)
                    )
                }
            }
        }

        behavior("Learn Recipe", InteractEvent::class) {
            events { event, t ->
                val recipe = RecipeManager.getRecipeOrNull(t.propString("recipe"))
                when {
                    recipe == null -> listOf()
                    !event.creature.isPlayer() -> listOf()
                    else -> listOfNotNull(
                        RemoveItemEvent(event.creature, t),
                        RemoveScopeEvent(t),
                        eventWithPlayer(event.creature) { DiscoverRecipeEvent(it, recipe) }
                    )
                }
            }
        }
    }
}
