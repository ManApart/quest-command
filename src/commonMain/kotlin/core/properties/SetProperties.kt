package core.properties

import core.events.EventListener

class SetProperties: EventListener<SetPropertiesEvent>() {

    override suspend fun complete(event: SetPropertiesEvent) {
        event.subject.properties.setFrom(event.properties)
    }
}
