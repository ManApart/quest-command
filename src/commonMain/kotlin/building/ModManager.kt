package building

import conversation.dsl.DialogueTree
import core.ai.behavior.Behavior
import core.ai.packages.AIPackageTemplate
import core.body.BodyBuilder
import core.events.EventListener
import core.thing.Thing
import core.thing.ThingBuilder
import crafting.RecipeBuilder
import crafting.material.Material
import quests.QuestBuilder
import quests.StoryEvent
import status.conditions.ConditionRecipe
import status.effects.EffectBase
import system.help.HelpTopicBuilder
import traveling.location.location.LocationRecipeBuilder
import traveling.location.network.NetworkBuilder
import traveling.location.weather.Weather

object ModManager {
    val eventListeners = mutableMapOf<String, MutableList<EventListener<*>>>()
    val activators = mutableListOf<ThingBuilder>()
    val aiPackages = mutableListOf<AIPackageTemplate>()
    val thingBehaviors = mutableListOf<Behavior<*, Thing>>()
    val materialBehaviors = mutableListOf<Behavior<*, Material>>()
    val bodies = mutableListOf<BodyBuilder>()
    val bodyParts = mutableListOf<LocationRecipeBuilder>()
    val creatures = mutableListOf<ThingBuilder>()
    val conditions = mutableListOf<ConditionRecipe>()
    val conversations = mutableListOf<DialogueTree>()
    val effects = mutableListOf<EffectBase>()
    val items = mutableListOf<ThingBuilder>()
    val helpTopics = mutableListOf<HelpTopicBuilder>()
    val networks = mutableListOf<NetworkBuilder>()
    val locations = mutableListOf<LocationRecipeBuilder>()
    val materials = mutableListOf<Material>()
    val quests = mutableListOf<QuestBuilder>()
    val recipes = mutableListOf<RecipeBuilder>()
    val weather = mutableListOf<Weather>()

    fun reset(){
        activators.clear()
        aiPackages.clear()
        thingBehaviors.clear()
        materialBehaviors.clear()
        bodies.clear()
        bodyParts.clear()
        creatures.clear()
        conditions.clear()
        conversations.clear()
        effects.clear()
        items.clear()
        networks.clear()
        locations.clear()
        materials.clear()
        quests.clear()
        recipes.clear()
        weather.clear()
    }
}
