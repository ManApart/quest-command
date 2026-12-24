package building

import FancyReplaceConfig
import readConfig
import java.io.File

fun main() {
    val config = readConfig()
    File(".").listFilesRecursive { f -> f.name.startsWith(".") }.filter { it.name.endsWith("kt") }
        .also { println("Processing ${it.size} kt files") }
        .forEach { file ->
            val initial = file.readText()
//            val contents = config.fancyReplace.multiParamFunction(initial)
            val contents = wrapperReplace(initial, prefix, suffix, ::transform)
            if (initial != contents) {
                if (config.dryRun) {
                    println(file.name)
                    println(contents + "\n")
                } else file.writeText(contents)
            }
        }
}

private fun File.listFilesRecursive(exclude: (File) -> Boolean): List<File> {
    val (folders, files) = listFiles()!!.filter { !exclude(it) }.partition { it.isDirectory }
    return files + folders.flatMap { it.listFilesRecursive(exclude) }
}

private fun FancyReplaceConfig.multiParamFunction(initial: String): String {
    val regex = Regex("""${functionName}\(([^)]*)\)""")
    return regex.findAll(initial).fold(initial) { acc, matchGroup ->
        val match = matchGroup.groupValues[1]
        val oldVal = "${functionName}($match)"
        val newParams = keywords.fold(match) { acc, keyword ->
            acc.replace("\"$keyword\"", keyword.uppercase())
        }
        val newVal = "${functionName}($newParams)"
        acc.replace(oldVal, newVal)
    }
}


private fun wrapperReplace(initial: String, prefix: String, suffix: String, transform: (String) -> String): String {
    return Regex("${prefix.escapeWhiteSpace()}(.*?)${suffix.escapeWhiteSpace()}")
        .replace(initial) { middle ->
            transform(middle.groupValues[1])
        }
}


private fun String.escapeWhiteSpace() = split(Regex("\\s+")).joinToString("\\s*") { Regex.escape(it) }
