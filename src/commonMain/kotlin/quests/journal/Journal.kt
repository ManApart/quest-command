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

    fun listEntryIds() : Set<String>{
        return topics.keys
    }

    fun listTags() : Set<String>{
        return (topics.values.flatMap { it.tags } + questEntries.values.flatMap { stage -> stage.flatMap { it.tags } }).toSet()
    }

    fun getEntry(topic: String) = topics[topic]

    fun getEntry(quest: String, stage: Int): QuestEntry? {
        return questEntries[quest]?.firstOrNull { it.stage == stage }
    }

    fun getEntriesByTag(tag: String): List<JournalEntry>{
        return topics.values.filter { it.tags.contains(tag.lowercase()) }
    }

    fun getQuestEntriesByTag(tag: String): List<QuestEntry>{
        return questEntries.values.flatMap { stages -> stages.filter { it.tags.contains(tag.lowercase()) }}
    }

    fun addQuestEntry(questName: String, stage: Int, content: String, tags: List<String> = emptyList()) {
        questEntries.putAbsent(questName, mutableListOf())
        questEntries[questName]?.add(QuestEntry(questName, stage, content, tags))
    }

    fun addTopic(topic: String, content: String, tags: List<String> = emptyList()) {
        topics[topic] = JournalEntry(topic, content, tags)
    }

}
