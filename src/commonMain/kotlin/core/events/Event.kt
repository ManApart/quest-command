package core.events

import core.GameState
import core.Player
import core.thing.Thing

interface Event

interface ThingEvent: Event {
    val source: Thing
}

interface PlayerEvent: Event {
    val source: Player
}

interface TemporalEvent : Event {
    val creature: Thing
    var timeLeft: Int
}

fun Event.getSource(): Thing? {
    return when {
        this is ThingEvent -> source
        this is PlayerEvent -> source.thing
        else -> null
    }
}

fun Event.getPlayerSource(): Player? {
    return when {
        this is ThingEvent -> GameState.getPlayer(source)
        this is PlayerEvent -> source
        else -> null
    }
}
