package explore.map

import java.io.IOException
import java.util.concurrent.TimeUnit

//TODO - take configurable command
actual fun renderMermaid(mermaid: String) {
    try {
        val proc = ProcessBuilder("mmaid")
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