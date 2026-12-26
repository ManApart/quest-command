package status.conditions

import core.events.EventListener
import core.history.display

class RemoveCondition : EventListener<RemoveConditionEvent>() {
    override suspend fun shouldExecute(event: RemoveConditionEvent): Boolean {
        return true
    }

    override suspend fun complete(event: RemoveConditionEvent) {
        if (event.source.soul.hasCondition(event.condition)) {
            event.source.soul.removeCondition(event.condition)
            if (!event.condition.silent) {
                event.source.display("${event.source.name} is no longer ${event.condition.name}.")
            }
        }
    }
}
