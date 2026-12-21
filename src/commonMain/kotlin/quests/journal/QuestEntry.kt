package quests.journal

data class QuestEntry(val questName: String, val stage: Int, val content: String, val tags: List<String> = emptyList())