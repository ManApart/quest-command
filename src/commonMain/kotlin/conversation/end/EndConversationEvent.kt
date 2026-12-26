package conversation.end

import conversation.Conversation
import core.Player
import core.events.PlayerEvent

class EndConversationEvent(override val source: Player, val conversation: Conversation) : PlayerEvent
