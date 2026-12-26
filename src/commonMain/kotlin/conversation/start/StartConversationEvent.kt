package conversation.start

import core.Player
import core.events.PlayerEvent
import core.thing.Thing

class StartConversationEvent(override val source: Player, val listener: Thing) : PlayerEvent
