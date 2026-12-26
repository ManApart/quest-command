package core.commands.commandEvent

import core.Player
import core.events.PlayerEvent

class CommandEvent(override val subject: Player, val command: String) : PlayerEvent
