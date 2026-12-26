package use.eat

import core.events.ThingEvent
import core.thing.Thing

data class EatFoodEvent(override val source: Thing, val food: Thing) : ThingEvent
