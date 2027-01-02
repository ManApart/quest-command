package core.thing.activator

import building.ModManager
import core.DependencyInjector
import core.startupLog
import core.thing.Thing
import core.thing.ThingBuilder
import core.thing.ThingBuilderCustomizer
import core.thing.activator.dsl.ActivatorsCollection
import core.thing.thing
import core.utility.Backer
import core.utility.NameSearchableList
import core.utility.toNameSearchableList

const val ACTIVATOR_TAG = "Activator"

object ActivatorManager {
    private val activators = Backer(::loadActivators)
    suspend fun getActivators() = activators.get()

    private suspend fun loadActivators(): NameSearchableList<ThingBuilder> {
        startupLog("Loading Activators.")
        val activatorsCollection = DependencyInjector.getImplementation(ActivatorsCollection::class)
        return (activatorsCollection.values() + ModManager.activators).toNameSearchableList()
    }

    suspend fun reset() = activators.reset()

    suspend fun getThing(name: String, custom: ThingBuilderCustomizer = {}) = getBuilder(name, custom).build()
    suspend fun getBuilders(recipes: Map<String, ThingBuilderCustomizer>) = recipes.map { (name, custom) -> getBuilder(name, custom) }
    suspend fun getBuilder(name: String, custom: ThingBuilderCustomizer): ThingBuilder {
        return thing(name) {
            extends(getActivators()[name])
            props { tag(ACTIVATOR_TAG) }
            custom()
        }
    }

    suspend fun getAll(): NameSearchableList<Thing> {
        return NameSearchableList(getActivators().map { it.build(tagsToApply = listOf(ACTIVATOR_TAG)) })
    }
}
