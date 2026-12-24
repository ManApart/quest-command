package resources.behaviors

import core.ai.behavior.BehaviorStrings.ASH_AMOUNT
import core.ai.behavior.BehaviorStrings.CHOP_ITEMS
import core.ai.behavior.BehaviorThingResource
import core.ai.behavior.behaviors
import core.commands.commandEvent.CommandEvent
import core.eventWithPlayer
import core.properties.ValueStrings.FIRE_HEALTH
import core.properties.propValChanged.PropertyStatMinnedEvent
import core.thing.Thing
import core.thing.activator.ActivatorManager
import core.utility.plural
import crafting.DiscoverRecipeEvent
import crafting.RecipeManager
import inventory.pickupItem.ItemPickedUpEvent
import status.conditions.RemoveConditionEvent
import status.rest.RestEvent
import status.statChanged.StatChangeEvent
import system.message.MessageEvent
import traveling.RestrictLocationEvent
import traveling.location.location.LocationManager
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
                //TODO - add count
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
            events { _, t ->
                listOf(
                    MessageEvent(t, "The ${t.name} smolders out and needs to be relit.", private = false),
                    RemoveConditionEvent(t, t.soul.getConditionWithEffect("On Fire")),
                    StatChangeEvent(t, "lighting", "fireHealth", t.properties.values.getInt(FIRE_HEALTH, 1))
                )
            }
        }

        behavior("Slash Harvest", UseEvent::class) {
            condition { event, _ ->
                event.used.properties.tags.has("Sharp")
            }
            events { event, t ->
                val message = t.propString("harvestMessage", "You harvest ${event.usedOn} with ${event.used}.")
                val messageToOthers = t.propString("harvestMessageForOthers", "${event.creature} harvests ${event.usedOn} with ${event.used}.")
                val spawn = t.propString("harvestItem").takeIf { it != "" }
                listOfNotNull(
                    MessageEvent(event.creature, message, messageToOthers, false),
                    spawn?.let {
                        SpawnItemEvent(it, t.properties.values.getInt("harvestCount", 1), thingLocation = event.usedOn.location, positionParent = event.usedOn)
                    }
                )
            }
        }

        behavior("Tend Crop", InteractEvent::class) {
            event { event, t ->
                val message = t.propString("tendMessage", "You tend the ${event.interactionTarget.name}.")
                val messageToOthers = t.propString("tendMessageForOthers", "${t.name} tends the ${event.interactionTarget.name}.")
                MessageEvent(t, message, messageToOthers, false)
            }
        }

        behavior("Restrict Destination", InteractEvent::class) {
            events { event, t ->
                val sourceLocation = LocationManager.getLocation(t.propString("connectionSourceNetwork"), "connectionSourceLocation")
                val destLocation = LocationManager.getLocation(t.propString("connectionDestinationNetwork"), "connectionDestinationLocation")

                val restricted = t.properties.values.getBoolean("connectionRestricted")
                val replacement = t.properties.values.getStringOrNull("connectionReplacementActivator")?.let { ActivatorManager.getActivator(it) }
                val message = t.properties.values.getStringOrNull("connectionMessage")
                listOfNotNull(
                    message?.let { MessageEvent(t, it) },
                    RestrictLocationEvent(event.interactionTarget, sourceLocation, destLocation, restricted),
                    RemoveScopeEvent(event.interactionTarget),
                    replacement?.let { SpawnActivatorEvent(it, true, event.interactionTarget.location) }
                )
            }
        }
        behavior("Rest", InteractEvent::class) {
            events { event, t ->
                val hoursRested = t.properties.values.getInt("restOnUseDuration", 1)
                listOf(
                    MessageEvent(
                        event.creature,
                        "You rest in the ${t.name} for $hoursRested ${hoursRested.plural("hours")}.",
                        "${event.creature.name} rests in the ${t.name} for $hoursRested ${hoursRested.plural("hours")}."
                    ),
                    RestEvent(event.creature, hoursRested)
                )
            }
        }

        behavior("Mill", ItemPickedUpEvent::class) {
            condition { event, t ->
                event.item.name == t.propString("toBeMilled")
            }
            events { event, t ->
                val v = t.properties.values
                val resultItem = v.getString("millResult", "Wheat Flour")
                val toBeMilled = v.getString("toBeMilled", "Wheat Bundle")
                val sourceItem = event.source.inventory.getItem(toBeMilled)
                val depositLocation = if (v.has("millDestNetwork") && v.has("millDestLocation")) {
                    LocationManager.getLocation(t.propString("millDestNetwork"), t.propString("millDestLocation"))
                } else t.location
                val resultContainer = v.getString("millResultContainer", "Grain Bin")
                val depositThing = depositLocation.getLocation().getThings(resultContainer).firstOrNull()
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
