package explore.map

import core.Player
import core.commands.Args
import core.commands.Command
import core.commands.respond
import core.events.EventManager
import traveling.location.location.LocationManager

class ReadMapCommand : Command() {
    override fun getAliases(): List<String> {
        return listOf("Map", "m")
    }

    override fun getDescription(): String {
        return "Get information on your current and other locations."
    }

    override fun getManual(): String {
        return """
	Map *<location> - List your current location (or given location) and the surrounding areas.
	Map *depth - List neighbors to <depth> levels away from the location.
    map v - view the map as a mermaid graph. Web has a built in renderer. In CLI, the game expects mmaid to be installed, but can take a custom command instead.
"""
    }

    override fun getCategory(): List<String> {
        return listOf("Explore")
    }

    override suspend fun suggest(source: Player, keyword: String, args: List<String>): List<String> {
        return when {
            args.isEmpty() -> listOf("1", "5", "10") + source.location.getNeighbors().map { it.name }
            else -> listOf()
        }
    }

    override suspend fun execute(source: Player, keyword: String, args: List<String>) {
        val arguments = Args(args, flags = listOf("v"))
        val depth = arguments.getNumber() ?: 1
        val otherArgs = arguments.getBaseStringOnly()
        val visualize = arguments.hasFlag("v")

        when {
            arguments.isEmpty() && keyword == "map" -> clarifyDepth(source)
            otherArgs.isEmpty() -> currentLocation(source, depth, visualize)
            else -> thingLocation(source, otherArgs, depth, visualize)
        }
    }

    private fun clarifyDepth(player: Player) {
        player.respond({}) {
            message("View how many hops?")
            options("1", "3", "5", "10", "20")
            command { "map $it" }
        }
    }

    private fun currentLocation(source: Player, depth: Int, visualize: Boolean) {
        EventManager.postEvent(ReadMapEvent(source, source.thing.location, depth, visualize))
    }

    private fun thingLocation(source: Player, name: String, depth: Int, visualize: Boolean) {
        val thing = LocationManager.findLocationInAnyNetwork(source.thing, name)
        if (thing != null) {
            EventManager.postEvent(ReadMapEvent(source, thing, depth, visualize))
        } else {
            println("Could not find $name on the map.")
        }
    }

}