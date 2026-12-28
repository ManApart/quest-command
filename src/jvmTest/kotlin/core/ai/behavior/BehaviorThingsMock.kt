package core.ai.behavior
import core.thing.Thing

class BehaviorThingsMock(override val values: List<Behavior<*, Thing>> = listOf()) : BehaviorThingsCollection
