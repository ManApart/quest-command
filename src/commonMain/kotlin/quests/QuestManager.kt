package quests

import building.ModManager
import core.DependencyInjector
import core.Player
import core.startupLog
import core.utility.NameSearchableList
import core.utility.lazyM

object QuestManager {
    var storyEvents by lazyM { loadStoryEvents() }
    var quests by lazyM { loadQuests() }

    private fun loadStoryEvents(): List<StoryEvent> {
        return emptyList()
    }

    private fun loadQuests(): NameSearchableList<Quest> {
        startupLog("Loading Quests.")
        return (DependencyInjector.getImplementation(QuestsCollection::class).values + ModManager.quests).map { it.build() }.let { NameSearchableList(it) }
    }

    fun createQuestInstances(source: Player, existing: List<QuestInstance>): List<QuestInstance> {
        val questMap = quests.map { (QuestInstance(source, it.name, it)) }.associateBy { it.recipe.name }.toMutableMap()

        existing.forEach { q -> questMap[q.recipe.name] = q }
        questMap.values.forEach { it.calculateListenedForEvents() }

        return questMap.values.toList()
    }

    fun reset() {
        storyEvents = loadStoryEvents()
        quests = loadQuests()
    }
}
