package traveling.move

import core.events.EventListener
import core.events.EventManager
import core.history.display
import core.history.displayToMe
import core.utility.asSubject
import core.utility.clamp
import core.utility.isAre
import core.utility.then
import explore.listen.addSoundEffect
import status.stat.AttributeStrings.STAMINA
import status.stat.SkillStrings.SNEAK
import status.stat.getMaxPossibleMovement
import status.stat.getStaminaCost
import status.statChanged.StatChangeEvent
import traveling.direction.Direction
import traveling.location.Connection
import traveling.location.network.LocationNode
import traveling.position.NO_VECTOR
import traveling.position.Vector
import traveling.travel.postArriveEvent
import kotlin.math.max
import kotlin.math.min

class Move : EventListener<MoveEvent>() {

    override fun getPriorityRank(): Int {
        return 10
    }

    override suspend fun complete(event: MoveEvent) {
        val desiredDistance = event.sourcePosition.getDistance(event.destination)
        val actualDistance = getActualDistanceMoved(event, desiredDistance)
        val attainableDestination = event.sourcePosition.getVectorInDirection(event.destination, actualDistance)
        val connection = getMovedToConnection(event.subject.location, event.subject.position, attainableDestination)
        val movedToNeighbor = connection?.destination
        val actualDestination = event.subject.position.getNearest(attainableDestination, connection?.source?.vector ?: attainableDestination)
        val vector = actualDestination - event.subject.position
        val stamina = event.subject.soul.getCurrent(STAMINA)
        val staminaRequired = vector.getDistance() / 10
        val boundedDestination = event.subject.currentLocation().bounds.trim(attainableDestination)

        when {
            actualDistance == 0 -> event.subject.displayToMe("You are already there.")
            actualDestination.z > 0 -> event.subject.display { "${event.subject.asSubject(it)} ${event.subject.isAre(it)} unable to move into the air." }
            stamina == 0 -> event.subject.display { "${event.subject.asSubject(it)} ${event.subject.isAre(it)} too tired to move." }
            event.subject.getEncumbrance() >= 1 -> event.subject.displayToMe("You are too encumbered to move.")
            movedToNeighbor != null -> postArriveEvent(event.subject, movedToNeighbor, staminaRequired, event.silent)
            event.subject.position == boundedDestination -> event.subject.displayToMe("You cannot move that far in that direction.")
            else -> move(event, desiredDistance, actualDistance, boundedDestination)
        }
    }

    private fun getActualDistanceMoved(event: MoveEvent, desiredDistance: Int): Int {
        val abilityToMove = event.subject.getMaxPossibleMovement(event.staminaScalar)
        return if (event.staminaScalar != 0f) {
            min(abilityToMove, desiredDistance)
        } else {
            desiredDistance
        }
    }

    private fun getMovedToConnection(locationNode: LocationNode, source: Vector, destination: Vector): Connection? {
        //Only find connection when moving outwards
        if (NO_VECTOR.isNearer(destination, source)) return null

        return locationNode.getNeighborConnections()
            .filter {
                it.vector.direction != Direction.NONE && destination.isFurtherAlongSameDirectionThan(it.source.vector) && it.vector.isFurtherAlongSameDirectionThan(destination)
            }
            .minByOrNull { destination.getDistance(it.source.vector) }
    }

    private suspend fun move(event: MoveEvent, desiredDistance: Int, actualDistance: Int, actualDestination: Vector) {
        event.subject.position = actualDestination
        //TODO - make materially based description + possibly sound level?
        val soundLevel = (max(10, (event.subject.getEncumbrance() * 100).toInt()) - event.subject.soul.getCurrent(SNEAK)).clamp(0, 20)
        event.subject.addSoundEffect("Moving", "the sound of footfalls", soundLevel)
        displayMovement(event, desiredDistance, actualDistance, actualDestination)
        if (event.staminaScalar != 0f) {
            EventManager.postEvent(StatChangeEvent(event.subject, "moving", STAMINA, -getStaminaCost(actualDistance, event.staminaScalar), true))
        }
    }

    private suspend fun displayMovement(event: MoveEvent, desiredDistance: Int, actualDistance: Int, actualDestination: Vector) {
        if (!event.silent) {
            val location = event.subject.location.getLocation()
            val things = location.getThings(event.subject).filter { it != event.subject }
            val destinationThing = things.firstOrNull { it.position == actualDestination }
            val startThing = things.firstOrNull { it.position == event.sourcePosition }
            val destinationString = destinationThing?.getDisplayName() ?: actualDestination.toString()
            val startString = startThing?.getDisplayName() ?: event.sourcePosition.toString()

            val youMove = event.subject.isPlayer().then("move", "moves")

            if (desiredDistance == actualDistance) {
                event.subject.display { "${event.subject.asSubject(it)} $youMove from $startString to $destinationString." }
            } else {
                event.subject.display { "${event.subject.asSubject(it)}  $youMove $actualDistance towards ${event.destination} and ${event.subject.isAre(it)} now at ${destinationString}." }
            }
        }
    }

}
