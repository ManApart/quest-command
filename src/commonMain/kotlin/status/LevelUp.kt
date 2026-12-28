package status

import core.events.EventListener
import core.history.displayToMe

class LevelUp : EventListener<LevelUpEvent>() {
    override suspend fun shouldExecute(event: LevelUpEvent): Boolean {
        return event.subject.isPlayer()
    }

    override suspend fun complete(event: LevelUpEvent) {
        event.subject.displayToMe("${event.leveledStat.name} leveled up to ${event.level}.")
    }
}
