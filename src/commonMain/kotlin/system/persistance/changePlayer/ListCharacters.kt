package system.persistance.changePlayer

import core.GameState
import core.events.EventListener
import core.history.displayToMe
import core.utility.highlightCurrent

class ListCharacters : EventListener<ListCharactersEvent>() {
    override suspend fun complete(event: ListCharactersEvent) {
        val playerNames = GameState.players.values.map { it.name }
        if (playerNames.isEmpty()) {
            event.subject.displayToMe("No characters to play as.")
        } else {
            event.subject.displayToMe("Characters in ${GameState.gameName}:\n\t" + playerNames.joinToString("\n\t") { it.highlightCurrent(event.subject.name) })
        }
    }

}
