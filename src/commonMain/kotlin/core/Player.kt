package core

import core.body.BodyPart
import core.thing.Thing
import quests.journal.Journal
import core.utility.NameSearchableList
import quests.QuestInstance
import quests.QuestManager
import traveling.location.Route

data class Player(
    val name: String,
    val thing: Thing,
) {
    //TODO - persist and load
    val journal: Journal = Journal()
    var compassRoute: Route? = null
    private var quests: List<QuestInstance> = emptyList()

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

    suspend fun getPerceivedThings() = location.getLocation().getThings(perceivedBy = thing)
    suspend fun getPerceivedThingNames() = getPerceivedThings().map { it.name }
    suspend fun getPerceivedParts(): List<BodyPart> {
        return getPerceivedThings().toList().filter { thing.perceives(it) }.flatMap { thing -> thing.body.parts }.toSet().toList()
    }

    suspend fun getPerceivedPartNames() = getPerceivedParts().toList().map { it.name }.toSet().toList()

    fun initQuests(existing: List<QuestInstance> = quests) {
        quests = QuestManager.createQuestInstances(this, existing)
    }

    fun getRawQuests() :List<QuestInstance> {
        if (quests.isEmpty()) initQuests()
        return quests
    }

    fun getQuests(includeComplete: Boolean = false): List<QuestInstance> {
        if (quests.isEmpty()) {
            quests = QuestManager.createQuestInstances(this, emptyList())
        }
        return if (includeComplete) quests.filter { q -> q.active || q.complete } else quests.filter { q -> q.active }
    }

    fun getQuest(name: String): QuestInstance? {
        return NameSearchableList(getQuests(true)).getOrNull(name)
    }
}
