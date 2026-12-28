package status.statChanged

import core.events.EventListener
import core.history.displayToMe
import status.stat.AttributeStrings.HEALTH
import status.stat.AttributeStrings.STAMINA

class PlayerStatMaxed : EventListener<StatMaxedEvent>() {
    override suspend fun shouldExecute(event: StatMaxedEvent): Boolean {
        return event.subject.isPlayer()
    }

    override suspend fun complete(event: StatMaxedEvent) {
        when (event.stat.lowercase()){
            HEALTH.lowercase() -> event.subject.displayToMe("You feel the fullness of life beating in your bosom.")
            STAMINA.lowercase() -> event.subject.displayToMe("You feel totally energized.")
        }
    }
}
