package system.persistance.newGame

import core.Player
import core.events.PlayerEvent

class CreateNewGameEvent(override val source: Player, val saveName: String) : PlayerEvent
