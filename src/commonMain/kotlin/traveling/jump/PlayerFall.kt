package traveling.jump

import core.events.EventListener
import core.events.EventManager
import core.history.display
import core.history.displayToMe
import core.utility.asSubject
import core.utility.withS
import explore.listen.addSoundEffect
import status.stat.AttributeStrings.AGILITY
import status.stat.AttributeStrings.HEALTH
import status.statChanged.StatChangeEvent
import traveling.arrive.ArriveEvent
import traveling.location.location.LocationPoint
import kotlin.math.max

class PlayerFall : EventListener<FallEvent>() {
    override suspend fun shouldExecute(event: FallEvent): Boolean {
        return event.source.isPlayer()
    }

    override suspend fun complete(event: FallEvent) {
        if (event.reason != null) event.source.displayToMe(event.reason)
        event.source.display{"${event.source.asSubject(it)} ${event.source.withS("fall", it)} ${event.fallHeight}ft."}
        takeDamage(event)
        event.source.addSoundEffect("Falling", "a sharp thud", 20)
        if (event.source.location != event.destination){
            EventManager.postEvent(ArriveEvent(event.source, destination = LocationPoint(event.destination), method = "fall"))
        }
        event.source.setNotClimbing()
    }

    private suspend fun takeDamage(event: FallEvent) {
        //TODO add defense per their foot defense
        val amount = max(0, event.fallHeight - event.source.soul.getCurrent(AGILITY))
        if (amount != 0) {
            EventManager.postEvent(StatChangeEvent(event.source, "Falling", HEALTH, -amount))
        } else {
            event.source.display{"${event.source.asSubject(it)} land without taking damage."}
        }

    }
}
