package quests.journal

import core.utility.putAbsent

typealias QuestName = String
typealias Topic = String

//TODO - move help topic manager getting topics to here
data class Journal(
    private val topics: MutableMap<Topic, JournalEntry> = mutableMapOf(),
    private val questEntries: MutableMap<QuestName, MutableList<QuestEntry>> = mutableMapOf()
) {
    fun getTopics() = topics.toMap()
    fun getQuestEntries() = questEntries.toMap()

    fun addQuestEntry(questName: String, stage: Int, content: String, tags: List<String> = emptyList()) {
        questEntries.putAbsent(questName, mutableListOf())
        questEntries[questName]?.add(QuestEntry(questName, stage, content, tags))
    }

    fun addTopic(topic: String, content: String, tags: List<String> = emptyList()) {
        topics[topic] = JournalEntry(topic, content, tags)
    }

}