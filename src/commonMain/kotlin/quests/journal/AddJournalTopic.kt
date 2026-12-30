package quests.journal

import core.events.EventListener

class AddJournalTopic: EventListener<JournalTopicEvent>() {
    override suspend fun complete(event: JournalTopicEvent) {
        event.subject.journal.addTopic(event.id, event.content, event.tags)
    }
}