package system.connection

import core.commands.CommandParsers
import core.events.EventListener
import core.history.displayToMe

actual class Disconnect : EventListener<DisconnectEvent>() {

    actual override suspend fun complete(event: DisconnectEvent) {
        if (CommandParsers.getParser(event.subject).commandInterceptor is ConnectionCommandInterceptor) {
            WebClient.doPolling = false
            WebClient.latestResponse = 0
            CommandParsers.getParser(event.subject).commandInterceptor = null
            event.subject.displayToMe("Disconnected.")
        } else {
            event.subject.displayToMe("You're not connected to a server.")
        }
    }
}
