package status.statChanged

import core.events.EventListener

class StatMinned : EventListener<StatMinnedEvent>() {
    override suspend fun shouldExecute(event: StatMinnedEvent): Boolean {
        return !event.source.isPlayer()
    }

    override suspend fun complete(event: StatMinnedEvent) {
        event.source.consume(event)
    }
}
