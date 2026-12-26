package conversation.dialogue

import conversation.Conversation
import conversation.parsing.SentenceParser
import core.events.ThingEvent
import core.thing.Thing

class DialogueEvent(override val subject: Thing, val conversation: Conversation, val line: String) : ThingEvent {
    suspend fun parsed(): ParsedDialogue? {
        return ((SentenceParser(subject, conversation.getLatestListener(), line))).getParsedDialogue()
    }
    //TODO
//    val parsed: ParsedDialogue? by lazy { ((SentenceParser(speaker, conversation.getLatestListener(), line))).getParsedDialogue() }

    override fun toString(): String {
        return line
    }
}
