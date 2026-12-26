package combat.takeDamage

import combat.DamageType
import core.body.BodyPart
import core.events.EventListener
import core.events.EventManager
import core.thing.Thing
import explore.listen.addSoundEffect
import status.stat.AttributeStrings.HEALTH
import status.statChanged.StatChangeEvent
import kotlin.math.max

class TakeDamage : EventListener<TakeDamageEvent>() {
    override suspend fun complete(event: TakeDamageEvent) {
        val undefendedDamage = getUndefendedDamage(event.subject, event.damage, event.sourcePart, event.attackType)

        if (hasSpecificHealth(event.subject, event.attackType)) {
            EventManager.postEvent(StatChangeEvent(event.subject, event.damageSource, event.attackType.health, -undefendedDamage))
        } else if (event.subject.soul.hasStat(HEALTH)) {
            EventManager.postEvent(StatChangeEvent(event.subject, event.damageSource, HEALTH, -undefendedDamage))
        }
        event.subject.addSoundEffect("Pain", "a sharp intake of breath")
    }

    private fun getUndefendedDamage(source: Thing, damage: Int, attackedPart: BodyPart, attackType: DamageType): Int {
        var damageDefended = source.soul.getStatOrNull(attackType.defense)?.current ?: 0
        attackedPart.getEquipped().forEach {
            damageDefended += it.properties.getDefense(attackType.defense)
        }
        return max(damage-damageDefended, 0)
    }

    private fun hasSpecificHealth(thing: Thing, attackType: DamageType): Boolean {
        return thing.soul.hasStat(attackType.health)
    }

}
