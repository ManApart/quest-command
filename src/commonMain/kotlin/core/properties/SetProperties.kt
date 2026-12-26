package core.properties

import core.events.EventListener

class SetProperties: EventListener<SetPropertiesEvent>() {

    override suspend fun complete(event: SetPropertiesEvent) {
        event.source.properties.setFrom(event.properties)
    }
}
