package quests.journal

import core.Player
import core.events.Event

class ViewJournalQuestEvent(val source: Player, val quest: String? = null, val stage: Int? = null): Event