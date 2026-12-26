package crafting

import core.Player
import core.events.PlayerEvent

data class DiscoverRecipeEvent(override val subject: Player, val recipe: Recipe) : PlayerEvent
