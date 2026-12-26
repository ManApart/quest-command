package core.properties.propValChanged

import core.events.ThingEvent
import core.thing.Thing

class PropertyStatChangeEvent(override val source: Thing, val sourceOfChange: String, val statName: String, val amount: Int, val silent: Boolean = false) : ThingEvent {
    override fun toString(): String {
        return "${source.name} $statName changed $amount by $sourceOfChange."
    }
}
