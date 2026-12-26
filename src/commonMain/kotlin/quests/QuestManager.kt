package quests

import building.ModManager
import core.DependencyInjector
import core.Player
import core.startupLog
import core.utility.NameSearchableList
import core.utility.lazyM

object QuestManager {
    var storyEvents by lazyM { loadStoryEvents() }
    var quests by lazyM { parseQuests(storyEvents) }

    private fun loadStoryEvents(): List<StoryEvent> {
        startupLog("Loading Story Events.")
        return (DependencyInjector.getImplementation(StoryEventsCollection::class).values + ModManager.quests).map { it.copy() }
    }

    fun createQuestInstances(source: Player, existing: List<QuestInstance>): List<QuestInstance> {
        val questMap = quests.map { (QuestInstance(source, it)) }.associateBy { it.recipe.name }.toMutableMap()

        existing.forEach { q -> questMap[q.recipe.name] = q }

        return questMap.values.toList()
    }

    fun reset() {
        storyEvents = loadStoryEvents()
        quests = parseQuests(storyEvents)
    }

    //TODO - delete / replace by quest builder
    private fun parseQuests(events: List<StoryEvent>): NameSearchableList<Quest> {
//        startupLog("Parsing Quests.")
//        val quests = mutableMapOf<String, Quest>()
//
//        events.forEach { event ->
//            if (!quests.containsKey(event.questName)) {
//                quests[event.questName] = Quest(event.questName)
//            }
//            quests[event.questName]?.addEvent(event)
//        }
//
//        quests.values.forEach {
//            it.initialize()
//        }
//
//        return NameSearchableList(quests.values.toList())
        return NameSearchableList()
    }


}
