package status.conditions

import core.events.EventListener
import core.history.display

class AddCondition : EventListener<AddConditionEvent>() {
    override suspend fun shouldExecute(event: AddConditionEvent): Boolean {
        return true
    }

    override suspend fun complete(event: AddConditionEvent) {
        event.source.soul.addNewCondition(event.condition)
        if (!event.silent) {
            event.source.display("${event.source.name} is now ${event.condition.name}")
        }
    }
}
