package crafting.checkRecipe

import core.Player
import core.events.PlayerEvent
import crafting.Recipe

class CheckRecipeEvent(override val subject: Player, val recipe: Recipe? = null) : PlayerEvent
