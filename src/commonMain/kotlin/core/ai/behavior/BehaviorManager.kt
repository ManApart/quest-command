package core.ai.behavior

import building.ModManager
import core.DependencyInjector
import core.startupLog
import core.thing.Thing
import core.utility.lazyM

//TODO - can we type these better than doing a cast?
//Maybe a behavior resource per param type?
object BehaviorManager : BaseBehaviorManager<Thing>() {
    private var thingBehaviors by lazyM { loadThingBehaviors() }

    private fun loadThingBehaviors(): Map<String, Behavior<*, Thing>> {
        return (DependencyInjector.getImplementation(BehaviorsThingCollection::class).values + ModManager.thingBehaviors).associateBy { it.name.lowercase() }
    }

    fun reset() {
        startupLog("Loading Behaviors.")
        thingBehaviors = loadThingBehaviors()
    }

    fun behaviorExists(name: String): Boolean {
        return behaviors.containsKey(name.lowercase())
    }

    fun <P : Any> getBehaviors(names: List<String>): List<Behavior<*, P>> {
        return names.map { getBehavior(it.lowercase()) }
    }

    @Suppress("UNCHECKED_CAST")
    fun <P : Any> getBehavior(name: String): Behavior<*, P> {
        return (behaviors[name.lowercase()] ?: throw IllegalArgumentException("Could not find behavior for $name")) as Behavior<*, P>
    }

}