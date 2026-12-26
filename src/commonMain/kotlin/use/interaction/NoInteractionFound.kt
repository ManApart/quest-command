package use.interaction

import core.events.EventListener
import core.events.EventManager
import core.history.displayToMe

class NoInteractionFound : EventListener<InteractEvent>() {

    override suspend fun shouldExecute(event: InteractEvent): Boolean {
        return EventManager.getNumberOfMatchingListeners(event, this) == 0
    }

    override suspend fun complete(event: InteractEvent) {
        if (event.subject.canInteract()) {
            event.subject.displayToMe("You don't seem to be able to do anything interesting with ${event.interactionTarget.name}.")
        } else {
            event.subject.displayToMe("You can't interact with ${event.interactionTarget.name} right now.")
        }
    }
}
