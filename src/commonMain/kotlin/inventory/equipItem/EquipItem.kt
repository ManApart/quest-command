package inventory.equipItem

import core.events.EventListener
import core.events.EventManager
import core.history.display
import core.utility.asSubject
import core.utility.isAre
import explore.listen.addSoundEffect

class EquipItem : EventListener<EquipItemEvent>() {
    override suspend fun complete(event: EquipItemEvent) {
        if (!event.item.isWithinRangeOf(event.source)) {
            event.source.display{event.source.asSubject(it) + " " + event.source.isAre(it) + " too far away to equip ${event.item}."}
        } else {
            val body = event.source.body
            val target = if (event.target != null) {
                body.equip(event.item, event.target)
            } else {
                body.equip(event.item)
            }
            EventManager.postEvent(ItemEquippedEvent(event.source, event.item, target.toEquipTarget()))
            event.source.addSoundEffect("Equipping", "the tightening of straps and muscle")
        }
    }
}
