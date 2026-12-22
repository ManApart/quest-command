package quests

class QuestBuilder(val name: String) {
    private val events = mutableListOf<StoryEventBuilder>()

    fun stage(stage: Int, initializer: StoryEventBuilder.() -> Unit) {
        events.add(StoryEventBuilder(stage).apply(initializer))
    }

    fun build(): QuestRecipe {
        //TODO -write validator for no duplicate quest stages
        val sortedEvents = events.sortedBy { it.stage }
        var stage = 0
        return QuestRecipe(name, sortedEvents.map {
            val previous = stage
            stage = it.stage
            it.build(name, previous)
        }.associateBy { it.stage })
    }
}

fun quest(name: String, initializer: QuestBuilder.() -> Unit) = listOf(QuestBuilder(name).apply(initializer))
