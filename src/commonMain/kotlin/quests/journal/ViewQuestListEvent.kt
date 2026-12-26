package quests.journal

import core.Player
import core.events.PlayerEvent

class ViewQuestListEvent(override val subject: Player, val justActive: Boolean = false) : PlayerEvent
