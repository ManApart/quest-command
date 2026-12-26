package inventory.unEquipItem

import core.body.EquipTarget
import core.events.ThingEvent
import core.thing.Thing

class ItemUnEquippedEvent(override val subject: Thing, val item: Thing, val target: EquipTarget) : ThingEvent
