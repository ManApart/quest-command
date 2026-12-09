package explore.map

import build.raft.mermaid.core.MermaidParseResult
import build.raft.mermaid.core.MermaidParser
import build.raft.mermaid.layout.LayoutConfig
import build.raft.mermaid.layout.LayoutScene
import build.raft.mermaid.layout.simple.FixedWidthTextMeasurer
import build.raft.mermaid.layout.simple.SimpleMermaidLayout
import build.raft.mermaid.layout.simple.layout
import core.GameState
import core.GameStateStrings.CLI_MERMAID_ENGINE
import core.GameStateStrings.CLI_MERMAID_ENGINE_DEFAULT
import core.Player
import core.history.displayToMe
import java.io.IOException
import java.util.concurrent.TimeUnit
import kotlin.math.roundToInt

actual fun renderMermaid(source: Player, mermaid: String) {
    when (val parsed = MermaidParser.parse(mermaid)) {
        is MermaidParseResult.Success -> {
            val scene = SimpleMermaidLayout.layout(parsed, FixedWidthTextMeasurer, LayoutConfig(nodeGap = 100.0))
            source.displayToMe(AsciiMermaid(scene).render())
        }

        is MermaidParseResult.Failure ->
            System.err.println(parsed.diagnostics.joinToString("\n"))
    }
}