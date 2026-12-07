package core

import core.GameStateStrings.AUTO_LOAD
import core.GameStateStrings.CLI_MERMAID_ENGINE
import core.GameStateStrings.CLI_MERMAID_ENGINE_DEFAULT
import core.GameStateStrings.LAST_SAVE_GAME_NAME
import core.GameStateStrings.PRINT_WITHOUT_FLUSH
import core.GameStateStrings.SKIP_SAVE_STATS
import core.GameStateStrings.TEST_MODE
import core.GameStateStrings.TEST_SAVE_FOLDER
import core.commands.CommandParsers
import core.events.EventManager
import core.history.GameLogger
import core.properties.ValueStrings.CAPACITY
import core.thing.Thing
import core.thing.item.ItemManager
import core.thing.thing
import quests.QuestManager
import status.stat.AttributeStrings.AGILITY
import status.stat.AttributeStrings.FOCUS
import status.stat.AttributeStrings.HEALTH
import status.stat.AttributeStrings.PERCEPTION
import status.stat.AttributeStrings.STAMINA
import status.stat.AttributeStrings.STRENGTH
import status.stat.AttributeStrings.WISDOM
import status.stat.SkillStrings.CLIMBING
import status.stat.SkillStrings.COOKING
import status.stat.SkillStrings.CRAFTSMANSHIP
import status.stat.SkillStrings.SMITHING
import system.debug.DebugType
import system.persistance.getGameNames
import system.persistance.getGamesMetaData
import system.persistance.loading.LoadEvent
import system.startup.GameStartEvent
import traveling.arrive.ArriveEvent
import traveling.location.location.LocationManager
import traveling.location.location.LocationPoint
import traveling.location.network.LocationNode
import traveling.location.network.NetworkStrings.PLAYER_START_LOCATION
import traveling.location.network.NetworkStrings.PLAYER_START_NETWORK

object GameManager {
    var playing = false

    suspend fun newOrLoadGame() {
        val gameMetaData = getGamesMetaData()
        if (gameMetaData.values.getBoolean(AUTO_LOAD) && getGameNames().isNotEmpty()) {
            val saveName = gameMetaData.values.getString(LAST_SAVE_GAME_NAME, getGameNames().first())
            EventManager.postEvent(LoadEvent(GameState.player, saveName))
        } else {
            newGame()
        }
    }

    suspend fun newGame(gameName: String = "Kanbara", playerName: String = "Player", testing: Boolean = false) {
        startupLog("Creating New Game.")
        //Set initial time to day
        GameState.timeManager.setTime(50)

        QuestManager.reset()
        LocationManager.reset()
        EventManager.reset()

        GameState.reset()
        setDefaultProperties(testing)
        GameState.gameName = gameName
        val player = newPlayer(playerName)
        GameState.putPlayer(player, true)
        CommandParsers.reset()
        GameLogger.reset()

        giveStartingItems(player.thing)
        EventManager.postEvent(ArriveEvent(player.thing, destination = LocationPoint(player.thing.location), method = "wake"))
        playing = true
        EventManager.postEvent(GameStartEvent())
    }

    private fun setDefaultProperties(testing: Boolean) {
//        GameState.putDebug(DebugType.VERBOSE_AI, true)
//        GameState.properties.values.put(DEBUG_PACKAGE, AIPackageKeys.PEASANT)
//        GameState.putDebug(DebugType.CLARITY, true)

        GameState.properties.values.put(AUTO_LOAD, !testing)
        GameState.putDebug(DebugType.POLL_CONNECTION, !testing)
        GameState.properties.values.put(TEST_SAVE_FOLDER, testing)
        GameState.properties.values.put(TEST_MODE, testing)
        GameState.properties.values.put(SKIP_SAVE_STATS, testing)
        GameState.properties.values.put(PRINT_WITHOUT_FLUSH, testing)
        GameState.putDebug(DebugType.VERBOSE_TIME, testing)
        GameState.putDebug(DebugType.VERBOSE_WEATHER, testing)
        GameState.putDebug(DebugType.SHOW_PROMPT, true)
    }

    suspend fun newPlayer(
        name: String = "Player",
        description: String = "Our Hero!",
        body: String = "Human",
        location: LocationNode = LocationManager.getNetwork(PLAYER_START_NETWORK).findLocation(PLAYER_START_LOCATION)
    ): Player {
        val player = thing(name){
            description(description)
            playerAI()
            body(body)
            location(location)
            props {
                value(CAPACITY, 10)
            }
        }.build()

        with(player.soul) {
            addStat(HEALTH, 1, 10, 1)
            addStat(PERCEPTION, 1, 1, 1)
            addStat(STAMINA, 1, 100, 1)
            addStat(FOCUS, 1, 100, 1)
            addStat(STRENGTH, 1, 1, 1)
            addStat(WISDOM, 1, 1, 1)
            addStat(CLIMBING, 1)
            addStat(AGILITY, 1)
            addStat(COOKING, 1)
            addStat(SMITHING, 1)
            addStat(CRAFTSMANSHIP, 1)
        }

        with(player.properties.tags) {
            add("Open")
            add("Container")
            add("Creature")
        }

        return Player(name, player)
    }

    suspend fun giveStartingItems(player: Thing) {
        val inventory = player.inventory
        val body = player.body
        listOf("Brown Pants", "Old Shirt", "Rusty Dagger", "Small Pouch").forEach {
            val item = ItemManager.getItem(it)
            player.add(item)
            if (!body.isEquipped(item)) {
                body.equip(item)
            }
        }
        val pouch = inventory.getItem("Small Pouch")!!
        listOf("Apple").forEach {
            val item = ItemManager.getItem(it)
            pouch.add(item)
        }
    }

}
