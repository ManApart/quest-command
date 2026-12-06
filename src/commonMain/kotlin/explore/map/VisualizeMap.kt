package explore.map

import core.Player
import traveling.location.Route

fun visualizeMap(source: Player, routes: List<Route>) {

    val locs = routes.flatMap { listOf(it.source, it.destination) }.toSet()
    val locIds = locs.joinToString("\n") {
        "${it.name.toId()}[${it.name}]"
    }
    //Add direction and distance
    val connections = routes.flatMap { it.getConnections() }.map {
        "${it.source.location.name.toId()} --> ${it.destination.location.name.toId()}"
    }.distinct().joinToString("\n")
    val mermaid = """
        graph TD;
        $locIds
        $connections
    """.trimIndent()
    routes.forEach { it.destination }
    renderMermaid(source, mermaid)
}

private fun String.toId() = replace(" ", "").lowercase()

expect fun renderMermaid(source: Player, mermaid: String)
