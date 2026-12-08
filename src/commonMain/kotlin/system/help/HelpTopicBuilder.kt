package system.help

import core.utility.applySuspending

class HelpTopicBuilder {

    fun build(): HelpTopic {
        return HelpTopic("", "", "")
    }
}

class HelpTopicsBuilder {
    internal val children = mutableListOf<HelpTopicBuilder>()

    fun topic(topic: HelpTopicBuilder) {
        children.add(topic)
    }

    suspend fun topic(initializer: suspend HelpTopicBuilder.() -> Unit) {
        children.add(HelpTopicBuilder().applySuspending(initializer))
    }
}

suspend fun topics(initializer: suspend HelpTopicsBuilder.() -> Unit): List<HelpTopicBuilder> {
    return HelpTopicsBuilder().applySuspending(initializer).children
}

fun List<HelpTopicBuilder>.build() = map { it.build() }