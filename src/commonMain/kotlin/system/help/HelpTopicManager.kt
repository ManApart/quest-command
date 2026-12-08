package system.help

import building.ModManager
import core.DependencyInjector
import core.startupLog
import core.utility.Backer
import system.help.dsl.HelpTopicsCollection

object HelpTopicManager {
    private val allTopics = Backer(::loadTopics)
    private val groups = Backer(::loadGroups)
    private val topics = Backer(::loadTopicMap)

    suspend fun getTopics() = allTopics.get()
    suspend fun getGroups() = groups.get()
    suspend fun getTopic(topic: String) = topics.get()[topic.lowercase()]

    private suspend fun loadTopics(): List<HelpTopic> {
        startupLog("Loading Help Topics.")
        val topicsCollection = DependencyInjector.getImplementation(HelpTopicsCollection::class)
        return (topicsCollection.values() + ModManager.helpTopics).build()
    }

    private suspend fun loadGroups() = getTopics().groupBy { it.group.lowercase() }
    private suspend fun loadTopicMap() = getTopics().associateBy { it.topic.lowercase() }

    suspend fun reset() = allTopics.reset()
}