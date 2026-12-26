package inventory.unEquipItem

import core.events.EventListener
import core.events.EventManager
import core.history.display

class UnEquipItem : EventListener<UnEquipItemEvent>() {
    override suspend fun complete(event: UnEquipItemEvent) {
        val target = event.subject.body.getEquippedTarget(event.item)
        if (target == null) {
            event.subject.display("${event.item} does not seem to be equipped.")
        } else {
            event.subject.body.unEquip(event.item)
            EventManager.postEvent(ItemUnEquippedEvent(event.subject, event.item, target.toEquipTarget()))
        }
    }
}
