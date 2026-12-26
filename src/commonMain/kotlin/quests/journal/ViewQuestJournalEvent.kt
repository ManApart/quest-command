package quests.journal

import core.Player
import core.events.Event
import quests.QuestInstance

class ViewQuestJournalEvent(val source: Player, val quest: QuestInstance) : Event
