package traveling.routes

import core.events.EventListener
import core.history.displayToMe

class ViewRoute : EventListener<ViewRouteEvent>() {
    override suspend fun complete(event: ViewRouteEvent) {
        when (val route = event.subject.mind.route) {
            null -> event.subject.displayToMe("You currently don't have a route.")
            else -> event.subject.displayToMe(route.getRouteProgressString(event.subject.location))
        }
    }


}
