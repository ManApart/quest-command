package core.ai.knowledge

import core.FactKindStrings
import core.events.ThingEvent
import core.thing.Thing

data class ForgetFactEvent(override val subject: Thing, val fact: Fact? = null, val listFact: ListFact? = null, val kind: String? = null) : ThingEvent {
    init {
        require(fact != null || listFact != null || kind != null)
    }
}

fun Thing.clearUseGoal(): ForgetFactEvent {
    return ForgetFactEvent(this, kind = FactKindStrings.USE_TARGET)
}
