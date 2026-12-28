package explore.map

import core.GameState
import core.events.EventListener
import core.history.StringTable
import core.history.displayToMe
import explore.listen.addSoundEffect
import system.debug.DebugType
import traveling.location.RouteNeighborFinder

class ReadMap : EventListener<ReadMapEvent>() {
    override suspend fun complete(event: ReadMapEvent) {
        if (event.subject.location == event.thing) {
            event.subject.displayToMe("You are at ${event.subject.position} in ${event.thing.name}.")
            event.subject.displayToMe("${event.thing.name} has bounds ${event.thing.getLocation().bounds}")
        }
        displayRoute(event)
        event.subject.thing.addSoundEffect("Reading", "the soft rustle of paper", 1)
    }

    private fun displayRoute(event: ReadMapEvent) {
        val ignoreHidden = !GameState.getDebugBoolean(DebugType.MAP_SHOW_ALL_LOCATIONS)
        val routes = RouteNeighborFinder(event.thing, event.depth, ignoreHidden, ignoreHidden, event.subject).getNeighbors()

        if (event.visualize) {
            visualizeMap(event.subject, routes)
        } else {
            val route = if (routes.isNotEmpty()) {
                val input = mutableListOf(listOf("Name", "Distance", "Direction Path"))
                input.addAll(routes.map { it.getRouteString(event.subject.position) })
                val table = StringTable(input, 2, rightPadding = 2)

                "is neighbored by:\n${table.getString()}"
            } else {
                "has no known neighbors."
            }
            val name = "${event.thing.name} is a part of ${event.thing.parent}. It"
            event.subject.displayToMe("$name $route")
        }
    }

}
