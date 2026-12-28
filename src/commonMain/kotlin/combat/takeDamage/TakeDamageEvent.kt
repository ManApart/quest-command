package combat.takeDamage

import combat.DamageType
import core.body.BodyPart
import core.events.ThingEvent
import core.thing.Thing

data class TakeDamageEvent(override val subject: Thing, val sourcePart: BodyPart, val damage: Int, val attackType: DamageType, val damageSource: String) : ThingEvent
