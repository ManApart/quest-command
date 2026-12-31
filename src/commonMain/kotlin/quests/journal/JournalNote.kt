package quests.journal

data class JournalNote(val name: String, val content: String, val tags: List<String> = emptyList())
