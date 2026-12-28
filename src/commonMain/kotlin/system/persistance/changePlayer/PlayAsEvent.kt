package system.persistance.changePlayer

import core.Player
import core.events.PlayerEvent

class PlayAsEvent(override val subject: Player, val characterName: String) : PlayerEvent
