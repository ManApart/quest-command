package resources.behaviors

import core.ai.behavior.Behavior
import core.ai.behavior.BehaviorMaterialResource
import crafting.material.Material

class CommonMaterialBehaviors: BehaviorMaterialResource {
    override val values: List<Behavior<*, Material>> = emptyList()
}
