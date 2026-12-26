package traveling.routes

import core.GameState
import core.events.EventListener
import core.events.EventManager
import core.history.displayToMe
import core.thing.Thing
import system.debug.DebugType
import traveling.location.Route
import traveling.location.RouteFinder
import traveling.travel.TravelStartEvent

class FindRoute : EventListener<FindRouteEvent>() {
    override suspend fun complete(event: FindRouteEvent) {
        if (event.sourceLocation == event.destination){
            event.subject.displayToMe("You are already there.")
            return
        }

        val ignoreHidden = !GameState.getDebugBoolean(DebugType.MAP_SHOW_ALL_LOCATIONS)
        val player = if (event.subject.isPlayer()) GameState.getPlayer(event.subject) else null
        val finder = RouteFinder(event.sourceLocation, event.destination, event.depth, ignoreHidden, ignoreHidden, player)

        if (finder.hasRoute()){
            val route = finder.getRoute()
            event.subject.mind.route = route

            if (event.startImmediately){
                startTravel(event.subject, route, event.quiet)
            } else {
                event.subject.displayToMe(route.getRouteProgressString(event.subject.location))
            }

        } else {
            event.subject.displayToMe("Unable to find a route.")
        }
    }

    private fun startTravel(source: Thing, route: Route, quiet: Boolean){
        val sourceLocation = source.location
        when {
            route.destination == sourceLocation -> source.displayToMe("You're already at the end of the route.")
            route.isOnRoute(sourceLocation) -> EventManager.postEvent(TravelStartEvent(source, destination = route.getNextStep(sourceLocation).destination.location, quiet = quiet))
        }
    }


}
