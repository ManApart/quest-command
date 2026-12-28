package quests

import core.utility.Named

class Quest(override val name: String, val questStages: Map<Int, QuestStage>) : Named {

    fun stagesToListenFor(atStage: Int, completed: Set<Int>): List<QuestStage> {
        return questStages.values.filter { it.canBeListenedFor(atStage, completed) }
    }
}
