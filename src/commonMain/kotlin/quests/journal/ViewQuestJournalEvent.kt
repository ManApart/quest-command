package quests.journal

import core.Player
import core.events.PlayerEvent
import quests.QuestInstance

class ViewQuestJournalEvent(override val subject: Player, val quest: QuestInstance, val stage: Int? = null) : PlayerEvent
