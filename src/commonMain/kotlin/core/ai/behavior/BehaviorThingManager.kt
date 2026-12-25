package core.ai.behavior

import building.ModManager
import core.DependencyInjector
import core.thing.Thing

object BehaviorThingManager : BaseBehaviorManager<Thing>() {
    override fun loadBehaviors(): Map<String, Behavior<*, Thing>> {
        return (DependencyInjector.getImplementation(BehaviorThingsCollection::class).values + ModManager.thingBehaviors).associateBy { it.name.lowercase() }
    }
}
