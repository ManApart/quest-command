package traveling.arrive

import core.GameState
import core.events.EventListener

class ArrivalHandler : EventListener<ArriveEvent>() {
    override suspend fun complete(event: ArriveEvent) {
        event.origin.location.getLocation().removeThing(event.source)
        event.destination.location.getLocation().addThing(event.source, listOf("me", "self"))
        if (event.source.isPlayer()) {
            GameState.getPlayer(event.source)?.let {
                event.destination.location.discoverSelfAndNeighbors(it.thing)
            }
        }
    }
}
