package quests

class QuestsGenerated : QuestsCollection {
    override val values by lazy { listOf<QuestResource>(resources.quests.ASimplePie(), resources.quests.HelpTopics(), resources.quests.Tips(), resources.quests.Tutorial()).flatMap { it.values }}
}