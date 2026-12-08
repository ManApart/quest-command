package system.help.dsl

class HelpTopicsGenerated : HelpTopicsCollection {
    override suspend fun values() = listOf<HelpTopicResource>(resources.system.help.CommonHelpTopics()).flatMap { it.values() }
}