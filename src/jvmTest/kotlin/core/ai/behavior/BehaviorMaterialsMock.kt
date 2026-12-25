package core.ai.behavior
import crafting.material.Material

class BehaviorMaterialsMock(override val values: List<Behavior<*, Material>> = listOf()) : BehaviorMaterialsCollection
