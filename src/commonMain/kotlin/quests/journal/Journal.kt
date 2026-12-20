package quests.journal

//TODO - move help topic manager getting topics to here
data class Journal(val topics: List<JournalTopic>, val questEntries: Map<String, QuestEntry>) {
}