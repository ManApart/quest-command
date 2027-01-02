package core.thing.creature

import building.ModManager
import core.DependencyInjector
import core.properties.TagStrings
import core.startupLog
import core.thing.Thing
import core.thing.ThingBuilder
import core.thing.ThingBuilderCustomizer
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
    private val creatures = Backer(::loadCreatures)
    suspend fun getCreatures() = creatures.get()

    suspend fun reset() {
        creatures.reset()
    }

    private suspend fun loadCreatures(): NameSearchableList<ThingBuilder> {
        startupLog("Loading Creatures.")
        val collection = DependencyInjector.getImplementation(CreaturesCollection::class)
        return (collection.values() + ModManager.creatures).toNameSearchableList()
    }

    suspend fun getCreatures(names: List<String>): List<Thing> {
        return names.map { getThing(it) }
    }

    suspend fun getThing(name: String, custom: ThingBuilderCustomizer = {}) = getBuilder(name, custom).build()
    suspend fun getBuilders(recipes: Map<String, ThingBuilderCustomizer>) = recipes.map { (name, custom) -> getBuilder(name, custom) }
    suspend fun getBuilder(name: String, custom: ThingBuilderCustomizer): ThingBuilder {
        return thing(name) {
            extends(getCreatures()[name])
            props {
                tag(TagStrings.CREATURE)
            }
            addPostBuildTransform { thing, _ ->
                with(thing.soul){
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
