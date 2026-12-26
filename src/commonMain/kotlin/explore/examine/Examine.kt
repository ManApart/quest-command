package explore.examine

import core.events.EventListener
import core.properties.IS_CLIMBING
import explore.look.*

class Examine : EventListener<ExamineEvent>() {

    override suspend fun complete(event: ExamineEvent) {
        when {
            event.subject.properties.values.getBoolean(IS_CLIMBING) -> describeClimbJourney(event.subject, true)
            event.body != null && event.thing != null -> describePerceived(event.subject, event.thing) { describeBodyDetailed(event.subject, event.thing) }
            event.part != null && event.thing != null -> describeBodyPartDetailed(event.subject, event.thing, event.part)
            event.mind != null && event.thing != null -> describePerceived(event.subject, event.thing) { describeMind(event.subject, event.thing, event.mind) }
            event.thing != null -> describePerceived(event.subject, event.thing) { describeThingDetailed(event.subject, event.thing) }
            event.subject.mind.getAggroTarget() != null -> describeBattle(event.subject)
            else -> describeLocationDetailed(event.subject, event.subject.thing.currentLocation())
        }
    }

}
