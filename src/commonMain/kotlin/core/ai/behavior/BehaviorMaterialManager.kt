package core.ai.behavior

import building.ModManager
import core.DependencyInjector
import core.thing.Thing
import crafting.material.Material

object BehaviorMaterialManager : BaseBehaviorManager<Material>() {
    override fun loadBehaviors(): Map<String, Behavior<*, Material>> {
        return (DependencyInjector.getImplementation(BehaviorMaterialsCollection::class).values + ModManager.materialBehaviors).associateBy { it.name.lowercase() }
    }
}
