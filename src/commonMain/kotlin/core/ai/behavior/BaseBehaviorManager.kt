package core.ai.behavior

import building.ModManager
import building.ModManager.thingBehaviors
import core.DependencyInjector
import core.startupLog
import core.thing.Thing
import core.utility.lazyM

abstract class BaseBehaviorManager<P : Any> {
    private var behaviors: Map<String, Behavior<*, P>> by lazyM{loadBehaviors()}

    abstract fun loadBehaviors(): Map<String, Behavior<*, P>>

    fun reset() {
        startupLog("Loading Behaviors.")
        behaviors = loadBehaviors()
    }

    fun behaviorExists(name: String): Boolean {
        return behaviors.containsKey(name.lowercase())
    }

    fun getBehaviors(names: List<String>): List<Behavior<*, P>> {
        return names.map { getBehavior(it.lowercase()) }
    }

    fun getBehavior(name: String): Behavior<*, P> {
        return (behaviors[name.lowercase()] ?: throw IllegalArgumentException("Could not find behavior for $name"))
    }
}