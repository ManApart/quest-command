package crafting.craft

import core.Player
import core.events.PlayerEvent
import core.thing.Thing
import crafting.Recipe

class CraftRecipeEvent(override val subject: Player, val recipe: Recipe, val tool: Thing? = null) : PlayerEvent
