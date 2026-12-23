package core.ai.behavior

class BehaviorsThingGenerated : BehaviorsThingCollection {
    override val values by lazy { listOf<BehaviorThingResource>(resources.behaviors.CommonBehaviors()).flatMap { it.values }}
}