package system.alias

import core.GameState
import core.events.EventListener
import core.history.displayToMe

class DeleteAlias : EventListener<DeleteAliasEvent>() {
    override suspend fun complete(event: DeleteAliasEvent) {
        if (GameState.aliases.containsKey(event.alias.lowercase())) {
            GameState.aliases.remove(event.alias.lowercase())
            event.subject.displayToMe("Removed alias " + event.alias)
        } else {
            event.subject.displayToMe("No alias exists for " + event.alias)
        }
    }
}
