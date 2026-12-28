package system.connection

import core.commands.CommandParsers
import core.events.EventListener
import core.history.displayToMe

actual class ConnectInfo : EventListener<ConnectInfoEvent>() {
    actual override suspend fun complete(event: ConnectInfoEvent) {
        val info = WebClient.getServerInfo()
            when {
                CommandParsers.getParser(event.subject).commandInterceptor !is ConnectionCommandInterceptor -> event.subject.displayToMe("You're not connected to a server. You're targeting $info.")
                info.validServer -> event.subject.displayToMe(info.toString())
                else -> event.subject.displayToMe("${WebClient.host}:${WebClient.port} is not a valid server.")
        }
    }
}
