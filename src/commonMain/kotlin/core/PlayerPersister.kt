package core

import core.thing.ThingP
import inventory.Inventory
import inventory.persist
import kotlinx.serialization.encodeToString
import quests.QuestInstance
import quests.journal.Journal
import quests.journal.persist
import quests.load
import quests.persist
import system.mapper
import system.persistance.clean
import system.persistance.cleanPathToFile
import system.persistance.writeSave
import traveling.location.Network

suspend fun persist(dataObject: Player, path: String) {
    val prefix = clean(path, dataObject.name)
    val saveName = cleanPathToFile("json", prefix)
    val playerP = PlayerP(dataObject)
    val data = mapper.encodeToString(playerP)

    writeSave(path, saveName, data)
    persist(dataObject.inventory, clean(prefix, "inventory"))
    core.body.persist(dataObject.thing.body, prefix)
    persist(dataObject.journal, path)
    persist(dataObject.getRawQuests(), prefix)
}

@kotlinx.serialization.Serializable
data class PlayerP(
    val thing: ThingP,
) {
    constructor(b: Player) : this(ThingP(b.thing))

    //TODO - load quests
    suspend fun parsed(playerName: String, path: String, parentLocation: Network? = null, inventory: Inventory, journal: Journal): Player {
        return Player(playerName, thing.parsed(path, parentLocation, inventory), journal)
    }
}
