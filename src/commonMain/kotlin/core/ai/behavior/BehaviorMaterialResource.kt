package core.ai.behavior

import crafting.material.Material

interface BehaviorMaterialResource {
    val values: List<Behavior<*, Material>>
}