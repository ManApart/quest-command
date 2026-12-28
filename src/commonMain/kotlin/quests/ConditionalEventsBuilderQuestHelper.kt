package quests

import core.events.Event
import system.message.MessageEvent

fun <E : Event> ConditionalEventsBuilder<E, QuestInstance>.messageEvent(message: String) = event { _, q -> MessageEvent(q.player, message) }
