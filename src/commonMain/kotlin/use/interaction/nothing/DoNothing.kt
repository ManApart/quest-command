package use.interaction.nothing

import core.events.EventListener
import core.history.display
import core.utility.asSubject
import core.utility.ifYouWord

class DoNothing : EventListener<NothingEvent>() {
    override suspend fun complete(event: NothingEvent) {
        with(event) {
            subject.display { "${subject.asSubject(it)} ${subject.ifYouWord(it, "do", "does")} nothing." }
        }
    }
}
