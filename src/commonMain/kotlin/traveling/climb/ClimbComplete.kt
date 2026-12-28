package traveling.climb

import core.events.EventListener
import core.events.EventManager
import core.history.display
import core.utility.asSubject
import explore.listen.addSoundEffect
import traveling.arrive.ArriveEvent

class ClimbComplete : EventListener<ClimbCompleteEvent>() {
    override suspend fun shouldExecute(event: ClimbCompleteEvent): Boolean {
        return event.subject.isPlayer()
    }

    override suspend fun complete(event: ClimbCompleteEvent) {
        event.climbThing.thing.consume(event)
        val climbBackOff = event.destination.location == event.origin.location

        if (climbBackOff) {
            event.subject.display { "${event.subject.asSubject(it)} climb back off ${event.climbThing.thing.name}." }
        }

        val position = event.origin.location.getPositionRelativeTo(event.destination.location)
        val method = if (position != null && position.z > 0) "descend" else "climb"

        event.subject.addSoundEffect("Climbing", "the rough scuffle of two surfaces scraping over each other")
        EventManager.postEvent(ArriveEvent(event.subject, event.origin, event.destination, method, silent = climbBackOff))
        event.subject.setNotClimbing()
    }
}
