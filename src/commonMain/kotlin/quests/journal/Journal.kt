package quests.journal


//TODO - move help topic manager getting topics to here
data class Journal(val topics: MutableMap<String, JournalEntry> = mutableMapOf(), val questEntries: MutableMap<String, QuestEntry> = mutableMapOf()) {
}