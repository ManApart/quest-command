package explore.map

import traveling.location.Route

/*
TODO
- read game config of if this is enabled
- terminal version should take render command (given raw markdown)
- web version should use a mermaid renderer
 */
fun visualizeMap(routes: List<Route>) {
    val mermaid = """
        graph LR; A[Start] --> B{Check} --> C[Done]
    """.trimIndent()
    renderMermaid(mermaid)
}

expect fun renderMermaid(mermaid: String)
