package time

import core.GameState
import core.events.EventListener
import core.history.displayToMe

class ViewTime : EventListener<ViewTimeEvent>() {

    override suspend fun complete(event: ViewTimeEvent) {
        event.subject.displayToMe(GameState.timeManager.getTimeString())
    }

}
