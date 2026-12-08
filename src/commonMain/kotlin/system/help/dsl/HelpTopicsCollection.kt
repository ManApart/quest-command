package system.help.dsl
import system.help.HelpTopicBuilder

interface HelpTopicsCollection {
    suspend fun values(): List<HelpTopicBuilder>
}