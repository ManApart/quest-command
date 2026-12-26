package core

import core.body.BodyPart
import core.thing.Thing
import quests.QuestInstance
import quests.QuestManager
import traveling.location.Route

data class Player(
    val name: String,
    val thing: Thing
) {
    var compassRoute: Route? = null

    override fun equals(other: Any?): Boolean {
        return other is Player && name == other.name
    }

    override fun hashCode(): Int {
        return name.length
    }

    fun isPlayer(): Boolean {
        return thing.isPlayer()
    }

    val soul get() = thing.soul
    val body get() = thing.body
    val properties get() = thing.properties
    val mind get() = thing.mind
    val ai get() = thing.mind.ai
    val inventory get() = thing.inventory
    val location get() = thing.location
    val position get() = thing.position

    //TODO - load these when we do persistance
    //On load fill in any NEW quests from manager
    private var quests: List<QuestInstance>? = null

    suspend fun getPerceivedThings() = location.getLocation().getThings(perceivedBy = thing)
    suspend fun getPerceivedThingNames() = getPerceivedThings().map { it.name }
    suspend fun getPerceivedParts(): List<BodyPart> {
        return getPerceivedThings().toList().filter { thing.perceives(it) }.flatMap { thing -> thing.body.parts }.toSet().toList()
    }

    suspend fun getPerceivedPartNames() = getPerceivedParts().toList().map { it.name }.toSet().toList()

    fun initQuests() {
        quests = QuestManager.createQuestInstances(this, quests ?: emptyList())
    }
    fun getQuests(includeComplete: Boolean = false): List<QuestInstance> {
        if (quests == null) {
            quests = QuestManager.createQuestInstances(this, emptyList())
        }
        val questList = if (includeComplete) quests?.filter { q -> q.active || q.complete } else quests?.filter { q -> q.active }
        return questList ?: emptyList()
    }

    fun getQuest(name: String): QuestInstance? {
        val questMap = getQuests(true).associateBy { it.recipe.name }
        return questMap[name.lowercase()]
    }
}
