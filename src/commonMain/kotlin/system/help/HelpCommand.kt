package system.help

import core.Player
import core.commands.Command
import core.commands.CommandParsers
import core.commands.respond
import core.events.EventManager

class HelpCommand : Command() {

    override fun getAliases(): List<String> {
        return listOf("Help", "h")
    }

    //TODO - remove journal stuff
    override fun getDescription(): String {

        return """
        Help:
            Help All - Return general help.
            Help Commands - Return a list of other types of commands that can be called.
            Help Commands extended - Return a list of commands and all their aliases.
            Help <Command Group> - Return the list of commands within a group of commands.
            Help <Command> - Return the manual for that command.
            Help topics - List additional help topics.
            Help topic <topic> - View a help topic.
            Help version - View the current commit.
        Notes:
            Names in brackets are params. EX: 'Travel <location>' should be typed as 'Travel Kanbara'.
            Words that start with a * are optional.
            Commands that end with X are not yet implemented.
        """.trimIndent()
    }

    override fun getManual(): String {
        return getDescription()
    }

    override fun getCategory(): List<String> {
        return listOf("System")
    }

    override suspend fun suggest(source: Player, keyword: String, args: List<String>): List<String> {
        return when{
            args.isEmpty() -> listOf("All", "Commands", "Topics") + getCommandGroups() + getCommandGroups().flatMap { group -> getCommands(group).map { it.name } }
            args.last() == "commands"  -> listOf("Extended")
            args.last() == "topics" -> HelpTopicManager.getTopics().map { it.topic }
            else -> listOf()
        }
    }

    override suspend fun execute(source: Player, keyword: String, args: List<String>) {
        val argsArray = args.toTypedArray()
        when {
            args.isEmpty() && keyword == "help" -> clarifyHelp(source)
            args.isEmpty() -> EventManager.postEvent(ViewHelpEvent(source))

            args.size == 1 && args[0] == "version" -> EventManager.postEvent(ViewVersionEvent(source))

                args.size == 1 && args[0] == "commands" -> EventManager.postEvent(
                ViewHelpEvent(
                    source,
                    commandGroups = true
                )
            )
            args.size == 2 && argsArray.contentEquals(arrayOf("commands", "extended")) -> EventManager.postEvent(
                ViewHelpEvent(source, commandGroups = true, args = listOf("all"))
            )

            args.size == 2 && argsArray.contentEquals(arrayOf("command", "group")) -> clarifyCommandGroupHelp(source)

            args.size == 1 && args[0] == "topics" -> EventManager.postEvent(ViewHelpTopicEvent(source))

            args.size == 2 && args[0] == "topic" -> EventManager.postEvent(ViewHelpTopicEvent(source, args[1]))

            args.size == 1 && args[0] == "command" -> clarifyCommandFromGroupHelp(source)
            args.size == 2 && args[0] == "command" -> clarifyCommandHelp(source, args[1])

            isCommand(args) -> EventManager.postEvent(
                ViewHelpEvent(
                    source,
                    commandManual = CommandParsers.findCommand(args[0])
                )
            )
            isCommandGroup(args) -> EventManager.postEvent(ViewHelpEvent(source, commandGroups = true, args = args))

            else -> EventManager.postEvent(ViewHelpEvent(source))
        }
    }

    private fun clarifyHelp(source: Player) {
        source.respond({}) {
            message("Help about what?")
            displayedOptions(
                "General Help",
                "List Commands",
                "List Commands (extended)",
                "A Command Group",
                "A Command",
                "Topics"
            )
            options("help All", "help Commands", "help Commands extended", "help Command Group", "help Command", "help Topics")
        }
    }

    private fun clarifyCommandGroupHelp(source: Player) {
        source.respond({}) {
            message("Help about which command group?")
            options(getCommandGroups())
            command { "help $it" }
        }
    }

    private fun clarifyCommandFromGroupHelp(source: Player) {
        source.respond({}) {
            message("Help about a command from which command group?")
            options(getCommandGroups())
            command { "help command $it" }
        }
    }

    private fun clarifyCommandHelp(source: Player, group: String) {
        val commands = getCommands(group)
        source.respond({ clarifyCommandFromGroupHelp(source) }) {
            message("Help about what command?")
            options(commands.map { it.name })
            command { "help $it" }
        }
    }

}