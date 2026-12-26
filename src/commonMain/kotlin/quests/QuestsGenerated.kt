package quests

class QuestsGenerated : QuestsCollection {
    override val values by lazy { listOf<QuestResource>(resources.quests.Tutorial()).flatMap { it.values }}
}