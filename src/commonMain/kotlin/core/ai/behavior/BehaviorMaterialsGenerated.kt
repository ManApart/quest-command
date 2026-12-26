package core.ai.behavior

class BehaviorMaterialsGenerated : BehaviorMaterialsCollection {
    override val values by lazy { listOf<BehaviorMaterialResource>().flatMap { it.values }}
}