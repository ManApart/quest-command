package inventory

import core.Player
import core.events.PlayerEvent
import core.thing.Thing

data class ViewEquippedEvent(override val subject: Player, val target: Thing) : PlayerEvent
