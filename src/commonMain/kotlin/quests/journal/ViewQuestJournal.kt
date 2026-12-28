package quests.journal

import core.events.EventListener
import core.history.displayToMe
import explore.listen.addSoundEffect

class ViewQuestJournal : EventListener<ViewQuestJournalEvent>() {

    override suspend fun complete(event: ViewQuestJournalEvent) {
        if (event.stage != null) {
            val entry = event.subject.journal.getEntry(event.quest.name, event.quest.stage)
            if (entry != null){
                event.subject.displayToMe(entry.content)
            } else {
                event.subject.displayToMe("Unable to find ${event.stage} of ${event.quest.name} in journal!")
            }
        } else {
            val message = "\t" + event.quest.getAllJournalEntries().joinToString("\n\t")
            event.subject.displayToMe(message)
        }
        event.subject.thing.addSoundEffect("Reading", "the soft rustle of paper", 1)
    }

}
