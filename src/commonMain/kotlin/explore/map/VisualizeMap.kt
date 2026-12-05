package explore.map

import traveling.location.Route

/*
TODO
- terminal version should take render command (given raw markdown)
- web version should use a mermaid renderer
 */
fun visualizeMap(routes: List<Route>) {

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
    println(mermaid)
    routes.forEach { it.destination }
    renderMermaid(mermaid)
}

private fun String.toId() = replace(" ", "").lowercase()

expect fun renderMermaid(mermaid: String)
