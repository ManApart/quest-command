package core.thing.item

import building.ModManager
import core.DependencyInjector
import core.properties.TagStrings.ITEM
import core.startupLog
import core.thing.ThingBuilder
import core.thing.ThingBuilderCustomizer
import core.thing.ThingBuilderRecipe
import core.thing.thing
import core.utility.Backer
import core.utility.NameSearchableList
import core.utility.toNameSearchableList

object ItemManager {
    private val builders = Backer(::loadItems)
    private suspend fun getBuilders() = builders.get()

    private suspend fun loadItems(): NameSearchableList<ThingBuilder> {
        startupLog("Loading Items.")
        val itemsCollection = DependencyInjector.getImplementation(ItemsCollection::class)
        return (itemsCollection.values() + ModManager.items).toNameSearchableList()
    }

    suspend fun reset() = builders.reset()

    suspend fun exists(name: String) = getBuilders().exists(name)

    suspend fun getThings(names: List<String>) = names.map { getThing(it) }
    suspend fun getThing(name: String, custom: ThingBuilderCustomizer = {}) = getBuilder(name, custom).build()

    suspend fun getBuilders(recipes: List<ThingBuilderRecipe>) = recipes.map { (name, custom) -> getBuilder(name, custom) }
    suspend fun getBuilder(name: String, custom: ThingBuilderCustomizer): ThingBuilder {
        return thing(name) {
            extends(getBuilders()[name])
            props { tag(ITEM) }
            custom()
        }
    }

}
