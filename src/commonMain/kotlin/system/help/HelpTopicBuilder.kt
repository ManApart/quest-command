package system.help

import core.utility.applySuspending

class HelpTopicsBuilder {
    private val children = mutableListOf<HelpTopicBuilder>()
    private val groups = mutableListOf<HelpTopicGroupBuilder>()

    fun topic(group: String, topic: String, text: String) {
        children.add(HelpTopicBuilder(group, topic, text))
    }

    suspend fun group(name: String, initializer: suspend HelpTopicGroupBuilder.() -> Unit) {
        groups.add(HelpTopicGroupBuilder(name).applySuspending(initializer))
    }

    fun getChildren() = children + groups.flatMap { it.children }
}


class HelpTopicGroupBuilder(val group: String) {
    internal val children = mutableListOf<HelpTopicBuilder>()

    fun topic(topic: String, text: String){
        children.add(HelpTopicBuilder(group, topic, text))
    }
}

class HelpTopicBuilder(val group: String, val topic: String, val text: String) {

    fun build() = HelpTopic(group, topic, text)
}

suspend fun topics(initializer: suspend HelpTopicsBuilder.() -> Unit): List<HelpTopicBuilder> {
    return HelpTopicsBuilder().applySuspending(initializer).getChildren()
}

fun List<HelpTopicBuilder>.build() = map { it.build() }