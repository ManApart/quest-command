package core.ai.behavior

class BehaviorMaterialsGenerated : BehaviorMaterialsCollection {
    override val values by lazy { listOf<BehaviorMaterialResource>(resources.behaviors.CommonMaterialBehaviors()).flatMap { it.values }}
}