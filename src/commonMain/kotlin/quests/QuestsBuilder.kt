package quests

class QuestsBuilder {
    internal val quests = mutableListOf<QuestBuilder>()

    fun quest(name: String, initializer: QuestBuilder.() -> Unit) {
        quests.add(QuestBuilder(name).apply(initializer))
    }
}

fun quests(initializer: QuestsBuilder.() -> Unit) = QuestsBuilder().apply(initializer).quests