package core.thing.activator

import building.ModManager
import core.DependencyInjector
import core.startupLog
import core.thing.Thing
import core.thing.ThingBuilder
import core.thing.activator.dsl.ActivatorsCollection
import core.thing.build
import core.thing.thing
import core.utility.Backer
import core.utility.NameSearchableList
import core.utility.toNameSearchableList
import traveling.location.location.LocationThing

const val ACTIVATOR_TAG = "Activator"

object ActivatorManager {
    private val activators = Backer(::loadActivators)
    suspend fun getActivators() = activators.get()

    private suspend fun loadActivators(): NameSearchableList<ThingBuilder> {
        startupLog("Loading Activators.")
        val activatorsCollection = DependencyInjector.getImplementation(ActivatorsCollection::class)
        return (activatorsCollection.values() + ModManager.activators).toNameSearchableList()
    }

    suspend fun reset() {
        activators.reset()
    }

    suspend fun getActivator(name: String, custom: ThingBuilder.() -> Unit = {}): Thing {
        return getActivators().get(name).apply { custom() }.let { build(it) }
    }

    suspend fun getBuilders(recipes: Map<String, ThingBuilder.() -> Unit>): List<ThingBuilder> {
        return recipes.map { (name, custom) -> getBuilder(name, custom) }
    }

    suspend fun getBuilder(name: String, custom: ThingBuilder.() -> Unit): ThingBuilder {
        return thing(name) {
            extends(getActivators()[name])
            props { tag(ACTIVATOR_TAG) }
            custom()
        }
    }

    suspend fun getActivatorsFromLocationThings(things: List<LocationThing>): List<Pair<LocationThing, Thing>> {
        return things.map {
            it to getActivators().get(it.name).apply { it.custom(this) }.let { build(it) }
        }
    }

    suspend fun getAll(): NameSearchableList<Thing> {
        return NameSearchableList(getActivators().map { build(it) })
    }

    private suspend fun build(builder: ThingBuilder) = builder.build(tagsToApply = listOf(ACTIVATOR_TAG))
}
