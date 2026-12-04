package inventory.dropItem

import core.Player
import core.commands.Args
import core.commands.parseVector
import core.commands.respond
import core.commands.respondSuspend
import core.events.EventManager
import core.history.displayToMe
import core.thing.Thing
import traveling.location.weather.WeatherManager
import traveling.position.Vector
import traveling.position.getOperator

class DropItemCommand : core.commands.Command() {

    override fun getAliases(): List<String> {
        return listOf("Drop", "Place", "dd")
    }

    override fun getDescription(): String {
        return "Drop an item from your inventory onto the ground."
    }

    override fun getManual(): String {
        return """
	Drop <item> - Drop an item an item from your inventory.
	Place <item> at <vector> - Place the item at a specific place.
    Place <item> on Range"""
    }

    override fun getCategory(): List<String> {
        return listOf("Inventory")
    }

    override suspend fun suggest(source: Player, keyword: String, args: List<String>): List<String> {
        return when {
            args.isEmpty() -> source.inventory.getAllItems().map { it.name }
            args.size == 1 -> listOf("at")
            else -> listOf()
        }
    }

    override suspend fun execute(source: Player, keyword: String, args: List<String>) {
        val arguments = Args(args, delimiters = listOf("at"))
        val vector = parsePosition(arguments, source)
        when {
            arguments.isEmpty() -> clarifyItemToDrop(source)
            vector == null -> {}
            arguments.hasBase() -> dropItem(source.thing, arguments, vector)
            else -> source.displayToMe("Drop what? Try 'drop <item>'.")
        }
    }

    private suspend fun parsePosition(args: Args, source: Player): Vector? {
        val op = args.getBaseString().getOperator() ?: return parseVector(args.getGroup("at")) ?: source.position

        val targetName = op.splitLine(args.getBaseString()).last()
        val target = source.location.getLocation().getThings(targetName).firstOrNull()
        return if (target != null) {
            op.getPosition(target)
        } else null
    }

    private suspend fun clarifyItemToDrop(source: Player) {
        source.respondSuspend("You have nothing you can drop.") {
            message("Drop what item?")
            optionsNamed(source.inventory.getItems())
            command { "drop $it" }
        }
    }

    private fun dropItem(source: Thing, args: Args, position: Vector) {
        val item = source.inventory.getItem(args.getBaseStringOnlyWithoutRelative())
        if (item != null) {
            EventManager.postEvent(PlaceItemEvent(source, item, position))
        } else {
            source.displayToMe("Couldn't find ${args.getBaseStringOnlyWithoutRelative()}")
        }
    }
}