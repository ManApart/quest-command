package quests.journal

@kotlinx.serialization.Serializable
data class QuestEntry(val questName: String, val stage: Int, val content: String)