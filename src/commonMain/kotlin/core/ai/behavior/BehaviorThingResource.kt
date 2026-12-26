package core.ai.behavior

import core.thing.Thing

interface BehaviorThingResource {
    val values: List<Behavior<*, Thing>>
}