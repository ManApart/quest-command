package core.commands

import core.Player
import core.history.displayToMe
import core.thing.Thing
import core.utility.Named
import core.utility.capitalize2
import core.utility.getByName
import traveling.position.NO_VECTOR
import traveling.position.Relative

suspend fun List<Thing>.pickThing(source: Player, verb: String, name: String? = null, nth: Int? = null): Thing? {
    return pickThing(source, "${verb.capitalize2()} which?", { item -> "$verb $item" }, name, nth)
}

suspend fun List<Thing>.pickThing(source: Player, message: String, cmd: (String) -> String, name: String? = null, nth: Int? = null): Thing? {
    val byName = filteredRelative(source, name)?.getByName() ?: return null
    val first = byName.entries.firstOrNull()?.value
    val n = nth?.let { it - 1 }
    when {
        byName.isEmpty() && name != null -> return null.also { source.displayToMe("Couldn't find $name.") }
        byName.isEmpty() -> return null.also { source.displayToMe("Nothing found.") }

        byName.size == 1 && first?.size == 1 -> return first.first()
        byName.size == 1 && n != null && (first?.size ?: 0) > n -> return first!![n]

        else -> {
            source.respond("Nothing found.") {
                message(message)
                displayedOptions(byName.flatMap { (_, items) ->
                    if (items.size == 1) items.map { it.name } else {
                        items.mapIndexed { i, item ->
                            val desc = when {
                                item.properties.values.getString("locationDescription").isNotBlank() -> item.getDisplayName()
                                item.position != NO_VECTOR -> item.getDisplayName()
                                else -> "$name ${i + 1}"
                            }
                            cmd(desc)
                        }
                    }
                })
                options(byName.flatMap { (_, items) ->
                    if (items.size == 1) items.map { cmd(it.name) } else {
                        items.mapIndexed { i, item ->
                            cmd("${item.name} ${i + 1}")
                        }
                    }
                })
            }
        }
    }
    return null
}

private suspend fun List<Thing>.filteredRelative(source: Player, name: String?): List<Thing>? {
    if (name == null) return this
    val nameParts = name.split(" ")
    val op = Relative.entries.firstOrNull { r -> nameParts.contains(r.name.lowercase()) }
    if (op == null) return this
    val targetName = name.split(op.name.lowercase(), op.name.lowercase().replace("_", " ")).getOrNull(1)
    val targets = targetName?.let { source.thing.currentLocation().getThings(it) }
    if (targets == null) {
        source.displayToMe("While looking for \"$name\", could not find ${targetName ?: "a target"}")
        return null
    }
    return filter { a -> targets.any { op.isRelative(a, it) }}
}