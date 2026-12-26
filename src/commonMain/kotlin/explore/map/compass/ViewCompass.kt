package explore.map.compass

import core.events.EventListener
import core.history.displayToMe
import explore.listen.addSoundEffect
import traveling.direction.Direction
import traveling.location.Route

class ViewCompass : EventListener<ViewCompassEvent>() {
    override suspend fun complete(event: ViewCompassEvent) {
        val route = updateRoute(event)
        if (route == null) {
            event.subject.displayToMe("Could not find a valid destination to point to.")
        } else {
            val direction = route.getVectorDistance().direction
            if (direction == Direction.NONE) {
                event.subject.displayToMe("${route.destination.name} is near you.")
            } else {
                event.subject.displayToMe("${route.destination.name} is $direction of you.")
            }
            event.subject.thing.addSoundEffect("Trinkets", "small clicks and whirring", 1)
        }
    }

    private fun updateRoute(event: ViewCompassEvent): Route? {
        val route = event.subject.compassRoute
        route?.let { event.subject.findRoute(route.destination, event.depth) }
        return event.subject.compassRoute
    }

}
