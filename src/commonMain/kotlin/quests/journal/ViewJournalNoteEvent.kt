package quests.journal

import core.Player
import core.events.Event

class ViewJournalNoteEvent(val source: Player, val note: String? = null, val tag: String? = null, val allNotes: Boolean? = null): Event
