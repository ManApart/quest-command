package traveling.travel

import core.events.EventListener
import core.events.EventManager
import core.history.displayToMe
import core.history.displayToOthers
import core.thing.Thing
import core.utility.clamp
import explore.listen.addSoundEffect
import status.stat.AttributeStrings.STAMINA
import status.stat.SkillStrings.SNEAK
import status.stat.getStaminaCost
import status.statChanged.StatChangeEvent
import traveling.arrive.ArriveEvent
import traveling.location.location.LocationPoint
import traveling.move.MoveEvent
import kotlin.math.max

class TravelStart : EventListener<TravelStartEvent>() {
    override suspend fun complete(event: TravelStartEvent) {
        val connection = event.currentLocation.getConnection(event.destination)
        if (connection == null){
            event.source.displayToMe("Could not find a way to get to ${event.destination.name}.")
            return
        }
        val vector = event.source.position - connection.source.vector
        val stamina = event.source.soul.getCurrent(STAMINA)
        val requiredStamina = getStaminaCost(vector)
        when {
            event.destination == event.currentLocation -> event.source.displayToMe("You realize that you're already at ${event.currentLocation}")
            event.currentLocation.isMovingToRestricted(event.destination) -> event.source.displayToMe("You're not able to get to ${event.destination.name}")
            stamina == 0 -> event.source.displayToMe("You're too tired to travel.")
            stamina < requiredStamina ->  EventManager.postEvent(MoveEvent(event.source, destination = connection.source.vector))
            !event.source.isSafe() -> event.source.displayToMe("You can't travel while in danger.")
            event.source.getEncumbrance() >= 1 -> event.source.displayToMe("You are too encumbered to travel.")
            else -> {
                if (!event.quiet) {
                    event.source.displayToOthers { "${event.source.name} leaves ${event.currentLocation} heading ${connection.vector.direction.name.lowercase()}."  }
                    event.source.displayToMe("You leave ${event.currentLocation} travelling towards ${event.destination}.")
                }
                postArriveEvent(event.source, connection.destination, requiredStamina, event.quiet)
            }
        }
    }
}

suspend fun postArriveEvent(source: Thing, destination: LocationPoint, requiredStamina: Int, quiet: Boolean) {
    val soundLevel = (max(10, (source.getEncumbrance() * 100).toInt()) - source.soul.getCurrent(SNEAK)).clamp(0, 20)
    source.addSoundEffect("Moving", "the sound of footfalls", soundLevel)
    EventManager.postEvent(ArriveEvent(source, destination = destination, method = "travel", quiet = quiet))
    EventManager.postEvent(StatChangeEvent(source, "The journey", STAMINA, -requiredStamina, silent = quiet))
}
