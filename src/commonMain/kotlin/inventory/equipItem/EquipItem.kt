package inventory.equipItem

import core.events.EventListener
import core.events.EventManager
import core.history.display
import core.utility.asSubject
import core.utility.isAre
import explore.listen.addSoundEffect

class EquipItem : EventListener<EquipItemEvent>() {
    override suspend fun complete(event: EquipItemEvent) {
        if (!event.item.isWithinRangeOf(event.subject)) {
            event.subject.display{event.subject.asSubject(it) + " " + event.subject.isAre(it) + " too far away to equip ${event.item}."}
        } else {
            val body = event.subject.body
            val target = if (event.target != null) {
                body.equip(event.item, event.target)
            } else {
                body.equip(event.item)
            }
            EventManager.postEvent(ItemEquippedEvent(event.subject, event.item, target.toEquipTarget()))
            event.subject.addSoundEffect("Equipping", "the tightening of straps and muscle")
        }
    }
}
