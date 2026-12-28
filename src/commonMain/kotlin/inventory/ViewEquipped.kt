package inventory

import core.events.EventListener
import core.history.displayToMe
import core.history.displayToOthers
import core.utility.asSubject
import core.utility.asSubjectPossessive
import core.utility.ifYouWord

class ViewEquipped : EventListener<ViewEquippedEvent>() {

    override suspend fun complete(event: ViewEquippedEvent) {

        with(event) {
            val body = target.body
            val items = body.getEquipped()
            val subj = target.asSubject(subject)
            if (items.isEmpty()) {
                val doesNot = target.ifYouWord(subject, "don't", "doesn't")
                subject.displayToMe("$subj $doesNot have anything equipped!")
            } else {
                val itemList = items.joinToString("\n\t") { "${it.name} equipped to ${body.getEquippedTarget(it)?.toEquipTarget() ?: "unknown"}" }
                val has = target.ifYouWord(this.subject, "have", "has")
                subject.displayToMe("$subj $has the following items equipped:\n\t$itemList")
            }
            subject.displayToOthers{"${subject.name} looks at ${target.asSubjectPossessive(it)} gear."}
        }
    }
}
