package quests.journal

import core.Player
import core.events.EventListener
import core.history.displayToMe
import explore.listen.addSoundEffect

class ViewQuestList : EventListener<ViewQuestListEvent>() {

    override suspend fun complete(event: ViewQuestListEvent) {
        val quests = event.subject.getQuests(!event.justActive)

        val message = quests.joinToString("\n") {
            "${it.recipe.name}\n\t${it.getLatestJournalEntry()}"
        }

        displayQuestMessage(event.subject, message, event)
    }

    private fun displayQuestMessage(source: Player, message: String, event: ViewQuestListEvent) {
        if (message.isBlank()) {
            if (event.justActive) {
                source.displayToMe("I don't have any active quests.")
            } else {
                source.displayToMe("I don't have any quests.")
            }
        } else {
            source.displayToMe(message)
            event.subject.thing.addSoundEffect("Reading", "the soft rustle of paper", 1)
        }
    }

}
