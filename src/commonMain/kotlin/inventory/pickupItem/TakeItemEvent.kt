package inventory.pickupItem

import core.events.TemporalEvent
import core.thing.Thing

data class TakeItemEvent(
    override val subject: Thing,
    val item: Thing,
    val destination: Thing = subject,
    val silent: Boolean = false,
    override var timeLeft: Int = if(subject.isPlayer()) 1 else 0
) : TemporalEvent
