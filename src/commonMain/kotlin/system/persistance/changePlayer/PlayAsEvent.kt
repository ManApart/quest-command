package system.persistance.changePlayer

import core.Player
import core.events.PlayerEvent

class PlayAsEvent(override val source: Player, val characterName: String) : PlayerEvent
