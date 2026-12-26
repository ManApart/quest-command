package inventory.putItem

import core.events.TemporalEvent
import core.thing.Thing

data class TransferItemEvent(
    override val subject: Thing,
    val item: Thing,
    val source: Thing,
    val destination: Thing,
    val silent: Boolean = false,
    override var timeLeft: Int = if(subject.isPlayer()) 1 else 0
) : TemporalEvent
