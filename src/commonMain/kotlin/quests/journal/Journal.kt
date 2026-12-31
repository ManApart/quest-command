package quests.journal

import core.utility.putAbsent

typealias QuestName = String
typealias Note = String

data class Journal(
    private val notes: MutableMap<Note, JournalNote> = mutableMapOf(),
    private val questEntries: MutableMap<QuestName, MutableList<QuestEntry>> = mutableMapOf()
) {
    fun getNotes() = notes.toMap()
    fun getQuestEntries() = questEntries.toMap()

    fun listNoteIds() : Set<String>{
        return notes.keys
    }

    fun listTags() : Set<String>{
        return (notes.values.flatMap { it.tags } + questEntries.values.flatMap { stage -> stage.flatMap { it.tags } }).toSet()
    }

    fun getNote(topic: String) = notes[topic.lowercase()]

    fun getEntry(quest: String, stage: Int): QuestEntry? {
        return questEntries[quest.lowercase()]?.firstOrNull { it.stage == stage }
    }

    fun getNotesByTag(tag: String): List<JournalNote>{
        return notes.values.filter { it.tags.contains(tag.lowercase()) }
    }

    fun getQuestEntriesByTag(tag: String): List<QuestEntry>{
        return questEntries.values.flatMap { stages -> stages.filter { it.tags.contains(tag.lowercase()) }}
    }

    fun addQuestEntry(questName: String, stage: Int, content: String, tags: List<String> = emptyList()) {
        questEntries.putAbsent(questName.lowercase(), mutableListOf())
        questEntries[questName.lowercase()]?.add(QuestEntry(questName, stage, content, tags))
    }

    fun addNote(note: String, content: String, tags: List<String> = emptyList()) {
        notes[note.lowercase()] = JournalNote(note, content, tags)
    }

}
