package core.events

import core.GameState
import core.Player
import core.thing.Thing

interface Event

interface ThingEvent: Event {
    val subject: Thing
}

interface PlayerEvent: Event {
    val subject: Player
}

interface TemporalEvent : ThingEvent {
    var timeLeft: Int
}

fun Event.getSource(): Thing? {
    return when (this) {
        is ThingEvent -> subject
        is PlayerEvent -> subject.thing
        else -> null
    }
}

fun Event.getPlayerSource(): Player? {
    return when (this) {
        is ThingEvent -> GameState.getPlayer(subject)
        is PlayerEvent -> subject
        else -> null
    }
}
