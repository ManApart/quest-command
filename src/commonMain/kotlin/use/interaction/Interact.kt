package use.interaction

import core.events.EventListener
import core.history.display
import core.history.displayToMe
import core.utility.asSubject
import core.utility.isAre

class Interact : EventListener<InteractEvent>() {

    override suspend fun complete(event: InteractEvent) {
        when {
            !event.ignoreDistance && !event.interactionTarget.isWithinRangeOf(event.subject) -> event.subject.display { event.subject.asSubject(it) + " " + event.subject.isAre(it) + " too far away to interact with ${event.interactionTarget}." }
            !event.subject.canInteract() -> event.subject.displayToMe("You can't interact with ${event.interactionTarget.name} right now.")
            !event.interactionTarget.canConsume(event) -> event.subject.displayToMe("${event.interactionTarget.name} doesn't seem to do anything interesting.")
            else  -> {
                event.interactionTarget.consume(event)
            }
        }
    }
}
