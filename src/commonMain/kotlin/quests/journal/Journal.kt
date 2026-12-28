package quests.journal

typealias QuestName = String
typealias Topic = String

//TODO - move help topic manager getting topics to here
data class Journal(
    val topics: MutableMap<Topic, JournalEntry> = mutableMapOf(),
    val questEntries: MutableMap<QuestName, List<QuestEntry>> = mutableMapOf()
) {
}