package explore.map

import traveling.location.Route

/*
TODO
- read game config of if this is enabled (maybe map v)
- terminal version should take render command (given raw markdown)
- web version should use a mermaid renderer
 */
fun visualizeMap(routes: List<Route>) {

    val locs = routes.flatMap { listOf(it.source, it.destination) }.toSet()
    val locIds = locs.joinToString("\n") {
        "${it.name.toId()}[${it.name}]"
    }
    //Add direction and distance
    //currently only showing start and end, need to show each step
    val connections = routes.joinToString("\n") {
        "${it.source.name.toId()} --> ${it.destination.name.toId()}"
    }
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
