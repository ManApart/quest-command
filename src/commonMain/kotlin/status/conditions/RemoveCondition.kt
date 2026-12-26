package status.conditions

import core.events.EventListener
import core.history.display

class RemoveCondition : EventListener<RemoveConditionEvent>() {
    override suspend fun shouldExecute(event: RemoveConditionEvent): Boolean {
        return true
    }

    override suspend fun complete(event: RemoveConditionEvent) {
        if (event.subject.soul.hasCondition(event.condition)) {
            event.subject.soul.removeCondition(event.condition)
            if (!event.condition.silent) {
                event.subject.display("${event.subject.name} is no longer ${event.condition.name}.")
            }
        }
    }
}
