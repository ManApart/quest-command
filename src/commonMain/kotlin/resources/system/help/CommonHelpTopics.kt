package resources.system.help

import system.help.dsl.HelpTopicResource
import system.help.topics

class CommonHelpTopics : HelpTopicResource {
    override suspend fun values() = topics {
        group("Inventory"){
            topic("Relative", """
                Things in a location may be described relative to other things. For instance, you may see "apple on table" or "hatchet at north side of apple tree". These are dynamic descriptions based on a smaller thing located on the edge of a larger thing's dimensions.
                Relative positions can be used both to select items (for instance the apple on the table vs the apple on the ground), or for placing an item at a specific location. See also Take and Place commands.
            """.trimIndent())
        }
    }

}