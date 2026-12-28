package inventory.dropItem

import core.events.TemporalEvent
import core.thing.Thing
import traveling.position.Vector

data class PlaceItemEvent(
    override val subject: Thing,
    val item: Thing,
    val position: Vector = subject.position,
    val silent: Boolean = false,
    override var timeLeft: Int = if(subject.isPlayer()) 1 else 0
) : TemporalEvent
