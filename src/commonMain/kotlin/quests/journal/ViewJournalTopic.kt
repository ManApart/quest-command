package quests.journal

import core.Player
import core.events.EventListener
import core.history.displayToMe
import explore.listen.addSoundEffect

class ViewJournalTopic : EventListener<ViewJournalTopicEvent>() {
    override suspend fun complete(event: ViewJournalTopicEvent) {
        with(event) {
            when {
                entry != null -> viewEntry(source, entry)
                tag != null -> viewEntriesForTag(source, tag)
                allEntries == true -> listEntryIds(source)
                else -> listTags(source)
            }
            source.thing.addSoundEffect("Reading", "the soft rustle of paper", 1)
        }
    }
}

private fun listEntryIds(source: Player) {
    source.displayToMe("Entries:\n\t"+ source.journal.listEntryIds().joinToString("\n\t"))
}

private fun listTags(source: Player) {
    source.displayToMe("Tags:\n\t"+ source.journal.listTags().joinToString("\n\t"))
}

private fun viewEntriesForTag(source: Player, tag: String) {
    val topics = source.journal.getEntriesByTag(tag)
    val questEntries = source.journal.getQuestEntriesByTag(tag)

    val topicText = "Topics:\n\t"+ topics.joinToString("\n") {
        "${it.name}\n\t${it.content}"
    }
    val questText = "Quest Entries:\n\t"+ questEntries.joinToString("\n") {
        "${it.questName} ${it.stage}\n\t${it.content}"
    }

    source.displayToMe(topicText + "\n"+questText)
}

private fun viewEntry(source: Player, entryName: String) {
    val entry = source.journal.getEntry(entryName)
    if (entry != null){
        source.displayToMe(entry.content)
    } else {
        source.displayToMe("Unable to find entry $entryName.")
    }
}
