package core.properties.propValChanged

import core.events.EventListener

class PropertyStatMinned : EventListener<PropertyStatMinnedEvent>() {
    override suspend fun shouldExecute(event: PropertyStatMinnedEvent): Boolean {
        return !event.subject.isPlayer()
    }

    override suspend fun complete(event: PropertyStatMinnedEvent) {
        event.subject.consume(event)
    }
}
