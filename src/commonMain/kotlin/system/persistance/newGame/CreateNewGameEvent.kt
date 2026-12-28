package system.persistance.newGame

import core.Player
import core.events.PlayerEvent

class CreateNewGameEvent(override val subject: Player, val saveName: String) : PlayerEvent
