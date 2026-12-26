package inventory.pickupItem

import core.events.EventListener
import core.history.display
import core.utility.asSubject

class ItemPickedUp : EventListener<ItemPickedUpEvent>() {
    override suspend fun complete(event: ItemPickedUpEvent) {
        if (!event.silent) {
            event.subject.display { listener -> "${event.subject.asSubject(listener)} picked up ${event.item.name}." }
        }
        if (event.subject.canConsume(event)) {
            event.subject.consume(event)
        }
    }
}
