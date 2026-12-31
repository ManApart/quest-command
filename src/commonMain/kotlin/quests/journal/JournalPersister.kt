package quests.journal

import kotlinx.serialization.encodeToString
import system.mapper
import system.persistance.clean
import system.persistance.cleanPathToFile
import system.persistance.loadFromPath
import system.persistance.writeSave

private typealias Stage = Int

suspend fun persist(dataObject: Journal, path: String) {
    val jp = JournalP(dataObject)
    val noteName = cleanPathToFile("json", clean(path, "journalTopics"))
    val notes = mapper.encodeToString(jp.notes)
    writeSave(path, noteName, notes)

    val questEntriesName = cleanPathToFile("json", clean(path, "journalQuests"))
    val questEntries = mapper.encodeToString(jp.questEntries)
    writeSave(path, questEntriesName, questEntries)
}

suspend fun load(path: String): Journal {
    val topicName = cleanPathToFile("json", clean(path, "journalTopics"))
    val topics: Map<Note, JournalEntryP> = loadFromPath(topicName)!!
    val questEntriesName = cleanPathToFile("json", clean(path, "journalQuests"))
    val questEntries: Map<QuestName, Map<Stage, JournalEntryP>> = loadFromPath(questEntriesName)!!
    return JournalP(topics, questEntries).parsed()
}

@kotlinx.serialization.Serializable
data class JournalP(
    val notes: Map<Note, JournalEntryP>,
    val questEntries: Map<QuestName, Map<Stage, JournalEntryP>>
) {
    constructor(b: Journal) : this(
        b.getNotes().mapValues { (_, entry) -> JournalEntryP(entry) },
        b.getQuestEntries().mapValues { (_, entries) -> entries.toJournalP() }
    )

    fun parsed(): Journal {
        val notesLoaded = notes.mapValues { (t, entry) -> JournalNote(t, entry.content, entry.tags) }
        val entries = questEntries.mapValues { (quest, stages) -> stages.map { (stage, entry) -> QuestEntry(quest, stage, entry.content, entry.tags) }.toMutableList() }

        return Journal(notesLoaded.toMutableMap(), entries.toMutableMap())
    }
}

@kotlinx.serialization.Serializable
data class JournalEntryP(val content: String, val tags: List<String> = emptyList()) {
    constructor(b: JournalNote) : this(b.content, b.tags)
    constructor(b: QuestEntry) : this(b.content, b.tags)
}

private fun List<QuestEntry>.toJournalP() = associate { it.stage to JournalEntryP(it) }
