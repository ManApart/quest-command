package explore.map

import core.Player
import traveling.direction.Direction
import traveling.location.Route

fun visualizeMap(source: Player, routes: List<Route>) {

    val locs = routes.flatMap { listOf(it.source, it.destination) }.toSet()
    val locIds = locs.joinToString("\n") {
        "${it.name.toId()}[${it.name}]"
    }
    val connections = routes.flatMap { it.getConnections() }.map { c ->
        val dir = c.vector.direction.takeIf { it != Direction.NONE }?.shortcut?.uppercase() ?: ""
        val dist = c.vector.getDistance().takeIf { it !== 0 } ?: ""
        "${c.source.location.name.toId()} -->|$dir $dist| ${c.destination.location.name.toId()}"
    }.distinct().joinToString("\n")
    val mermaid = """
        graph TD;
        $locIds
        $connections
        linkStyle default interpolate stepBefore
    """.trimIndent()
    routes.forEach { it.destination }
    renderMermaid(source, mermaid)
}

private fun String.toId() = replace(" ", "").lowercase()

expect fun renderMermaid(source: Player, mermaid: String)
