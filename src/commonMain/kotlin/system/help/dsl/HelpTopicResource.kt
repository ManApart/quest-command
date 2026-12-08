package system.help.dsl

import system.help.HelpTopicBuilder

interface HelpTopicResource {
    suspend fun values(): List<HelpTopicBuilder>
}