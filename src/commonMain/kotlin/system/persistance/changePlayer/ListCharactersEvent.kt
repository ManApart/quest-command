package system.persistance.changePlayer

import core.Player
import core.events.PlayerEvent

class ListCharactersEvent(override val subject: Player) : PlayerEvent
