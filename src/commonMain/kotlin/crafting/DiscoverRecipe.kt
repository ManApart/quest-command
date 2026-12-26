package crafting

import core.events.EventListener
import core.events.EventManager
import core.history.displayToMe
import status.ExpGainedEvent
import status.stat.SkillStrings.COOKING

class DiscoverRecipe : EventListener<DiscoverRecipeEvent>() {

    override suspend fun complete(event: DiscoverRecipeEvent) {
        if (event.subject.thing.isPlayer()) {
            if (!event.subject.mind.knows(event.recipe)) {
                event.subject.mind.discover(event.recipe)

                val amount = event.recipe.skills.values.maxOrNull() ?: 1
                EventManager.postEvent(ExpGainedEvent(event.subject.thing, COOKING, amount))
                event.subject.displayToMe("You've discovered how to make ${event.recipe.name}!")
                event.subject.displayToMe("\t${event.recipe.read()}")
            }
        }
    }



}
