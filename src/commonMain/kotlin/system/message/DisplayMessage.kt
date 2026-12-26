package system.message

import core.events.EventListener
import core.history.displayToMe

class DisplayMessage : EventListener<DisplayMessageEvent>() {
    override suspend fun complete(event: DisplayMessageEvent) {
        event.source.displayToMe(event.message)
    }
}
