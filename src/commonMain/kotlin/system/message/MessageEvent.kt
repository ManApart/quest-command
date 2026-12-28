package system.message

import core.Player
import core.events.ThingEvent
import core.thing.Thing

data class MessageEvent(override val subject: Thing, val messageToYou: String, val messageToOthers: String = messageToYou, val private: Boolean = (messageToYou == messageToOthers)) : ThingEvent {
    constructor(source: Player, messageToYou: String, messageToOthers: String = messageToYou, private: Boolean = true) : this(source.thing, messageToYou, messageToOthers, private)
}
