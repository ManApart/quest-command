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
        return event.source.isPlayer()
    }

    override suspend fun complete(event: JumpEvent) {
        if (event.source.properties.values.getBoolean(IS_CLIMBING) && event.source.climbThing != null) {
            event.source.display { "${event.source.asSubject(it)} jump from ${event.source.climbThing?.name} in ${event.sourceLocation}" }
        } else {
            event.source.display { "${event.source.asSubject(it)} jump from ${event.sourceLocation}" }
        }
        val damage = calculateJumpDamage(event)

        event.source.setNotClimbing()

        if (damage != 0) {
            EventManager.postEvent(StatChangeEvent(event.source, "Falling", HEALTH, damage))
        } else {
            event.source.display { "${event.source.asSubject(it)} land without taking damage." }
        }

        event.source.addSoundEffect("Jumping", "a sharp thud", 20)
        EventManager.postEvent(ArriveEvent(event.source, destination = LocationPoint(event.destination), method = "fall"))
    }

    private fun calculateJumpDamage(event: JumpEvent): Int {
        val soul = event.source.soul
        val position = event.sourceLocation.getConnection(event.destination)?.source?.vector ?: NO_VECTOR
        val height = event.fallDistance ?: abs(position.z)
        val damage = height - 2 * soul.getCurrent(AGILITY)

        //TODO - look at foot defense and factor that in
        //TODO - factor in encumbrance. The higher the encumbrance, the greater the damage
        return -max(damage, 0)
    }
}
