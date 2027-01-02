package system.persistance

import LocalForage.config
import LocalForageConfig
import core.*
import core.GameStateStrings.AUTO_LOAD
import core.GameStateStrings.LAST_SAVE_GAME_NAME
import core.GameStateStrings.SKIP_SAVE_STATS
import core.commands.CommandParsers
import core.history.GameLogger
import core.history.SessionHistory
import core.properties.Properties
import core.properties.PropertiesP
import getForage
import getForageKeys
import inventory.Inventory
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import quests.QuestManager
import quests.load
import setForages
import system.mapper
import traveling.location.Network
import traveling.location.location.LocationManager
import traveling.location.network.NOWHERE_NODE

fun createDB() {
    config(LocalForageConfig("quest-command"))
}

private val saveUpdates = mutableMapOf<String, String?>()

actual class File actual constructor(pathIn: String) {
    actual val path = pathIn
    actual val nameWithoutExtension: String = pathIn.substringAfterLast("/").replace(".json", "")
    val pathWithoutExtension: String = pathIn.replace(".json", "")

    actual suspend fun readText(): String {
        return getForage(path) ?: ""
    }

    suspend fun exists(): Boolean {
        return getForage(path) as String? != null
    }

}

actual suspend fun getGameNames(): List<String> {
    return getFolders(getSaveFolder()).map { it.nameWithoutExtension }
}

actual suspend fun getCharacterSaves(gameName: String): List<String> {
    return getFiles(clean(getSaveFolder(), gameName))
        .map { it.nameWithoutExtension }
        .filter { !ignoredGameSaveNames.contains(it) }
}

actual suspend inline fun <reified T> loadFromPath(path: String): T? {
    val file = File(path)
    return if (file.exists()) {
        mapper.decodeFromString(file.readText())
    } else null
}

actual suspend fun save(rawGameName: String) {
    val gameName = cleanPathPart(rawGameName)
    val gamePath = clean(getSaveFolder(), gameName)
    saveSessionStats()
    GameState.players.values.forEach {
        persist(it, gamePath)
    }
    LocationManager.getNetworks().forEach { save(gamePath, it) }
    saveGameState(gamePath)
    saveTopLevelMetadata(gameName)
    saveFlush()
}

private suspend fun saveSessionStats() {
    if (!GameState.properties.values.getBoolean(SKIP_SAVE_STATS)) {
        SessionHistory.saveSessionStats()
    }
}

private suspend fun saveGameState(path: String) {
    val gameStateSaveName = cleanPathToFile(".json", path, "gameState")
    val json = mapper.encodeToString(GameStateP())
    writeSave(path, gameStateSaveName, json)
}

private suspend fun saveTopLevelMetadata(gameName: String) {
    val gameMetaData = Properties()
    gameMetaData.values.put(LAST_SAVE_GAME_NAME, gameName)
    gameMetaData.values.put(AUTO_LOAD, GameState.properties.values.getBoolean(AUTO_LOAD))
    val json = mapper.encodeToString(PropertiesP(gameMetaData))
    writeSave(getSaveFolder(), cleanPathToFile(".json", getSaveFolder(), "games"), json)
}

actual suspend fun save(gameName: String, network: Network) {
    network.getLocationNodes()
        .filter { it.hasLoadedLocation() && it != NOWHERE_NODE }
        .forEach {
            val path = clean(gameName, network.name)
            traveling.location.location.persist(it.getLocation(), path)
            it.loadPath = cleanPathToFile(".json", path, it.name)
            it.flushLocation()
        }
}

actual suspend fun loadGame(gameName: String) {
    val gameStateData: GameStateP = loadFromPath(cleanPathToFile(".json", getSaveFolder(), gameName, "gameState"))!!
    gameStateData.updateGameState()
    LocationManager.getNetworks().forEach { network ->
        val path = clean(getSaveFolder(), gameName, cleanPathPart(network.name))
        getFiles(path).forEach {
            network.getLocationNode(it.nameWithoutExtension).apply {
                flushLocation()
                loadPath = it.path
            }
        }
    }
    GameLogger.stopTracking(GameState.player)
    val newPlayers = gameStateData.characterNames.map { name ->
        loadCharacter(gameName, name, name)
    }
    GameState.players.clear()
    newPlayers.forEach {
        GameState.putPlayer(it)
        it.location.getLocation().addThing(it.thing)
    }
    GameState.player = newPlayers.first()
    GameLogger.reset()
    CommandParsers.reset()
    GameManager.playing = true
}

actual suspend fun loadCharacter(gameName: String, saveName: String, playerName: String): Player {
    val path = cleanPathToFile(".json", getSaveFolder(), gameName, saveName)
    val json: PlayerP = loadFromPath(path)!!
    val inventory = inventory.load(clean(path.removeSuffix(".json"), "inventory"))
    val journal = quests.journal.load(clean(path.removeSuffix(".json")))
    return json.parsed(playerName, path, null, inventory, journal).also {
        val quests = load(cleanPathToFile("json", path.removeSuffix(".json"), "quests"), it)
        it.initQuests(quests)
    }
}

actual suspend fun getGamesMetaData(): Properties {
    val props: PropertiesP? = loadFromPath(cleanPathToFile(".json", getSaveFolder(), "games"))
    return props?.parsed() ?: Properties()
}

actual suspend fun writeSave(directoryName: String, saveName: String, json: String) {
    saveUpdates[saveName] = json
}

actual suspend fun getFiles(path: String, ignoredFileNames: List<String>): List<File> {
    val depth = path.count { it == '/' }.let { if (path.endsWith("/")) it else it + 1 }
    return getForageKeys().filter {
        it.startsWith(path)
                && it.endsWith(".json")
                && depth == it.count { c -> c == '/' }
                && ignoredFileNames.none { ignored -> it.endsWith(ignored) }
    }.map { File(it) }
}

private suspend fun getFolders(path: String, ignoredFileNames: List<String> = listOf()): List<File> {
    return getForageKeys()
        .asSequence()
        .filter { it.startsWith(path) }
        .map { it.substring(0, it.indexOf("/", path.length + 1)) }
        .toSet()
        .filter { folder -> folder != path && folder.isNotBlank() && ignoredFileNames.none { folder.endsWith(it) } }
        .map { File(it) }
        .toList()
}

suspend fun saveFlush() {
    setForages(saveUpdates)
    saveUpdates.clear()
}

actual suspend fun clearFolder(path: String) {
    getForageKeys().filter { it.startsWith(path) }.forEach { saveUpdates[it] = null }
}
