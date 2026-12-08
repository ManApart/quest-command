package resources.system.help

import system.help.HelpTopicBuilder
import system.help.dsl.HelpTopicResource

class CommonHelpTopics : HelpTopicResource {
    override suspend fun values(): List<HelpTopicBuilder> {
        return emptyList()
    }

}