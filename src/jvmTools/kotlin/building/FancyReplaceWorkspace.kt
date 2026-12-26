package building

val prefix = """
    body {
        mat(
""".trimIndent()

val suffix = """
        )
    }
""".trimIndent()

fun transform(middle: String): String {
    return "body { mat($middle) }"
}
