package system.help

import core.Player
import core.commands.Command
import core.events.Event

data class ViewHelpEvent(val source: Player, val commandGroups: Boolean = false, val commandManual: Command? = null, val args: List<String> = listOf()) : Event

data class ViewHelpTopicEvent(val source: Player, val topic: String? = null) : Event

data class ViewVersionEvent(val source: Player): Event