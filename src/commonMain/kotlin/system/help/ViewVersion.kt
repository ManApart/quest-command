package system.help

import core.events.EventListener
import core.history.displayToMe

class ViewVersion : EventListener<ViewVersionEvent>() {
    override suspend fun complete(event: ViewVersionEvent) {
        event.subject.displayToMe("Version: ${getVersion()}")
    }
}

expect suspend fun getVersion(): String
