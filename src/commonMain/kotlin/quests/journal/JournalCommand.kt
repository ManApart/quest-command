package quests.journal

import core.Player
import core.commands.Command
import core.commands.respond
import core.events.EventManager
import core.history.displayToMe

/*
TODO
quest - alias for j quest
topic - alias for j topic
 */

class JournalCommand : Command() {
    override fun getAliases(): List<String> {
        return listOf("Quest", "Quests", "Journal", "Q", "j")
    }

    override fun getDescription(): String {
        return "View your active and completed Quests."
    }

    override fun getManual(): String {
        return """
	Quest active - View active Quests.
	Quest all - View all quests.
	Quest <quest> - View entries for a specific quest.
    Quest <quest> <stage> - View entry for that stage.
    Journal - View all topic entry ids.
    Journal tags - View tags for quests and topics.
    Journal topic <tag> - View entries with this tag (includes quest stage entries).
    Journal entry <entry> - View a specific entry.
""".trimIndent()
    }

    override fun getCategory() = listOf("Character")

    override suspend fun suggest(source: Player, keyword: String, args: List<String>): List<String> {
        return when {
            args.isEmpty() -> listOf("all", "active") + source.getQuests(true).map { it.recipe.name }
            else -> listOf()
        }
    }

    override suspend fun execute(source: Player, keyword: String, args: List<String>) {
        if (keyword in listOf("quest", "quests", "q")) doQuests(source, keyword, args) else doTopics(source, args)
    }

    fun doQuests(source: Player, keyword: String, args: List<String>) {
        when {
            args.isEmpty() && keyword == "quest" -> clarifyQuest(source)

            args.isEmpty() -> EventManager.postEvent(ViewQuestListEvent(source, justActive = true))
            args.size == 1 && args[0] == "active" -> EventManager.postEvent(ViewQuestListEvent(source, justActive = true))

            args.size == 1 && args[0] == "all" -> EventManager.postEvent(ViewQuestListEvent(source, justActive = false))

            args.size == 1 && args[0] == "quest" -> clarifyWhichQuest(source)

            else -> {
                val quest = source.getQuest(args.joinToString())
                if (quest != null) {
                    EventManager.postEvent(ViewQuestJournalEvent(source, quest))
                } else {
                    source.displayToMe("Couldn't find quest: ${args.joinToString(" ")}")
                }
            }
        }
    }

    fun doTopics(source: Player, args: List<String>) {
        when {
            args.isEmpty() -> EventManager.postEvent(ViewJournalTopicEvent(source, allEntries = true))

            args.first() == "tags" -> EventManager.postEvent(ViewJournalTopicEvent(source))

            args.size == 2 && args[0] == "topic" -> EventManager.postEvent(ViewJournalTopicEvent(source, tag = args[1]))

            args.size == 2 && args[0] == "entry" -> EventManager.postEvent(ViewJournalTopicEvent(source, entry = args[1]))

            else -> source.displayToMe(getManual())
        }
    }

    private fun clarifyQuest(source: Player) {
        source.respond({}) {
            message("Info about what type?")
            options("Active", "All", "Quest")
            command { "quest $it" }
        }
    }

    private fun clarifyWhichQuest(source: Player) {
        source.respond("You don't have any quests.") {
            message("Info about which quest?")
            optionsNamed(source.getQuests(true).map { it.recipe })
            command { "quest $it" }
        }
    }

}
