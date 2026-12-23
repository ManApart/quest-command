package core.ai.behavior

import building.ModManager
import core.DependencyInjector
import core.startupLog
import core.utility.lazyM

//TODO - can we type these better than doing a cast?
//Maybe a behavior resource per param type?
object BehaviorManager {
    private var behaviors by lazyM { loadBehaviors() }

    private fun loadBehaviors(): Map<String, Behavior<*, *>> {
        return (DependencyInjector.getImplementation(BehaviorsCollection::class).values + ModManager.behaviors).associateBy { it.name.lowercase() }
    }

    fun reset() {
        startupLog("Loading Behaviors.")
        behaviors = loadBehaviors()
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