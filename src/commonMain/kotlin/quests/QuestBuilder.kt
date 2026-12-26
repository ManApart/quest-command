package quests

class QuestBuilder(val name: String) {
    private val events = mutableListOf<StoryEventBuilder>()

    fun stage(stage: Int, initializer: StoryEventBuilder.() -> Unit) {
        events.add(StoryEventBuilder(stage).apply(initializer))
    }

    fun build(): Quest {
        val stages = events.map { it.stage }
        if (stages.toSet().size != stages.size) {
            throw IllegalStateException("Quest $name has duplicate stage definitions!")
        }
        val sortedEvents = events.sortedBy { it.stage }
        var stage = 0
        return Quest(name, sortedEvents.map {
            val previous = stage
            stage = it.stage
            it.build(name, previous)
        }.associateBy { it.stage })
    }
}

fun quest(name: String, initializer: QuestBuilder.() -> Unit) = listOf(QuestBuilder(name).apply(initializer))
