@file:JvmName("QuestCommand")

import building.loadMods
import core.GameManager
import core.GameState
import core.commands.CommandParsers
import core.events.EventManager
import core.history.TerminalPrinter
import kotlinx.coroutines.runBlocking

fun main(args: Array<String>) {
    runBlocking {
        loadMods()
        GameManager.newOrLoadGame()
        EventManager.processEvents()
        val flags = args.filter { it.startsWith("-") }.map { it.replace("-", "") }
        val initialCommand = args.filter { !it.startsWith("-") }.takeIf { it.isNotEmpty() }?.joinToString(" ")
        if (flags.contains("windowed")) {
            runInGui(initialCommand)
        } else {
            runInTerminal(initialCommand)
        }
    }
}

private suspend fun runInTerminal(initialCommand: String?) {
    CommandParsers.parseInitialCommand(GameState.player)
    TerminalPrinter.print(GameState.player)
    initialCommand?.let {
        CommandParsers.parseCommand(GameState.player, it)
        TerminalPrinter.print(GameState.player)
    }
    while (GameManager.playing) {
        CommandParsers.parseCommand(GameState.player, readlnOrNull() ?: "")
        TerminalPrinter.print(GameState.player)
    }
}