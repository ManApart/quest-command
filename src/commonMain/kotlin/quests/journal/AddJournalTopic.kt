package quests.journal

import core.events.EventListener

class AddJournalTopic: EventListener<JournalNoteEvent>() {
    override suspend fun complete(event: JournalNoteEvent) {
        event.subject.journal.addNote(event.id, event.content, event.tags)
    }
}
