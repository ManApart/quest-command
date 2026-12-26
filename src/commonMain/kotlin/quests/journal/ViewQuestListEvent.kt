package quests.journal

import core.Player
import core.events.Event

class ViewQuestListEvent(val source: Player, val justActive: Boolean = false) : Event
