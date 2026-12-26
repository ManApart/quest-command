package crafting

import core.Player
import core.events.PlayerEvent

data class DiscoverRecipeEvent(override val source: Player, val recipe: Recipe) : PlayerEvent
