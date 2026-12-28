package explore.look

import core.Player
import core.events.EventListener
import core.history.displayToMe
import core.properties.IS_CLIMBING
import core.thing.Thing

class Look : EventListener<LookEvent>() {

    override suspend fun complete(event: LookEvent) {
        when {
            event.subject.properties.values.getBoolean(IS_CLIMBING) -> describeClimbJourney(event.subject)
            event.body != null && event.thing != null -> describePerceived(event.subject, event.thing) { describeBody(event.subject, event.thing) }
            event.part != null && event.thing != null -> describeBodyPart(event.subject, event.thing, event.part)
            event.thing != null -> describePerceived(event.subject, event.thing) { describeThing(event.subject, event.thing) }
            event.subject.mind.getAggroTarget() != null -> describeBattle(event.subject)
            else -> describeLocation(event.subject, event.subject.thing.currentLocation())
        }
    }

}

suspend fun describePerceived(source: Player, thing: Thing, describe: suspend () -> Unit) {
    if (source.thing.perceives(thing)) {
        describe()
    } else {
        source.displayToMe("You're sure ${thing.name} is there, but you're unable to see it.")
    }
}
