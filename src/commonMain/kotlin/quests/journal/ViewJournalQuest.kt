package quests.journal

import core.Player
import core.events.EventListener
import explore.listen.addSoundEffect

class ViewJournalQuest : EventListener<ViewJournalQuestEvent>() {
    override suspend fun complete(event: ViewJournalQuestEvent) {
        with(event) {
            when {
                quest != null && stage != null -> viewEntries(source, quest, stage)
                quest != null -> listEntries(source, quest)
                else -> listQuests(source)
            }
            source.thing.addSoundEffect("Reading", "the soft rustle of paper", 1)
        }
    }
}


private fun listQuests(source: core.Player) {}

private fun listEntries(source: Player, quest: String) {}

private fun viewEntries(source: Player, quest: String, stage: Int) {
    TODO("Not yet implemented")
}

