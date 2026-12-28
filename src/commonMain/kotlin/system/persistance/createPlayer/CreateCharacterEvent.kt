package system.persistance.createPlayer

import core.Player
import core.events.PlayerEvent

class CreateCharacterEvent(override val subject: Player, val characterName: String) : PlayerEvent
