package traveling.arrive

import core.GameState
import core.events.EventListener

class ArrivalHandler : EventListener<ArriveEvent>() {
    override suspend fun complete(event: ArriveEvent) {
        event.origin.location.getLocation().removeThing(event.subject)
        event.destination.location.getLocation().addThing(event.subject, listOf("me", "self"))
        if (event.subject.isPlayer()) {
            GameState.getPlayer(event.subject)?.let {
                event.destination.location.discoverSelfAndNeighbors(it.thing)
            }
        }
    }
}
