package quests

class QuestBuilder(val name: String) {
    private val stages = mutableListOf<QuestStageBuilder>()
    private var anySubject = false

    /**
    Sets the default for stages to be any subject instead of each stage being subject specific to the quest's owning player.
    This changes the default. Individual stages can still be changed.
     */
    fun anySubject() {
        anySubject = true
    }

    fun stage(stage: Int, initializer: QuestStageBuilder.() -> Unit) {
        stages.add(QuestStageBuilder(stage).apply(initializer))
    }

    fun build(): Quest {
        val stageIds = stages.map { it.id }
        if (stageIds.toSet().size != stageIds.size) {
            throw IllegalStateException("Quest $name has duplicate stage definitions!")
        }
        val sortedEvents = stages.sortedBy { it.id }
        var stage = 0
        return Quest(name, sortedEvents.map {
            val previous = stage
            stage = it.id
            it.build(name, previous, anySubject)
        }.associateBy { it.id })
    }
}

fun quest(name: String, initializer: QuestBuilder.() -> Unit) = listOf(QuestBuilder(name).apply(initializer))
