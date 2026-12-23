package core.ai.behavior

import core.thing.Thing

interface BehaviorsThingCollection {
    val values: List<Behavior<*, Thing>>
}