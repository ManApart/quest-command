package traveling.climb

import core.events.EventListener
import core.events.EventManager
import core.history.display
import core.history.displayToMe
import core.thing.Thing
import core.utility.RandomManager
import core.utility.asSubject
import core.utility.isAre
import core.utility.withS
import explore.listen.addSoundEffect
import status.ExpGainedEvent
import status.stat.AttributeStrings.STAMINA
import status.stat.SkillStrings.CLIMBING
import status.statChanged.StatChangeEvent
import traveling.direction.Direction
import traveling.direction.getDirectionTo
import traveling.jump.FallEvent
import traveling.location.location.LocationPoint
import kotlin.math.max

class AttemptClimb : EventListener<AttemptClimbEvent>() {
    override suspend fun shouldExecute(event: AttemptClimbEvent): Boolean {
        return event.subject.isPlayer() && event.climbThing.thing.properties.tags.has("Climbable")
    }

    override suspend fun complete(event: AttemptClimbEvent) {
        val climbed = event.climbThing.thing

        when {
            !isWithinRange(event) ->
                event.subject.display { event.subject.asSubject(it) + " " + event.subject.isAre(it) + " too far away to climb ${climbed.name}." }

            event.subject.climbThing == event.climbThing && event.subject.location == climbed.location && event.subject.position.y >= climbed.getHeight() ->
                event.subject.displayToMe("You're already at the top of ${climbed.name}.")

            isAtDestination(event) ->
                event.subject.displayToMe("You've already climbed ${climbed.name}.")

            event.subject.getEncumbrance() >= 1 ->
                event.subject.displayToMe("You are too encumbered to climb.")

            else -> {
                val distance = climbed.getHeight()
                val chance = getChance(event.subject, distance)

                event.subject.addSoundEffect("Climbing", "the rough scuffle of two surfaces scraping over each other")
                EventManager.postEvent(StatChangeEvent(event.subject, "Climbing", STAMINA, -distance, event.quiet))
                if (event.subject.getEncumbrance() < 1f && RandomManager.isSuccess(chance)) {
                    advance(event, distance, chance)
                } else {
                    fall(event, distance)
                }
                climbed.consume(event)
            }
        }
    }

    private fun isWithinRange(event: AttemptClimbEvent): Boolean {
        return event.subject.climbThing != null || event.climbThing.thing.isWithinRangeOf(event.subject)
                || event.climbThing.thing.location != event.subject.location
    }

    private fun isAtDestination(event: AttemptClimbEvent): Boolean {
        val actualDirection = event.subject.location.getDirectionTo(event.climbThing.thing.location)
        return actualDirection != event.desiredDirection && event.climbThing.thing.location != event.subject.location
    }

    private fun getChance(creature: Thing, distance: Int): Double {
        //TODO - segment difficulty by material
        val skill = creature.soul.getCurrent(CLIMBING)
        val segmentDifficulty = 1
        val challenge = max(distance * segmentDifficulty, 1)
        return skill / challenge.toDouble()
    }

    private suspend fun advance(event: AttemptClimbEvent, distance: Int, chance: Double) {
        val climbed = event.climbThing.thing
        val directionString = getDirectionString(event.desiredDirection)
        when {
            distance == 0 && event.desiredDirection == Direction.BELOW -> event.subject.display("You descend ${climbed.name}.")
            distance == 0 -> event.subject.display { "${event.subject.asSubject(it)} ${event.subject.withS("climb", it)} ${climbed.name}." }
            else -> event.subject.display { "${event.subject.asSubject(it)} ${event.subject.withS("climb", it)} $distance ft$directionString ${climbed.name}." }
        }

        event.subject.setClimbing(climbed)
        awardEXP(event.subject, chance)

        val connectedLocation = event.climbThing.exit
        when {
            connectedLocation == null && event.desiredDirection == Direction.ABOVE -> climbToTop(event)
            else -> dismount(event, connectedLocation)
        }
    }

    private fun awardEXP(creature: Thing, chance: Double) {
        val amount = if (chance >= 1) {
            0
        } else {
            ((1 - chance) * 100).toInt()
        }
        if (amount > 0) {
            EventManager.postEvent(ExpGainedEvent(creature, CLIMBING, amount))
        }
    }

    private fun getDirectionString(direction: Direction): String {
        return if (direction == Direction.NONE) "" else " " + direction.name
    }

    private fun fall(event: AttemptClimbEvent, distance: Int) {
        EventManager.postEvent(FallEvent(event.subject, event.subject.location, distance, "You lose your grip on ${event.climbThing.thing.name}."))
    }

    private suspend fun climbToTop(event: AttemptClimbEvent) {
        event.subject.position = event.climbThing.thing.position.plusZ(event.climbThing.thing.getHeight())
        event.subject.display { event.subject.asSubject(it) + " " + event.subject.withS("climb", it) + " to the top of ${event.climbThing.thing.name}." }
    }

    private fun dismount(event: AttemptClimbEvent, connectedLocation: LocationPoint?) {
        val origin = LocationPoint(event.climbThing.thing.location, event.subject.position, event.climbThing.thing.name)
        val destination = connectedLocation ?: LocationPoint(event.climbThing.thing.location)

        EventManager.postEvent(ClimbCompleteEvent(event.subject, event.climbThing, origin, destination))
    }

}
