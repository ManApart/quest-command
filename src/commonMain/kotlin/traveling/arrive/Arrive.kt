package traveling.arrive

import core.events.EventListener
import core.history.display
import core.history.displayToMe
import core.utility.asSubject
import core.utility.withS

class Arrive : EventListener<ArriveEvent>() {

    override fun getPriorityRank() = 10

    override suspend fun complete(event: ArriveEvent) {
        with(event) {
            if (origin != destination) {
                source.setNotClimbing()
                source.location = destination.location
                if (!destination.thingName.isNullOrBlank()) {
                    val destThing = destination.location.getLocation().getThings(destination.thingName).first()
                    source.position = destThing.position
                    if (!silent) source.display { "${source.asSubject(it)} ${source.withS(method, it)} to ${destination}." }
                } else {
                    source.position = destination.vector
                    if (!silent) {
                        if (quiet) {
                            source.display { "${source.asSubject(it)} ${source.withS(method, it)} to ${destination}." }
                        } else {
                            source.display { "${source.asSubject(it)} ${source.withS(method, it)} to ${destination}." }
                            source.displayToMe("It ${destination.location.getSiblings(false)}.")
                        }
                    }
                }
                source.mind.route?.let { route ->
                    if (route.destination == source.location) {
                        source.mind.route = null
                    }
                }
            }
        }
    }

}
