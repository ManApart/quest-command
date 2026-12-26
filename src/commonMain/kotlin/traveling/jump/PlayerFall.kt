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
        return event.subject.isPlayer()
    }

    override suspend fun complete(event: FallEvent) {
        if (event.reason != null) event.subject.displayToMe(event.reason)
        event.subject.display{"${event.subject.asSubject(it)} ${event.subject.withS("fall", it)} ${event.fallHeight}ft."}
        takeDamage(event)
        event.subject.addSoundEffect("Falling", "a sharp thud", 20)
        if (event.subject.location != event.destination){
            EventManager.postEvent(ArriveEvent(event.subject, destination = LocationPoint(event.destination), method = "fall"))
        }
        event.subject.setNotClimbing()
    }

    private suspend fun takeDamage(event: FallEvent) {
        //TODO add defense per their foot defense
        val amount = max(0, event.fallHeight - event.subject.soul.getCurrent(AGILITY))
        if (amount != 0) {
            EventManager.postEvent(StatChangeEvent(event.subject, "Falling", HEALTH, -amount))
        } else {
            event.subject.display{"${event.subject.asSubject(it)} land without taking damage."}
        }

    }
}
