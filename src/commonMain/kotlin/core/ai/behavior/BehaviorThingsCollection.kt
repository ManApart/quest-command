package core.ai.behavior

import core.thing.Thing

interface BehaviorThingsCollection {
    val values: List<Behavior<*, Thing>>
}
