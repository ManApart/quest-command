package inventory

import core.DependencyInjector
import core.ai.behavior.BehaviorThingManager
import core.ai.behavior.BehaviorThingsCollection
import core.ai.behavior.BehaviorThingsMock
import core.body.BodyManager
import core.body.BodysCollection
import core.body.BodysMock
import core.thing.Thing
import inventory.dropItem.PlaceItem
import inventory.dropItem.PlaceItemEvent
import kotlinx.coroutines.runBlocking
import traveling.location.location.LocationManager
import traveling.location.location.LocationsCollection
import traveling.location.location.LocationsMock
import traveling.location.network.NOWHERE_NODE
import traveling.location.network.NetworksCollection
import traveling.location.network.NetworksMock
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertNull
import kotlin.test.assertTrue

class PlaceItemTest {

    @BeforeTest
    fun setup() {
        runBlocking {
            DependencyInjector.setImplementation(BodysCollection::class, BodysMock())
            BodyManager.reset()

            DependencyInjector.setImplementation(BehaviorThingsCollection::class, BehaviorThingsMock())
            BehaviorThingManager.reset()

            DependencyInjector.setImplementation(NetworksCollection::class, NetworksMock())
            DependencyInjector.setImplementation(LocationsCollection::class, LocationsMock())
            LocationManager.reset()

            NOWHERE_NODE.getLocation().clear()
        }
    }

    @Test
    fun dropItem() {
        runBlocking {
            val creature = Thing("Creature")
            val item = Thing("Apple")
            creature.add(item)
            val scope = runBlocking { creature.location.getLocation() }

            PlaceItem().complete(PlaceItemEvent(creature, item))
            assertTrue(scope.getThings(item.name).isNotEmpty())
            assertNull(creature.inventory.getItem(item.name))
        }
    }

}
