package core.thing.creature

import building.ModManager
import core.DependencyInjector
import core.properties.TagStrings
import core.startupLog
import core.thing.ThingBuilder
import core.thing.ThingBuilderCustomizer
import core.thing.ThingBuilderRecipe
import core.thing.thing
import core.utility.Backer
import core.utility.NameSearchableList
import core.utility.toNameSearchableList
import status.stat.AttributeStrings.FOCUS
import status.stat.AttributeStrings.HEALTH
import status.stat.AttributeStrings.PERCEPTION
import status.stat.AttributeStrings.STAMINA
import status.stat.AttributeStrings.STRENGTH

object CreatureManager {
    private val builders = Backer(::load)
    private suspend fun getBuilders() = builders.get()

    suspend fun reset() = builders.reset()

    private suspend fun load(): NameSearchableList<ThingBuilder> {
        startupLog("Loading Creatures.")
        val collection = DependencyInjector.getImplementation(CreaturesCollection::class)
        return (collection.values() + ModManager.creatures).toNameSearchableList()
    }

    suspend fun getThing(name: String, custom: ThingBuilderCustomizer = {}) = getBuilder(name, custom).build()
    suspend fun getBuilders(recipes: List<ThingBuilderRecipe>) = recipes.map { (name, custom) -> getBuilder(name, custom) }
    suspend fun getBuilder(name: String, custom: ThingBuilderCustomizer): ThingBuilder {
        return thing(name) {
            extends(getBuilders()[name])
            props {
                tag(TagStrings.CREATURE)
            }
            addPostBuildTransform { thing, _ ->
                with(thing.soul) {
                    if (!hasStat(HEALTH)) addStat(HEALTH, 1, 10, 1)
                    if (!hasStat(PERCEPTION)) addStat(PERCEPTION, 1, 1, 1)
                    if (!hasStat(STAMINA)) addStat(STAMINA, 1, 100, 1)
                    if (!hasStat(FOCUS)) addStat(FOCUS, 1, 100, 1)
                    if (!hasStat(STRENGTH)) addStat(STRENGTH, 1, 1, 1)
                }
            }
            custom()
        }
    }
}
