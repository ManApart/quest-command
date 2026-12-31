package quests.journal

import core.Player
import core.commands.Command
import core.commands.respond
import core.events.EventManager
import core.history.displayToMe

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
    Journal - View all note ids.
    Journal tag - View tags for quests and notes.
    Journal tag <tag> - View notes with this tag (includes quest entries).
    Journal note <note> - View a specific note.
""".trimIndent()
    }

    override fun getCategory() = listOf("Character")

    private val questKeywords = listOf("quest", "quests", "q")

    override suspend fun suggest(source: Player, keyword: String, args: List<String>): List<String> {
        return when {
            keyword in questKeywords && args.isEmpty() -> listOf("all", "active") + source.getQuests(true).map { it.recipe.name }
            args.isEmpty() -> listOf("tag", "note")
            else -> listOf()
        }
    }

    override suspend fun execute(source: Player, keyword: String, args: List<String>) {
        if (keyword in questKeywords) doQuests(source, keyword, args) else doNotes(source, args)
    }

    fun doQuests(source: Player, keyword: String, args: List<String>) {
        when {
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

    fun doNotes(source: Player, args: List<String>) {
        when {
            args.isEmpty() -> EventManager.postEvent(ViewJournalNoteEvent(source, allNotes = true))

            args.first() == "tags" || args.first() == "tag" -> EventManager.postEvent(ViewJournalNoteEvent(source))

            args.size >= 2 && args[0] == "tag" -> EventManager.postEvent(ViewJournalNoteEvent(source, tag = args.drop(1).joinToString(" ")))

            args.size == 1 && (args[0] == "tag" || args[0] == "tag") -> EventManager.postEvent(ViewJournalNoteEvent(source))

            args.size >= 2 && args[0] == "note" -> EventManager.postEvent(ViewJournalNoteEvent(source, note = args.drop(1).joinToString(" ")))

            args.size == 1 && args[0] == "note" -> EventManager.postEvent(ViewJournalNoteEvent(source, allNotes = true))

            else -> source.displayToMe(getManual())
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
