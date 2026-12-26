package status.statChanged

import core.events.EventListener
import core.events.EventManager
import core.history.display
import core.utility.filterList
import explore.listen.addSoundEffect
import inventory.dropItem.PlaceItemEvent
import status.CreatureDiedEvent
import status.stat.AttributeStrings.HEALTH
import traveling.scope.remove.RemoveScopeEvent

class CreatureDied : EventListener<StatMinnedEvent>() {
    override suspend fun shouldExecute(event: StatMinnedEvent): Boolean {
        return !event.source.isPlayer() && event.stat.lowercase() == HEALTH.lowercase()
    }

    override suspend fun complete(event: StatMinnedEvent) {
        event.source.display("${event.source.name} has died.")
        val creature = event.source

        creature.location.getLocation().getCreatures()
            .filterList { it.mind.getAggroTarget() == creature }
            .forEach { it.mind.clearAggroTarget() }

        EventManager.removeInProgressEvents(creature)
        EventManager.postEvent(RemoveScopeEvent(creature))
        creature.inventory.getAllItems().forEach {
            EventManager.postEvent(PlaceItemEvent(creature, it, silent = true))
        }
        EventManager.postEvent(CreatureDiedEvent(creature))
        event.source.addSoundEffect("Death", "a sharp cry, cut short", 1)
    }

}
