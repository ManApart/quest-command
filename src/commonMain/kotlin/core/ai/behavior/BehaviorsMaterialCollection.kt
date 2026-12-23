package core.ai.behavior

import crafting.material.Material

interface BehaviorsMaterialCollection {
    val values: List<Behavior<*, Material>>
}