package system.help

import building.ModManager
import core.DependencyInjector
import core.startupLog
import core.utility.Backer
import system.help.dsl.HelpTopicsCollection

object HelpTopicManager {
    private val topics = Backer(::loadTopics)
    suspend fun getTopics() = topics.get()

    private suspend fun loadTopics(): List<HelpTopic> {
        startupLog("Loading Help Topics.")
        val topicsCollection = DependencyInjector.getImplementation(HelpTopicsCollection::class)
        return (topicsCollection.values() + ModManager.helpTopics).build()
    }

    suspend fun reset() = topics.reset()
}