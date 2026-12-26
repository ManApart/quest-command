package inventory.equipItem

import core.events.EventListener
import core.history.display

class ItemEquipped : EventListener<ItemEquippedEvent>() {
    override suspend fun complete(event: ItemEquippedEvent) {
       event.subject.display("${event.subject.name} equipped ${event.item.name} to ${event.target}.")
    }
}
