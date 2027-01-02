package core.thing.item

import building.ModManager
import core.DependencyInjector
import core.properties.TagStrings.ITEM
import core.startupLog
import core.thing.Thing
import core.thing.ThingBuilder
import core.thing.ThingBuilderCustomizer
import core.thing.thing
import core.utility.Backer
import core.utility.NameSearchableList
import core.utility.toNameSearchableList

object ItemManager {
    private val items = Backer(::loadItems)
    suspend fun getItems() = items.get()

    private suspend fun loadItems(): NameSearchableList<ThingBuilder> {
        startupLog("Loading Items.")
        val itemsCollection = DependencyInjector.getImplementation(ItemsCollection::class)
        return (itemsCollection.values() + ModManager.items).toNameSearchableList()
    }

    suspend fun reset() = items.reset()

    suspend fun itemExists(name: String) = getItems().exists(name)

    suspend fun getItems(names: List<String>): List<Thing> {
        return names.map { getThing(it) }
    }

    suspend fun getAll() = getItems().toList()

    suspend fun getThing(name: String, custom: ThingBuilderCustomizer = {}) = getBuilder(name, custom).build()
    suspend fun getBuilders(recipes: Map<String, ThingBuilderCustomizer>) = recipes.map { (name, custom) -> getBuilder(name, custom) }
    suspend fun getBuilder(name: String, custom: ThingBuilderCustomizer): ThingBuilder {
        return thing(name) {
            extends(getItems()[name])
            props { tag(ITEM) }
            custom()
        }
    }

}
