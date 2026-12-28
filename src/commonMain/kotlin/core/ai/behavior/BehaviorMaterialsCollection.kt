package core.ai.behavior

import crafting.material.Material

interface BehaviorMaterialsCollection {
    val values: List<Behavior<*, Material>>
}
