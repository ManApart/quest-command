package traveling.jump

import core.events.EventListener
import core.events.EventManager
import core.history.display
import core.properties.IS_CLIMBING
import core.utility.asSubject
import explore.listen.addSoundEffect
import status.stat.AttributeStrings.AGILITY
import status.stat.AttributeStrings.HEALTH
import status.statChanged.StatChangeEvent
import traveling.arrive.ArriveEvent
import traveling.location.location.LocationPoint
import traveling.position.NO_VECTOR
import kotlin.math.abs
import kotlin.math.max

class PlayerJump : EventListener<JumpEvent>() {
    override suspend fun shouldExecute(event: JumpEvent): Boolean {
        return event.subject.isPlayer()
    }

    override suspend fun complete(event: JumpEvent) {
        if (event.subject.properties.values.getBoolean(IS_CLIMBING) && event.subject.climbThing != null) {
            event.subject.display { "${event.subject.asSubject(it)} jump from ${event.subject.climbThing?.name} in ${event.sourceLocation}" }
        } else {
            event.subject.display { "${event.subject.asSubject(it)} jump from ${event.sourceLocation}" }
        }
        val damage = calculateJumpDamage(event)

        event.subject.setNotClimbing()

        if (damage != 0) {
            EventManager.postEvent(StatChangeEvent(event.subject, "Falling", HEALTH, damage))
        } else {
            event.subject.display { "${event.subject.asSubject(it)} land without taking damage." }
        }

        event.subject.addSoundEffect("Jumping", "a sharp thud", 20)
        EventManager.postEvent(ArriveEvent(event.subject, destination = LocationPoint(event.destination), method = "fall"))
    }

    private fun calculateJumpDamage(event: JumpEvent): Int {
        val soul = event.subject.soul
        val position = event.sourceLocation.getConnection(event.destination)?.source?.vector ?: NO_VECTOR
        val height = event.fallDistance ?: abs(position.z)
        val damage = height - 2 * soul.getCurrent(AGILITY)

        //TODO - look at foot defense and factor that in
        //TODO - factor in encumbrance. The higher the encumbrance, the greater the damage
        return -max(damage, 0)
    }
}
