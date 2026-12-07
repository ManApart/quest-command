package explore.map

import core.GameState
import core.GameStateStrings.CLI_MERMAID_ENGINE
import core.GameStateStrings.CLI_MERMAID_ENGINE_DEFAULT
import core.Player
import java.io.IOException
import java.util.concurrent.TimeUnit

actual fun renderMermaid(source: Player, mermaid: String) {
    try {
        val engine = GameState.properties.values.getString(CLI_MERMAID_ENGINE, CLI_MERMAID_ENGINE_DEFAULT)
        val proc = ProcessBuilder(engine)
            .redirectOutput(ProcessBuilder.Redirect.INHERIT)
            .redirectError(ProcessBuilder.Redirect.INHERIT)
            .redirectErrorStream(true)
            .start()

        proc.outputStream.bufferedWriter(Charsets.UTF_8).use { it.write(mermaid) }

        proc.waitFor(5, TimeUnit.SECONDS)
    } catch (e: IOException) {
        e.printStackTrace()
    }
}