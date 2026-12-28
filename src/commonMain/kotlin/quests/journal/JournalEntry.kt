package quests.journal

data class JournalEntry(val name: String, val content: String, val tags: List<String> = emptyList())