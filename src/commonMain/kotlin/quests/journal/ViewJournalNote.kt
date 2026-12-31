package quests.journal

import core.Player
import core.events.EventListener
import core.history.displayToMe
import core.utility.capitalizePhrase
import explore.listen.addSoundEffect

class ViewJournalNote : EventListener<ViewJournalNoteEvent>() {
    override suspend fun complete(event: ViewJournalNoteEvent) {
        with(event) {
            when {
                note != null -> viewNote(source, note)
                tag != null -> viewNotesForTag(source, tag)
                allNotes == true -> listNoteIds(source)
                else -> listTags(source)
            }
            source.thing.addSoundEffect("Reading", "the soft rustle of paper", 1)
        }
    }
}

private fun listNoteIds(source: Player) {
    source.displayToMe("Notes: (j note <note>)\n\t" + source.journal.listNoteIds().joinToString("\n\t") { it.capitalizePhrase() })
}

private fun listTags(source: Player) {
    source.displayToMe("Tags:\n\t" + source.journal.listTags().joinToString("\n\t") { it.capitalizePhrase() })
}

private fun viewNotesForTag(source: Player, tag: String) {
    val notes = source.journal.getNotesByTag(tag)
    val questEntries = source.journal.getQuestEntriesByTag(tag)

    val noteText = if (notes.isEmpty()) null else "Topic Entries:\n\t" + notes.joinToString("\n") {
        "${it.name}\n\t${it.content}"
    }
    val questText = if (questEntries.isEmpty()) null else "Quest Entries:\n\t" + questEntries.joinToString("\n") {
        "${it.questName} ${it.stage}\n\t${it.content}"
    }

    if (noteText == null && questText == null) {
        source.displayToMe("Couldn't find tag $tag. Did you mean to do 'j entry $tag'?")
    } else {
        source.displayToMe(listOfNotNull(noteText, questText).joinToString("\n"))
    }
}

private fun viewNote(source: Player, entryName: String) {
    val entry = source.journal.getNote(entryName)
    if (entry != null) {
        source.displayToMe(entry.content)
    } else {
        source.displayToMe("Unable to find entry $entryName.")
    }
}
