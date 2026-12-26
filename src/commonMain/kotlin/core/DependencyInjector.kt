package core

import conversation.dsl.DialoguesCollection
import conversation.dsl.DialoguesGenerated
import core.ai.behavior.BehaviorMaterialsCollection
import core.ai.behavior.BehaviorMaterialsGenerated
import core.ai.behavior.BehaviorThingsCollection
import core.ai.behavior.BehaviorThingsGenerated
import core.ai.packages.AIPackageTemplatesCollection
import core.ai.packages.AIPackageTemplatesGenerated
import core.body.BodysCollection
import core.body.BodysGenerated
import core.commands.CommandsCollection
import core.commands.CommandsGenerated
import core.events.EventListenerMapCollection
import core.events.EventListenerMapGenerated
import core.thing.activator.dsl.ActivatorsCollection
import core.thing.activator.dsl.ActivatorsGenerated
import core.thing.creature.CreaturesCollection
import core.thing.creature.CreaturesGenerated
import core.thing.item.ItemsCollection
import core.thing.item.ItemsGenerated
import core.utility.KotlinResourceHelper
import core.utility.ResourceHelper
import crafting.RecipesCollection
import crafting.RecipesGenerated
import crafting.material.MaterialsCollection
import crafting.material.MaterialsGenerated
import magic.spellCommands.SpellCommandsCollection
import magic.spellCommands.SpellCommandsGenerated
import quests.QuestsCollection
import quests.QuestsGenerated
import quests.StoryEventsCollection
import quests.StoryEventsGenerated
import status.conditions.ConditionsCollection
import status.conditions.ConditionsGenerated
import status.effects.EffectsCollection
import status.effects.EffectsGenerated
import system.help.dsl.HelpTopicsCollection
import system.help.dsl.HelpTopicsGenerated
import traveling.location.location.LocationsCollection
import traveling.location.location.LocationsGenerated
import traveling.location.network.NetworksCollection
import traveling.location.network.NetworksGenerated
import traveling.location.weather.WeathersCollection
import traveling.location.weather.WeathersGenerated
import kotlin.reflect.KClass

object DependencyInjector {
    private val interfaces = mutableMapOf<KClass<*>, Any>()
    private val defaultImplementations by lazy { createDefaultImplementations() }


    fun <T : E, E : Any> setImplementation(thingInterface: KClass<E>, implementation: T) {
        interfaces[thingInterface] = implementation
    }

    fun <E : Any> clearImplementation(thingInterface: KClass<E>) {
        interfaces.remove(thingInterface)
    }

    fun clearAllImplementations() {
        interfaces.clear()
    }

    fun <T : E, E : Any> getImplementation(thingInterface: KClass<E>): T {
        return when {
            interfaces.containsKey(thingInterface) -> {
                @Suppress("UNCHECKED_CAST")
                interfaces[thingInterface] as T
            }
            defaultImplementations.containsKey(thingInterface) -> {
                @Suppress("UNCHECKED_CAST")
                defaultImplementations[thingInterface] as T
            }
            else -> throw IllegalArgumentException("No implementation could be found for interface ${thingInterface.simpleName}")
        }
    }

    private fun createDefaultImplementations(): Map<KClass<*>, Any> {
        return mapOf(
            ActivatorsCollection::class to ActivatorsGenerated(),
            AIPackageTemplatesCollection::class to AIPackageTemplatesGenerated(),
            BehaviorThingsCollection::class to BehaviorThingsGenerated(),
            BehaviorMaterialsCollection::class to BehaviorMaterialsGenerated(),
            BodysCollection::class to BodysGenerated(),
            CreaturesCollection::class to CreaturesGenerated(),
            ConditionsCollection::class to ConditionsGenerated(),
            CommandsCollection::class to CommandsGenerated(),
            DialoguesCollection::class to DialoguesGenerated(),
            EffectsCollection::class to EffectsGenerated(),
            EventListenerMapCollection::class to EventListenerMapGenerated(),
            ItemsCollection::class to ItemsGenerated(),
            HelpTopicsCollection::class to HelpTopicsGenerated(),
            LocationsCollection::class to LocationsGenerated(),
            MaterialsCollection::class to MaterialsGenerated(),
            NetworksCollection::class to NetworksGenerated(),
            QuestsCollection::class to QuestsGenerated(),
            RecipesCollection::class to RecipesGenerated(),
            StoryEventsCollection::class to StoryEventsGenerated(),
            ResourceHelper::class to KotlinResourceHelper(),
            SpellCommandsCollection::class to SpellCommandsGenerated(),
            WeathersCollection::class to WeathersGenerated(),
        )
    }


}
