package quests

class QuestBuilder(val name: String) {
    private val events = mutableListOf<StoryEventBuilder>()

    fun stage(stage: Int, initializer: StoryEventBuilder.() -> Unit){
        events.add(StoryEventBuilder(stage).apply(initializer))
    }

    fun build(): QuestRecipe {
        return QuestRecipe(name, events.map { it.build() }.associateBy { it.stage })
    }
}

fun quest(name: String, initializer: QuestBuilder.() -> Unit) = QuestBuilder(name).apply(initializer)