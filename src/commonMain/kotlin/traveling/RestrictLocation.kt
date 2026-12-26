package traveling

import core.events.EventListener
import core.history.display

class RestrictLocation : EventListener<RestrictLocationEvent>() {

    override suspend fun complete(event: RestrictLocationEvent) {
        event.sourceLocation.getConnection(event.destination)?.restricted = event.makeRestricted
        event.destination.getConnection(event.sourceLocation)?.restricted = event.makeRestricted

        if (!event.silent) {
            if (event.makeRestricted) {
                event.subject.display("${event.destination.locationName} is no longer accessible from ${event.sourceLocation.locationName}.")
            } else {
                event.subject.display("${event.destination.locationName} is now available from ${event.sourceLocation.locationName}.")
            }
        }
    }

}
