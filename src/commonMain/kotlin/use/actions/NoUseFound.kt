package use.actions

import core.events.EventManager
import core.history.display
import core.history.displayToMe
import core.utility.asSubject
import core.utility.isAre
import use.UseEvent
import use.UseListener

class NoUseFound : UseListener() {

    override suspend fun shouldExecute(event: UseEvent): Boolean {
        return EventManager.getNumberOfMatchingListeners(event, this) == 0
    }

    override suspend fun executeUseEvent(event: UseEvent) {
        if (event.subject.canInteract()) {
            if (!event.usedOn.isWithinRangeOf(event.subject)) {
                event.subject.display { event.subject.asSubject(it) + " " + event.subject.isAre(it) + " too far away to interact with ${event.usedOn}." }
            } else if (event.usedOn.canConsume(event)) {
                event.usedOn.consume(event)
            } else {
                event.subject.display { "${event.subject.asSubject(it)} use ${event.used.name} on ${event.usedOn.name} but nothing happens." }
            }
        } else {
            event.subject.displayToMe("You can't interact with that right now.")
        }
    }
}
