package quests.journal

@kotlinx.serialization.Serializable
data class JournalTopic(val group: String, val topic: String, val content: String)