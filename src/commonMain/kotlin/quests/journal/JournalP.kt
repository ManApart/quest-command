package quests.journal

private typealias QuestName = String

//TODO
data class JournalP(val topics: List<JournalEntry>, val questEntries: Map<QuestName, Map<Int, List<QuestEntryP>>>) {
    constructor(b: Journal) : this(b.topics.values.toList(), mapOf())

    fun toJournal() = Journal(mapOf(), mapOf())
}


@kotlinx.serialization.Serializable
data class QuestEntryP(val content: String, val tags: List<String> = emptyList()) {
    constructor(b: QuestEntry) : this(b.content, b.tags)
}