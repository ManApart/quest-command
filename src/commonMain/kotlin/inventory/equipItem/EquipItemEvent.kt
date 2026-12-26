package inventory.equipItem

import core.body.EquipTarget
import core.events.ThingEvent
import core.thing.Thing

data class EquipItemEvent(override val subject: Thing, val item: Thing, val target: EquipTarget? = null) : ThingEvent
