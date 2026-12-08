package system.help.dsl
import system.help.HelpTopicBuilder

class HelpTopicsMock(val values: List<HelpTopicBuilder> = listOf()) : HelpTopicsCollection{
    override suspend fun values() = values
}