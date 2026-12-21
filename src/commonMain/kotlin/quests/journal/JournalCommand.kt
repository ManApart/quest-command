package quests.journal

import core.Player
import core.commands.Command
import core.commands.respond
import core.events.EventManager
import core.history.displayToMe
import quests.QuestManager

/*
quest - alias for j quest
topic - alias for j topic
j quest - view active
j quest all - view all
j quest <quest> - view entries
j quest <quest> <stage> - view entries for stage
j topic - view entry tags
j topic <topic> - view entries with this tag
j entry <entry> - view a specific entry

 */

class JournalCommand : Command() {
    override fun getAliases(): List<String> {
        return listOf("Quest", "Quests", "Journal", "Q")
    }

    override fun getDescription(): String {
        return "View your active and completed Quests."
    }

    override fun getManual(): String {
        return """
	Quest active - View active Quests.
	Quest all - View all quests.
	Quest <quest> - View entries for a specific quest."""
    }

    override fun getCategory(): List<String> {
        return listOf("Character")
    }

    override suspend fun suggest(source: Player, keyword: String, args: List<String>): List<String> {
        return when{
            args.isEmpty() -> listOf("all", "active") + QuestManager.getAllPlayerQuests().map { it.name }
            else -> listOf()
        }
    }

    override suspend fun execute(source: Player, keyword: String, args: List<String>) {
        when {
            args.isEmpty() && keyword == "Quest" -> clarifyQuest(source)

            args.isEmpty() -> EventManager.postEvent(ViewQuestListEvent(source.thing, justActive = true))
            args.size == 1 && args[0] == "active" -> EventManager.postEvent(ViewQuestListEvent(source.thing, justActive = true))

            args.size == 1 && args[0] == "all" -> EventManager.postEvent(ViewQuestListEvent(source.thing, justActive = false))

            args.size == 1 && args[0] == "quest" -> clarifyWhichQuest(source)

            else -> {
                val quest = QuestManager.quests.getOrNull(args.joinToString())
                if (quest != null) {
                    EventManager.postEvent(ViewQuestJournalEvent(source.thing, quest))
                } else {
                    source.displayToMe("Couldn't find quest: ${args.joinToString(" ")}")
                }
            }
        }
    }

    private fun clarifyQuest(source: Player) {
        source.respond({}) {
            message("Info about what type?")
            options("Active", "All", "Quest")
            command { "quest $it" }
        }
    }

    private suspend fun clarifyWhichQuest(source: Player) {
        source.respond("You don't have any quests.") {
            message("Info about which quest?")
            optionsNamed(QuestManager.getAllPlayerQuests())
            command { "quest $it" }
        }
    }

}


