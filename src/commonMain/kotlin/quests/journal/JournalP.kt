package quests.journal

data class JournalP(val topics: List<JournalTopic>, val questEntries: List<QuestEntry>) {
    constructor(b: Journal) : this(b.topics, b.questEntries.values.toList())

    fun toJournal() = Journal(topics, questEntries.associateBy { it.questName })
}
