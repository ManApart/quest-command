package validation

import core.thing.Thing
import core.thing.activator.ActivatorManager
import core.thing.creature.CreatureManager
import core.thing.item.ItemManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.runBlocking
import traveling.location.location.Location
import traveling.location.location.LocationManager
import traveling.location.location.LocationThing
import traveling.location.location.adjust
import traveling.location.network.LocationNode
import kotlin.test.Test
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class LocationSmokeTester {

    @Test
    fun validate() {
        runBlocking {
            LocationManager.getNetworks().map { network ->
                async(Dispatchers.Default) {
                    network.getLocationNodes().forEach { node ->
                        validateLocation(node, node.getLocation())
                    }
                }
            }.awaitAll()
        }
    }
}

private suspend fun validateLocation(node: LocationNode, loc: Location) {
    validateRelativePositions(node, loc)
}

private suspend fun validateRelativePositions(node: LocationNode, loc: Location) {
    val activators = ActivatorManager.getActivatorsFromLocationThings(node.recipe.activators)
    val creatures = CreatureManager.getCreaturesFromLocationThings(node.recipe.creatures)
    val items = ItemManager.getItemsFromLocationThings(node.recipe.items)

    val allThingPairs = activators + creatures + items
    val allThings = allThingPairs.map { it.second }.associateBy { it.name }

    allThingPairs.forEach { (l, t) -> t.testAdjust(l, allThings) }
}

private fun Thing.testAdjust(base: LocationThing, things: Map<String, Thing>) {
    if (base.relativeReference != null && base.relative != null) {
        val target = things[base.relativeReference]
        assertNotNull(target, "${base.name} references (${base.relative?.name}) missing thing ${base.relativeReference}")

        assertTrue("$name must be smaller than ${target.name} that it references") { getSize() < target.getSize() }
    }
}