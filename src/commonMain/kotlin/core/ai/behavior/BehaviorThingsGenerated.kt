package core.ai.behavior

class BehaviorThingsGenerated : BehaviorThingsCollection {
    override val values by lazy { listOf<BehaviorThingResource>(resources.behaviors.CommonThingBehaviors()).flatMap { it.values }}
}
