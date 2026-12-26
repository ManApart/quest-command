package status.status

import core.Player
import core.events.PlayerEvent
import core.thing.Thing

class StatusEvent(override val subject: Player, val examined: Thing) : PlayerEvent
