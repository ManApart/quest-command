package inventory.dropItem

import core.events.EventListener
import core.history.display
import core.thing.Thing
import core.utility.asSubject
import explore.listen.addSoundEffect
import traveling.position.Vector
import traveling.position.isOn

class ItemDropped : EventListener<ItemDroppedEvent>() {
    override suspend fun complete(event: ItemDroppedEvent) {
        if (!event.silent) {
            event.subject.display { listener -> "${event.subject.asSubject(listener)} dropped ${event.item.name}." }
        }
        val pos = event.item.position
        if (pos.z == 0) {
            event.subject.placeSound()
            return
        }
        val things = event.item.location.getLocation().getThings()
            .filter { it != event.item && it != event.subject && it.getSize() > 0 }
            .sortedByDescending { it.getTop() }
        if (things.any { event.item.isOn(it) }) {
            event.subject.placeSound()
            return
        }

        val table = things.firstOrNull { t ->
            pos.withinX(t.position, t.getDimensions())
                    && pos.withinY(t.position, t.getDimensions())
        }

        if (table != null) {
            event.item.position = Vector(pos.x, pos.y, table.getHeight())
            event.item.display("The ${event.item.name} falls to ${table.name}.")
        } else {
            event.item.position = Vector(pos.x, pos.y)
            event.item.display("The ${event.item.name} falls to the ground.")
        }
    }
}

private fun Thing.placeSound() = addSoundEffect("Dropped Item", "a soft thud", 1)
