package core.ai.knowledge

import core.FactKindStrings
import core.events.ThingEvent
import core.properties.Properties
import core.properties.ValueStrings
import core.thing.Thing
import traveling.location.network.LocationNode

data class DiscoverFactEvent(override val subject: Thing, val fact: Fact) : ThingEvent

fun Thing.discover(target: Thing, kind: String): DiscoverFactEvent {
    return DiscoverFactEvent(this, Fact(Subject(target), kind))
}

fun Thing.setUseTarget(target: Thing, howToUse: String): DiscoverFactEvent {
    return DiscoverFactEvent(this, Fact(Subject(target), FactKindStrings.USE_TARGET, Properties(ValueStrings.GOAL to howToUse)))
}

fun Thing.useTargetGoal(): String? {
    return mind.getUseTarget()?.props?.values?.get(ValueStrings.GOAL)
}

fun Thing.discover(target: LocationNode, kind: String): DiscoverFactEvent {
    return DiscoverFactEvent(this, Fact(Subject(target), kind))
}
