package quests.journal

import core.Player
import core.events.Event

class ViewJournalTopicEvent(val source: Player, val entry: String? = null, val tag: String? = null, val allEntries: Boolean? = null): Event