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
                subject.setNotClimbing()
                subject.location = destination.location
                if (!destination.thingName.isNullOrBlank()) {
                    val destThing = destination.location.getLocation().getThings(destination.thingName).first()
                    subject.position = destThing.position
                    if (!silent) subject.display { "${subject.asSubject(it)} ${subject.withS(method, it)} to ${destination}." }
                } else {
                    subject.position = destination.vector
                    if (!silent) {
                        if (quiet) {
                            subject.display { "${subject.asSubject(it)} ${subject.withS(method, it)} to ${destination}." }
                        } else {
                            subject.display { "${subject.asSubject(it)} ${subject.withS(method, it)} to ${destination}." }
                            subject.displayToMe("It ${destination.location.getSiblings(false)}.")
                        }
                    }
                }
                subject.mind.route?.let { route ->
                    if (route.destination == subject.location) {
                        subject.mind.route = null
                    }
                }
            }
        }
    }

}
