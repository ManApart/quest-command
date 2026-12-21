package quests.journal

import core.Player
import core.events.EventListener
import explore.listen.addSoundEffect

class ViewJournalTopic : EventListener<ViewJournalTopicEvent>() {
    override suspend fun complete(event: ViewJournalTopicEvent) {
        with(event) {
            when {
                entry != null -> viewEntry(source, entry)
                topic != null -> viewTopic(source, topic)
                else -> listTopics(source)
            }
            source.thing.addSoundEffect("Reading", "the soft rustle of paper", 1)
        }
    }
}

private fun listTopics(source: Player) {}

private fun viewTopic(source: Player, topic: String) {}

private fun viewEntry(source: Player, entry: String) {}
