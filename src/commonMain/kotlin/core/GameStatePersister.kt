package core

import core.properties.PropertiesP


@kotlinx.serialization.Serializable
data class GameStateP(
    val gameName: String,
    val characterNames: List<String> = emptyList(),
    val time: Long,
    val properties: PropertiesP = PropertiesP(),
    val aliases: Map<String, String> = emptyMap(),
) {
    constructor() : this(GameState.gameName, GameState.players.values.map { it.name }, GameState.timeManager.getTicks(), PropertiesP(GameState.properties), GameState.aliases)

    fun updateGameState(){
        GameState.gameName = gameName
        GameState.properties.replaceWith(properties.parsed())
        GameState.timeManager.setTime(time)
        GameState.aliases.clear()
        GameState.aliases.putAll(aliases)
    }
}
