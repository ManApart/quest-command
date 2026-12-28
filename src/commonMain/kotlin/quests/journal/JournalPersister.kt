package quests.journal

import kotlinx.serialization.encodeToString
import system.mapper
import system.persistance.clean
import system.persistance.cleanPathToFile
import system.persistance.loadFromPath
import system.persistance.writeSave

private typealias Stage = Int

suspend fun persist(dataObject: Journal, path: String) {
    val prefix = clean(path, "journal")
    val saveName = cleanPathToFile("json", prefix)
    val jp = JournalP(dataObject)
    val data = mapper.encodeToString(jp)

    writeSave(path, saveName, data)
}

suspend fun load(path: String): Journal {
    val json: JournalP = loadFromPath(path)!!
    return json.parsed()
}

@kotlinx.serialization.Serializable
data class JournalP(
    val topics: Map<Topic, JournalEntryP>,
    val questEntries: Map<QuestName, Map<Stage, JournalEntryP>>
) {
    constructor(b: Journal) : this(
        b.getTopics().mapValues { (_, entry) -> JournalEntryP(entry) },
        b.getQuestEntries().mapValues { (_, entries) -> entries.toJournalP() }
    )

    fun parsed(): Journal {
        val topicsLoaded = topics.mapValues { (t, entry) -> JournalEntry(t, entry.content, entry.tags) }
        val entries = questEntries.mapValues { (quest, stages) -> stages.map { (stage, entry) -> QuestEntry(quest, stage, entry.content, entry.tags) }.toMutableList() }

        return Journal(topicsLoaded.toMutableMap(), entries.toMutableMap())
    }
}

@kotlinx.serialization.Serializable
data class JournalEntryP(val content: String, val tags: List<String> = emptyList()) {
    constructor(b: JournalEntry) : this(b.content, b.tags)
    constructor(b: QuestEntry) : this(b.content, b.tags)
}

private fun List<QuestEntry>.toJournalP() = associate { it.stage to JournalEntryP(it) }