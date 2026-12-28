package system.help

import core.Player
import core.commands.Command
import core.events.PlayerEvent

data class ViewHelpEvent(override val subject: Player, val commandGroups: Boolean = false, val commandManual: Command? = null, val args: List<String> = listOf()) : PlayerEvent

data class ViewHelpTopicEvent(override val subject: Player, val topic: String? = null) : PlayerEvent

data class ViewVersionEvent(override val subject: Player): PlayerEvent
