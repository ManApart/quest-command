package quests.journal

import core.Player
import core.events.PlayerEvent

data class JournalTopicEvent(override val subject: Player, val id: String, val content: String, val tags: List<String> = emptyList()): PlayerEvent