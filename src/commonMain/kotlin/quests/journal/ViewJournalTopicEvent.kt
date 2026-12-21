package quests.journal

import core.Player
import core.events.Event

class ViewJournalTopicEvent(val source: Player, val entry: String? = null, val topic: String? = null): Event