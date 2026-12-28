package quests

//TODO - don't persist journal entries
import core.Player
import kotlinx.serialization.encodeToString
import system.mapper
import system.persistance.clean
import system.persistance.cleanPathToFile
import system.persistance.loadFromPath
import system.persistance.writeSave

suspend fun persist(dataObject: List<QuestInstance>, path: String) {
    val prefix = clean(path, "quests")
    val saveName = cleanPathToFile("json", prefix)
    val data = mapper.encodeToString(dataObject.map { QuestP(it) })
    writeSave(path, saveName, data)
}
suspend fun load(path: String, player: Player): List<QuestInstance> {
    val json: List<QuestP> = loadFromPath(path)!!
    return json.map { it.parsed(player) }
}

@kotlinx.serialization.Serializable
data class QuestP(
    val name: String,
    val stage: Int,
    val complete: Boolean,
    val active: Boolean,
    val completedStages: Set<Int> = emptySet(),
    val journalEntries: List<String> = emptyList(),
) {
    constructor(b: QuestInstance) : this(b.name, b.stage, b.complete, b.active, b.completedStages, b.getAllJournalEntries())

    fun parsed(player: Player): QuestInstance {
        val recipe = QuestManager.quests.getOrNull(name)!!
        return QuestInstance(player, name, recipe, stage).also {
            it.complete = complete
            it.active = active
            it.completedStages.addAll(completedStages)
            it.addAllEntries(journalEntries)
        }
    }
}
