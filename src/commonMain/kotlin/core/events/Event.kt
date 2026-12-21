package core.events

import core.Player
import core.thing.Thing

interface Event

interface ThingEvent: Event {
    val source: Thing
}

interface PlayerEvent: Event {
    val source: Player
}